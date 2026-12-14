package org.irisquietfan.app;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

/**
 * Lightweight zero-dependency GitHub client for:
 *  1) Checking latest GitHub Release & downloading the release APK safely.
 *  2) Fetching optional remote multilingual announcements from announcements.json.
 */
public class GitHubClient {
    private static final String TAG = "QuietFanGitHub";

    public static final String REPO_SLUG = "Mekrip/Iris-QuietFan";
    public static final String RELEASES_API_URL =
            "https://api.github.com/repos/" + REPO_SLUG + "/releases/latest";
    public static final String ANNOUNCEMENTS_URL =
            "https://raw.githubusercontent.com/" + REPO_SLUG + "/main/announcements.json";

    private static final int TIMEOUT_MS = 8000;
    private static final int DOWNLOAD_TIMEOUT_MS = 20000;
    private static final int MAX_REDIRECTS = 5;
    private static final int MAX_JSON_BYTES = 256 * 1024;
    private static final long MAX_APK_BYTES = 25L * 1024L * 1024L;

    public static class ReleaseInfo {
        public final String version;
        public final String apkUrl;
        public final boolean hasUpdate;
        public final String error;

        public ReleaseInfo(String version, String apkUrl, boolean hasUpdate, String error) {
            this.version = version;
            this.apkUrl = apkUrl;
            this.hasUpdate = hasUpdate;
            this.error = error;
        }
    }

    public static class Announcement {
        public final String id;
        public final String type; // "info", "warning", "alert"
        private final Map<String, String> titles;
        private final Map<String, String> bodies;

        public Announcement(String id, String type,
                            Map<String, String> titles, Map<String, String> bodies) {
            this.id = id;
            this.type = type;
            this.titles = titles;
            this.bodies = bodies;
        }

        public String getTitle(String lang) {
            return pick(titles, lang);
        }

        public String getBody(String lang) {
            return pick(bodies, lang);
        }

        private static String pick(Map<String, String> map, String lang) {
            if (map == null || map.isEmpty()) return "";
            String v = map.get(lang);
            if (v != null && !v.isEmpty()) return v;
            v = map.get("en");
            if (v != null && !v.isEmpty()) return v;
            for (String candidate : map.values()) {
                if (candidate != null && !candidate.isEmpty()) return candidate;
            }
            return "";
        }
    }

    public interface ReleaseCallback {
        void onResult(ReleaseInfo info);
    }

    public interface AnnouncementCallback {
        void onResult(Announcement announcement);
    }

    public interface DownloadCallback {
        void onProgress(int percent);
        void onComplete(File apkFile, String error);
    }

    public static void checkLatestRelease(final String currentVersion, final ReleaseCallback cb) {
        new Thread(() -> {
            try {
                String jsonStr = fetchText(RELEASES_API_URL, "application/vnd.github+json");
                JSONObject obj = new JSONObject(jsonStr);
                String tag = obj.optString("tag_name", "").trim();
                String latestVer = normalizeVersion(tag);
                if (latestVer.isEmpty()) {
                    cb.onResult(new ReleaseInfo("", null, false, "No tag"));
                    return;
                }

                String apkUrl = null;
                JSONArray assets = obj.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject asset = assets.optJSONObject(i);
                        if (asset == null) continue;
                        String name = asset.optString("name", "").toLowerCase(Locale.US);
                        String url = asset.optString("browser_download_url", "").trim();
                        if (name.endsWith(".apk") && isAllowedDownloadUrl(url)) {
                            apkUrl = url;
                            break;
                        }
                    }
                }

                boolean hasUpdate = compareVersions(latestVer, normalizeVersion(currentVersion)) > 0;
                cb.onResult(new ReleaseInfo(latestVer, apkUrl, hasUpdate, null));
            } catch (Exception e) {
                Log.w(TAG, "Release check failed: " + e.getMessage());
                cb.onResult(new ReleaseInfo("", null, false, e.getMessage() != null ? e.getMessage() : "Network error"));
            }
        }, "QuietFanUpdateCheck").start();
    }

    public static void fetchAnnouncement(final AnnouncementCallback cb) {
        new Thread(() -> {
            try {
                // Append cache-buster so GitHub raw CDN updates quickly when edited
                String url = ANNOUNCEMENTS_URL + "?t=" + (System.currentTimeMillis() / 60000L);
                String jsonStr = fetchText(url, "application/json");
                JSONObject obj = new JSONObject(jsonStr);
                boolean active = obj.optBoolean("active", false);
                String id = obj.optString("id", "").trim();
                if (!active || id.isEmpty()) {
                    cb.onResult(null);
                    return;
                }
                String type = obj.optString("type", "info").trim().toLowerCase(Locale.US);
                if (!"warning".equals(type) && !"alert".equals(type)) {
                    type = "info";
                }

                Map<String, String> titles = extractLocalizedMap(obj, "title");
                Map<String, String> bodies = extractLocalizedMap(obj, "body");
                if (titles.isEmpty() && bodies.isEmpty()) {
                    cb.onResult(null);
                    return;
                }
                cb.onResult(new Announcement(id, type, titles, bodies));
            } catch (Exception e) {
                Log.d(TAG, "Announcement fetch skipped/failed: " + e.getMessage());
                cb.onResult(null);
            }
        }, "QuietFanAnnouncements").start();
    }

    public static void downloadUpdateApk(final Context ctx, final String downloadUrl, final DownloadCallback cb) {
        new Thread(() -> {
            File target = ApkFileProvider.getUpdateApkFile(ctx);
            File tmp = new File(target.getParentFile(), ApkFileProvider.APK_FILENAME + ".tmp");
            HttpURLConnection conn = null;
            try {
                if (!isAllowedDownloadUrl(downloadUrl)) {
                    cb.onComplete(null, "Untrusted download URL");
                    return;
                }
                conn = openFollowingAllowedRedirects(downloadUrl, DOWNLOAD_TIMEOUT_MS, null);
                int code = conn.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) {
                    cb.onComplete(null, "HTTP " + code);
                    return;
                }
                long total = conn.getContentLengthLong();
                if (total > MAX_APK_BYTES) {
                    cb.onComplete(null, "APK too large");
                    return;
                }

                try (InputStream in = new BufferedInputStream(conn.getInputStream());
                     FileOutputStream out = new FileOutputStream(tmp)) {
                    byte[] buf = new byte[16384];
                    long written = 0;
                    int lastPct = -1;
                    int read;
                    while ((read = in.read(buf)) != -1) {
                        written += read;
                        if (written > MAX_APK_BYTES) {
                            throw new IllegalStateException("APK size limit exceeded");
                        }
                        out.write(buf, 0, read);
                        if (total > 0) {
                            int pct = (int) ((written * 100L) / total);
                            if (pct != lastPct) {
                                lastPct = pct;
                                cb.onProgress(pct);
                            }
                        }
                    }
                    out.flush();
                }

                if (target.exists() && !target.delete()) {
                    Log.w(TAG, "Could not remove previous cached APK");
                }
                if (!tmp.renameTo(target)) {
                    cb.onComplete(null, "Could not save APK");
                    return;
                }
                cb.onProgress(100);
                cb.onComplete(target, null);
            } catch (Exception e) {
                Log.e(TAG, "APK download failed", e);
                if (tmp.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    tmp.delete();
                }
                cb.onComplete(null, e.getMessage() != null ? e.getMessage() : "Download failed");
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "QuietFanApkDownload").start();
    }

    private static Map<String, String> extractLocalizedMap(JSONObject parent, String key) {
        Map<String, String> map = new HashMap<>();
        JSONObject nested = parent.optJSONObject(key);
        if (nested != null) {
            Iterator<String> it = nested.keys();
            while (it.hasNext()) {
                String k = it.next();
                String val = nested.optString(k, "").trim();
                if (!val.isEmpty()) {
                    map.put(k.toLowerCase(Locale.US), val);
                }
            }
            return map;
        }
        String plain = parent.optString(key, "").trim();
        if (!plain.isEmpty()) {
            map.put("en", plain);
        }
        return map;
    }

    private static String fetchText(String urlStr, String acceptHeader) throws Exception {
        HttpURLConnection conn = null;
        try {
            conn = openFollowingAllowedRedirects(urlStr, TIMEOUT_MS, acceptHeader);
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("HTTP " + code);
            }
            try (InputStream in = new BufferedInputStream(conn.getInputStream());
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buf = new byte[4096];
                int total = 0;
                int n;
                while ((n = in.read(buf)) != -1) {
                    total += n;
                    if (total > MAX_JSON_BYTES) {
                        throw new IllegalStateException("Response too large");
                    }
                    out.write(buf, 0, n);
                }
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static HttpURLConnection openFollowingAllowedRedirects(
            String initialUrl, int timeoutMs, String acceptHeader) throws Exception {
        String currentUrl = initialUrl;
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            if (!isAllowedDownloadUrl(currentUrl)) {
                throw new SecurityException("Blocked redirect host");
            }
            URL url = new URL(currentUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(timeoutMs);
            conn.setReadTimeout(timeoutMs);
            conn.setUseCaches(false);
            conn.setRequestProperty("User-Agent", "IrisQuietFan");
            if (acceptHeader != null && hops == 0) {
                conn.setRequestProperty("Accept", acceptHeader);
            }
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == HttpURLConnection.HTTP_SEE_OTHER
                    || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.trim().isEmpty()) {
                    throw new IllegalStateException("Empty redirect location");
                }
                currentUrl = new URL(url, loc).toString();
                continue;
            }
            return conn;
        }
        throw new IllegalStateException("Too many redirects");
    }

    static boolean isAllowedDownloadUrl(String urlStr) {
        if (urlStr == null || urlStr.isEmpty()) return false;
        try {
            URL u = new URL(urlStr);
            if (!"https".equalsIgnoreCase(u.getProtocol())) return false;
            String host = u.getHost().toLowerCase(Locale.US);
            return "github.com".equals(host)
                    || "api.github.com".equals(host)
                    || "raw.githubusercontent.com".equals(host)
                    || host.endsWith(".githubusercontent.com");
        } catch (Exception e) {
            return false;
        }
    }

    static String normalizeVersion(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.startsWith("v") || s.startsWith("V")) {
            s = s.substring(1).trim();
        }
        int dash = s.indexOf('-');
        if (dash > 0) {
            s = s.substring(0, dash);
        }
        return s;
    }

    static int compareVersions(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = i < pa.length ? parseIntSafe(pa[i]) : 0;
            int vb = i < pb.length ? parseIntSafe(pb[i]) : 0;
            if (va != vb) return Integer.compare(va, vb);
        }
        return 0;
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }
}

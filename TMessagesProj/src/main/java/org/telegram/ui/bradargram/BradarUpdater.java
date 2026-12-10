package org.telegram.ui.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.app.Activity;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.bradargram.BradarConfig;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.LineProgressView;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * GitHub Releases updater for BradarGram.
 * Supports Beta/Stable channels, silent startup check, release changelog display,
 * in-app APK download with progress bar & percentages, and automatic Android installer launch.
 */
public final class BradarUpdater {

    private static final String RELEASES_API_URL =
        "https://api.github.com/repos/" + BradarConfig.GITHUB_REPO + "/releases?per_page=15";
    private static final int CONNECT_TIMEOUT_MS = 12_000;
    private static final int READ_TIMEOUT_MS = 20_000;
    private static final int MAX_REDIRECTS = 8;
    private static final long AUTO_CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L;

    private static volatile ReleaseInfo cachedAvailableUpdate;
    private static volatile boolean startupCheckTriggered = false;

    private BradarUpdater() {
    }

    public static String getCachedAvailableVersionLabel() {
        ReleaseInfo info = cachedAvailableUpdate;
        if (info == null) {
            return null;
        }
        String label = !TextUtils.isEmpty(info.name) ? info.name : info.tagName;
        String ver = !TextUtils.isEmpty(info.tagName) ? info.tagName : info.name;
        return compareVersions(ver, BradarConfig.MOD_VERSION) > 0 ? label : null;
    }

    public static void checkInBackgroundIfNeeded(Activity activity, Theme.ResourcesProvider resourcesProvider) {
        BradarConfig.ensureLoaded();
        if (startupCheckTriggered || !BradarConfig.autoCheckUpdatesOnStart || activity == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - BradarConfig.lastUpdateCheckMs < AUTO_CHECK_INTERVAL_MS) {
            return;
        }
        startupCheckTriggered = true;
        Utilities.globalQueue.postRunnable(() -> {
            CheckResult result = fetchLatestRelease(BradarConfig.updateChannel);
            BradarConfig.lastUpdateCheckMs = System.currentTimeMillis();
            BradarConfig.saveLong("lastUpdateCheckMs", BradarConfig.lastUpdateCheckMs);
            if (result.errorType != CheckResult.OK || result.release == null) {
                return;
            }
            ReleaseInfo latest = result.release;
            String remoteVer = !TextUtils.isEmpty(latest.tagName) ? latest.tagName : latest.name;
            if (compareVersions(remoteVer, BradarConfig.MOD_VERSION) <= 0 || TextUtils.isEmpty(latest.apkUrl)) {
                cachedAvailableUpdate = null;
                return;
            }
            cachedAvailableUpdate = latest;
            AndroidUtilities.runOnUIThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                showUpdateAvailablePrompt(activity, resourcesProvider, null, latest);
            }, 1500);
        });
    }

    public static void checkAndDownloadUpdate(BaseFragment fragment) {
        if (fragment == null || fragment.getParentActivity() == null) {
            return;
        }
        Activity activity = fragment.getParentActivity();
        Theme.ResourcesProvider resourcesProvider = fragment.getResourceProvider();

        AtomicBoolean cancelled = new AtomicBoolean(false);
        AlertDialog checkingDialog = new AlertDialog(activity, AlertDialog.ALERT_TYPE_SPINNER, resourcesProvider);
        checkingDialog.setMessage(getString(R.string.BradarUpdaterChecking));
        checkingDialog.setCanCancel(true);
        checkingDialog.setOnCancelListener(d -> cancelled.set(true));
        fragment.showDialog(checkingDialog);

        Utilities.globalQueue.postRunnable(() -> {
            CheckResult result = fetchLatestRelease(BradarConfig.updateChannel);
            BradarConfig.lastUpdateCheckMs = System.currentTimeMillis();
            BradarConfig.saveLong("lastUpdateCheckMs", BradarConfig.lastUpdateCheckMs);

            AndroidUtilities.runOnUIThread(() -> {
                if (checkingDialog.isShowing()) {
                    try {
                        checkingDialog.dismiss();
                    } catch (Exception ignore) {
                    }
                }
                if (cancelled.get() || fragment.getParentActivity() == null) {
                    return;
                }
                if (result.errorType == CheckResult.ERROR_NOT_FOUND || result.release == null) {
                    cachedAvailableUpdate = null;
                    showInfoDialog(activity, resourcesProvider, fragment, getString(R.string.BradarUpdaterUpToDateTitle), getString(R.string.BradarUpdaterNoReleases));
                    return;
                }
                if (result.errorType == CheckResult.ERROR_NETWORK) {
                    showInfoDialog(activity, resourcesProvider, fragment, getString(R.string.BradarUpdaterErrorTitle), getString(R.string.BradarUpdaterErrorNetwork));
                    return;
                }

                ReleaseInfo latest = result.release;
                String remoteVersion = !TextUtils.isEmpty(latest.tagName) ? latest.tagName : latest.name;
                if (compareVersions(remoteVersion, BradarConfig.MOD_VERSION) <= 0) {
                    cachedAvailableUpdate = null;
                    showInfoDialog(
                        activity,
                        resourcesProvider,
                        fragment,
                        getString(R.string.BradarUpdaterUpToDateTitle),
                        LocaleController.formatString(
                            R.string.BradarUpdaterUpToDateBody,
                            BradarConfig.MOD_VERSION,
                            BuildVars.BUILD_VERSION_STRING
                        )
                    );
                    return;
                }

                if (TextUtils.isEmpty(latest.apkUrl)) {
                    showInfoDialog(activity, resourcesProvider, fragment, getString(R.string.BradarUpdaterErrorTitle), getString(R.string.BradarUpdaterNoApk));
                    return;
                }

                cachedAvailableUpdate = latest;
                startDownloadAndInstall(activity, resourcesProvider, fragment, latest);
            });
        });
    }

    private static void showUpdateAvailablePrompt(Activity activity, Theme.ResourcesProvider resourcesProvider, BaseFragment fragment, ReleaseInfo release) {
        String displayVersion = !TextUtils.isEmpty(release.name) ? release.name : release.tagName;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity, resourcesProvider);
        builder.setTitle(getString(R.string.BradarUpdaterAvailableTitle));

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(24), dp(8), dp(24), 0);

        TextView head = new TextView(activity);
        head.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        head.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resourcesProvider));
        head.setText(LocaleController.formatString(R.string.BradarUpdaterAvailableBody, displayVersion, formatSizeMb(release.apkSize)));
        container.addView(head, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        if (!TextUtils.isEmpty(release.body)) {
            ScrollView scroll = new ScrollView(activity);
            TextView notes = new TextView(activity);
            notes.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            notes.setTextColor(Theme.getColor(Theme.key_dialogTextGray3, resourcesProvider));
            notes.setText(cleanMarkdownForDisplay(release.body));
            scroll.addView(notes);
            container.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 150, 0, 10, 0, 0));
        }

        builder.setView(container);
        builder.setPositiveButton(getString(R.string.BradarUpdaterDownloadNow), (d, w) -> startDownloadAndInstall(activity, resourcesProvider, fragment, release));
        builder.setNegativeButton(getString(R.string.Cancel), null);
        showDialogSafe(activity, fragment, builder.create());
    }

    private static void startDownloadAndInstall(Activity activity, Theme.ResourcesProvider resourcesProvider, BaseFragment fragment, ReleaseInfo release) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        String displayVersion = !TextUtils.isEmpty(release.name) ? release.name : release.tagName;
        AtomicBoolean cancelled = new AtomicBoolean(false);
        int accent = BradarConfig.getAccentPrimaryColor();

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(24), dp(8), dp(24), dp(4));

        TextView subtitleView = new TextView(activity);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        subtitleView.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resourcesProvider));
        subtitleView.setText(LocaleController.formatString(R.string.BradarUpdaterDownloadingVersion, displayVersion));
        container.addView(subtitleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        if (!TextUtils.isEmpty(release.body)) {
            ScrollView scroll = new ScrollView(activity);
            TextView changelogView = new TextView(activity);
            changelogView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
            changelogView.setTextColor(Theme.getColor(Theme.key_dialogTextGray3, resourcesProvider));
            changelogView.setText(cleanMarkdownForDisplay(release.body));
            scroll.addView(changelogView);
            container.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 110, 0, 0, 0, 12));
        }

        LineProgressView progressView = new LineProgressView(activity);
        progressView.setBackColor(Theme.multAlpha(accent, 0.20f));
        progressView.setProgressColor(accent);
        progressView.setProgress(0f, false);
        container.addView(progressView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 4, 0, 0, 0, 10));

        LinearLayout metricsRow = new LinearLayout(activity);
        metricsRow.setOrientation(LinearLayout.HORIZONTAL);
        metricsRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView sizeView = new TextView(activity);
        sizeView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        sizeView.setTextColor(Theme.getColor(Theme.key_dialogTextGray3, resourcesProvider));
        sizeView.setText(formatProgressSize(0L, release.apkSize));
        metricsRow.addView(sizeView, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        TextView percentView = new TextView(activity);
        percentView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        percentView.setTypeface(AndroidUtilities.bold());
        percentView.setTextColor(accent);
        percentView.setText("0%");
        metricsRow.addView(percentView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        container.addView(metricsRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, resourcesProvider);
        builder.setTitle(getString(R.string.BradarUpdaterDownloadingTitle));
        builder.setView(container);
        builder.setNegativeButton(getString(R.string.Cancel), (d, w) -> cancelled.set(true));

        AlertDialog progressDialog = builder.create();
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.setOnCancelListener(d -> cancelled.set(true));
        showDialogSafe(activity, fragment, progressDialog);

        Thread downloadThread = new Thread(() -> {
            File cacheDir = new File(ApplicationLoader.getFilesDirFixed(), "cache");
            if (!cacheDir.exists()) {
                cacheDir.mkdirs();
            }
            File partFile = new File(cacheDir, "bradargram_update.apk.part");
            File finalFile = new File(cacheDir, "bradargram_update.apk");
            if (partFile.exists()) {
                partFile.delete();
            }

            HttpURLConnection connection = null;
            try {
                connection = openWithRedirects(release.apkUrl, false);
                int status = connection.getResponseCode();
                if (status < 200 || status >= 300) {
                    throw new IOException("HTTP " + status);
                }

                long headerLen = connection.getContentLengthLong();
                long totalBytes = headerLen > 0 ? headerLen : release.apkSize;

                long downloaded = 0L;
                long lastUiUpdate = 0L;
                int lastPercent = -1;
                byte[] buffer = new byte[32 * 1024];

                try (InputStream in = new BufferedInputStream(connection.getInputStream());
                     FileOutputStream out = new FileOutputStream(partFile)) {
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        if (cancelled.get()) {
                            partFile.delete();
                            return;
                        }
                        out.write(buffer, 0, read);
                        downloaded += read;

                        long now = System.currentTimeMillis();
                        int pct = totalBytes > 0 ? (int) Math.min(99L, (downloaded * 100L) / totalBytes) : 0;
                        if (pct != lastPercent || now - lastUiUpdate >= 65L) {
                            lastPercent = pct;
                            lastUiUpdate = now;
                            final long curDownloaded = downloaded;
                            final long curTotal = totalBytes;
                            final float fraction = curTotal > 0 ? Math.min(1f, curDownloaded / (float) curTotal) : 0f;
                            final int curPct = pct;
                            AndroidUtilities.runOnUIThread(() -> {
                                if (!cancelled.get() && progressDialog.isShowing()) {
                                    progressView.setProgress(fraction, true);
                                    percentView.setText(String.format(Locale.US, "%d%%", curPct));
                                    sizeView.setText(formatProgressSize(curDownloaded, curTotal));
                                }
                            });
                        }
                    }
                    out.flush();
                }

                if (cancelled.get()) {
                    partFile.delete();
                    return;
                }

                if (finalFile.exists()) {
                    finalFile.delete();
                }
                if (!partFile.renameTo(finalFile)) {
                    throw new IOException("Failed to rename downloaded APK");
                }

                final long finalLength = finalFile.length();
                AndroidUtilities.runOnUIThread(() -> {
                    if (cancelled.get()) {
                        return;
                    }
                    if (progressDialog.isShowing()) {
                        progressView.setProgress(1f, true);
                        percentView.setText("100%");
                        sizeView.setText(formatProgressSize(finalLength, finalLength));
                        try {
                            progressDialog.dismiss();
                        } catch (Exception ignore) {
                        }
                    }
                    if (!activity.isFinishing()) {
                        boolean launched = AndroidUtilities.openForView(
                            finalFile,
                            finalFile.getName(),
                            "application/vnd.android.package-archive",
                            activity,
                            resourcesProvider,
                            false
                        );
                        if (!launched) {
                            showInfoDialog(activity, resourcesProvider, fragment, getString(R.string.BradarUpdaterErrorTitle), getString(R.string.BradarUpdaterDownloadFailed));
                        }
                    }
                });
            } catch (Exception e) {
                FileLog.e(e);
                partFile.delete();
                AndroidUtilities.runOnUIThread(() -> {
                    if (progressDialog.isShowing()) {
                        try {
                            progressDialog.dismiss();
                        } catch (Exception ignore) {
                        }
                    }
                    if (!cancelled.get() && !activity.isFinishing()) {
                        showInfoDialog(activity, resourcesProvider, fragment, getString(R.string.BradarUpdaterErrorTitle), getString(R.string.BradarUpdaterDownloadFailed));
                    }
                });
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }, "BradarUpdaterDownload");
        downloadThread.start();
    }

    private static CheckResult fetchLatestRelease(int channel) {
        HttpURLConnection connection = null;
        try {
            connection = openWithRedirects(RELEASES_API_URL, true);
            int status = connection.getResponseCode();
            if (status == 404) {
                return CheckResult.notFound();
            }
            if (status < 200 || status >= 300) {
                return CheckResult.networkError();
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            JSONArray releases = new JSONArray(sb.toString());
            ReleaseInfo best = null;
            for (int i = 0; i < releases.length(); i++) {
                JSONObject obj = releases.optJSONObject(i);
                if (obj == null || obj.optBoolean("draft", false)) {
                    continue;
                }
                if (channel == BradarConfig.UPDATE_CHANNEL_STABLE && obj.optBoolean("prerelease", false)) {
                    continue;
                }
                ReleaseInfo parsed = parseRelease(obj);
                if (parsed != null && !TextUtils.isEmpty(parsed.apkUrl)) {
                    if (best == null) {
                        best = parsed;
                    } else {
                        String bestVer = !TextUtils.isEmpty(best.tagName) ? best.tagName : best.name;
                        String candVer = !TextUtils.isEmpty(parsed.tagName) ? parsed.tagName : parsed.name;
                        if (compareVersions(candVer, bestVer) > 0) {
                            best = parsed;
                        }
                    }
                }
            }
            if (best == null) {
                return CheckResult.notFound();
            }
            return CheckResult.success(best);
        } catch (Exception e) {
            FileLog.e(e);
            return CheckResult.networkError();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static ReleaseInfo parseRelease(JSONObject obj) {
        JSONArray assets = obj.optJSONArray("assets");
        String apkUrl = null;
        long apkSize = 0L;
        if (assets != null) {
            for (int i = 0; i < assets.length(); i++) {
                JSONObject asset = assets.optJSONObject(i);
                if (asset == null) {
                    continue;
                }
                String name = asset.optString("name", "");
                if (name.toLowerCase(Locale.US).endsWith(".apk")) {
                    String url = asset.optString("browser_download_url", "");
                    if (!TextUtils.isEmpty(url)) {
                        apkUrl = url;
                        apkSize = asset.optLong("size", 0L);
                        if (name.equalsIgnoreCase("BradarGram.apk")) {
                            break;
                        }
                    }
                }
            }
        }
        return new ReleaseInfo(
            obj.optString("tag_name", ""),
            obj.optString("name", ""),
            obj.optString("body", ""),
            apkUrl,
            apkSize
        );
    }

    private static String cleanMarkdownForDisplay(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("### ", "")
            .replace("## ", "")
            .replace("# ", "")
            .replace("**", "")
            .trim();
    }

    private static HttpURLConnection openWithRedirects(String urlStr, boolean jsonApi) throws IOException {
        String current = urlStr;
        for (int i = 0; i < MAX_REDIRECTS; i++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", "BradarGram-Android");
            if (jsonApi) {
                conn.setRequestProperty("Accept", "application/vnd.github+json");
            }
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_TEMP
                || code == HttpURLConnection.HTTP_MOVED_PERM
                || code == HttpURLConnection.HTTP_SEE_OTHER
                || code == 307
                || code == 308) {
                String next = conn.getHeaderField("Location");
                conn.disconnect();
                if (TextUtils.isEmpty(next)) {
                    throw new IOException("Redirect without Location header");
                }
                current = new URL(new URL(current), next).toString();
                continue;
            }
            return conn;
        }
        throw new IOException("Too many redirects");
    }

    static int compareVersions(String remoteRaw, String localRaw) {
        ParsedVersion r = ParsedVersion.parse(remoteRaw);
        ParsedVersion l = ParsedVersion.parse(localRaw);
        int len = Math.max(r.numbers.length, l.numbers.length);
        for (int i = 0; i < len; i++) {
            int rv = i < r.numbers.length ? r.numbers[i] : 0;
            int lv = i < l.numbers.length ? l.numbers[i] : 0;
            if (rv != lv) {
                return Integer.compare(rv, lv);
            }
        }
        if (r.stage != l.stage) {
            return Integer.compare(r.stage, l.stage);
        }
        return Integer.compare(r.preNumber, l.preNumber);
    }

    private static String formatSizeMb(long bytes) {
        if (bytes <= 0) {
            return "APK";
        }
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static String formatProgressSize(long downloadedBytes, long totalBytes) {
        double downMb = downloadedBytes / (1024.0 * 1024.0);
        if (totalBytes > 0) {
            double totalMb = totalBytes / (1024.0 * 1024.0);
            return String.format(Locale.US, "%.1f / %.1f MB", downMb, totalMb);
        }
        return String.format(Locale.US, "%.1f MB", downMb);
    }

    private static void showDialogSafe(Activity activity, BaseFragment fragment, AlertDialog dialog) {
        if (fragment != null && fragment.getParentActivity() != null) {
            fragment.showDialog(dialog);
        } else if (activity != null && !activity.isFinishing()) {
            dialog.show();
        }
    }

    private static void showInfoDialog(Activity activity, Theme.ResourcesProvider resourcesProvider, BaseFragment fragment, String title, String message) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(activity, resourcesProvider);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton(getString(R.string.OK), null);
        showDialogSafe(activity, fragment, builder.create());
    }

    private static final class ReleaseInfo {
        final String tagName;
        final String name;
        final String body;
        final String apkUrl;
        final long apkSize;

        ReleaseInfo(String tagName, String name, String body, String apkUrl, long apkSize) {
            this.tagName = tagName;
            this.name = name;
            this.body = body;
            this.apkUrl = apkUrl;
            this.apkSize = apkSize;
        }
    }

    private static final class CheckResult {
        static final int OK = 0;
        static final int ERROR_NOT_FOUND = 1;
        static final int ERROR_NETWORK = 2;

        final int errorType;
        final ReleaseInfo release;

        private CheckResult(int errorType, ReleaseInfo release) {
            this.errorType = errorType;
            this.release = release;
        }

        static CheckResult success(ReleaseInfo release) {
            return new CheckResult(OK, release);
        }

        static CheckResult notFound() {
            return new CheckResult(ERROR_NOT_FOUND, null);
        }

        static CheckResult networkError() {
            return new CheckResult(ERROR_NETWORK, null);
        }
    }

    private static final class ParsedVersion {
        final int[] numbers;
        final int stage;
        final int preNumber;

        private ParsedVersion(int[] numbers, int stage, int preNumber) {
            this.numbers = numbers;
            this.stage = stage;
            this.preNumber = preNumber;
        }

        static ParsedVersion parse(String raw) {
            if (raw == null) {
                return new ParsedVersion(new int[] { 0 }, 3, 0);
            }
            String lower = raw.trim().toLowerCase(Locale.US);
            if (lower.startsWith("v") && lower.length() > 1 && Character.isDigit(lower.charAt(1))) {
                lower = lower.substring(1);
            }

            int stage = 3;
            int stageIndex = -1;
            if (lower.contains("alpha") || lower.contains("dev")) {
                stage = 0;
                stageIndex = Math.max(lower.indexOf("alpha"), lower.indexOf("dev"));
            } else if (lower.contains("beta")) {
                stage = 1;
                stageIndex = lower.indexOf("beta");
            } else if (lower.contains("rc")) {
                stage = 2;
                stageIndex = lower.indexOf("rc");
            }

            String corePart = stageIndex >= 0 ? lower.substring(0, stageIndex) : lower;
            String prePart = stageIndex >= 0 ? lower.substring(stageIndex) : "";

            ArrayList<Integer> nums = new ArrayList<>();
            int current = -1;
            for (int i = 0; i < corePart.length(); i++) {
                char c = corePart.charAt(i);
                if (c >= '0' && c <= '9') {
                    current = current < 0 ? (c - '0') : (current * 10 + (c - '0'));
                } else if (current >= 0) {
                    nums.add(current);
                    current = -1;
                }
            }
            if (current >= 0) {
                nums.add(current);
            }
            if (nums.isEmpty()) {
                nums.add(0);
            }

            int preNum = 0;
            int foundPre = -1;
            for (int i = 0; i < prePart.length(); i++) {
                char c = prePart.charAt(i);
                if (c >= '0' && c <= '9') {
                    foundPre = foundPre < 0 ? (c - '0') : (foundPre * 10 + (c - '0'));
                } else if (foundPre >= 0) {
                    break;
                }
            }
            if (foundPre >= 0) {
                preNum = foundPre;
            }

            int[] arr = new int[nums.size()];
            for (int i = 0; i < nums.size(); i++) {
                arr[i] = nums.get(i);
            }
            return new ParsedVersion(arr, stage, preNum);
        }
    }
}

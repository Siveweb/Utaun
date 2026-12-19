package com.sive.utaun;
import android.app.Activity;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import android.app.AlertDialog;
import android.content.Intent;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private static final int FILE_REQ = 1;

    public class Bridge {
        @JavascriptInterface
        public void saveBase64(String name, String base64) {
            try {
                byte[] data = Base64.decode(base64, Base64.DEFAULT);
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues v = new ContentValues();
                    v.put(MediaStore.Downloads.DISPLAY_NAME, name);
                    v.put(MediaStore.Downloads.MIME_TYPE, "application/zip");
                    v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                    OutputStream out = getContentResolver().openOutputStream(uri);
                    out.write(data); out.close();
                } else {
                    File f = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), name);
                    FileOutputStream out = new FileOutputStream(f);
                    out.write(data); out.close();
                }
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Downloadに保存しました: " + name, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "保存に失敗: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }
    }

    private static final String HOOK =
        "(function(){if(window.__utaunHook)return;window.__utaunHook=1;" +
        "document.addEventListener('click',function(e){var a=e.target.closest('a[download]');" +
        "if(!a||!a.href||a.href.indexOf('blob:')!==0)return;e.preventDefault();" +
        "fetch(a.href).then(function(r){return r.blob()}).then(function(b){" +
        "var fr=new FileReader();fr.onload=function(){var s=fr.result;" +
        "AndroidBridge.saveBase64(a.download||'utaun.zip',s.substring(s.indexOf(',')+1));};" +
        "fr.readAsDataURL(b);});},true);})();";


    // "1.10" と "1.9" のようなバージョン文字列を数字ごとに比べる
    private static int compareVersions(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            int va = 0, vb = 0;
            try { if (i < pa.length) va = Integer.parseInt(pa[i].replaceAll("[^0-9].*$", "")); } catch (Exception e) {}
            try { if (i < pb.length) vb = Integer.parseInt(pb[i].replaceAll("[^0-9].*$", "")); } catch (Exception e) {}
            if (va != vb) return va - vb;
        }
        return 0;
    }

    private void checkForUpdates() {
        new Thread(() -> {
            try {
                // パソコン版のリリースがLatestでも誤作動しないよう、
                // リリース一覧から android- で始まるタグだけを見る
                URL url = new URL("https://api.github.com/repos/Siveweb/Utaun/releases?per_page=20");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestProperty("User-Agent", "Utaun-Android");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                String json = sb.toString();
                String current = "1.1";
                try {
                    current = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
                } catch (Exception e) {}
                String newestTag = "";
                String newestVersion = current;
                int pos = 0;
                while (true) {
                    int i = json.indexOf("\"tag_name\"", pos);
                    if (i < 0) break;
                    int a = json.indexOf('"', json.indexOf(':', i) + 1);
                    int b = (a >= 0) ? json.indexOf('"', a + 1) : -1;
                    if (a < 0 || b <= a) break;
                    String tag = json.substring(a + 1, b);
                    pos = b + 1;
                    if (!tag.startsWith("android-")) continue;
                    String version = tag.substring("android-".length());
                    if (compareVersions(version, newestVersion) > 0) {
                        newestVersion = version;
                        newestTag = tag;
                    }
                }
                if (!newestTag.isEmpty()) {
                    String t = newestTag;
                    String v = newestVersion;
                    runOnUiThread(() -> new AlertDialog.Builder(this)
                        .setTitle("アップデート確認")
                        .setMessage("新しいバージョン (" + v + ") が見つかりました。\nダウンロードページを開きますか？")
                        .setPositiveButton("開く", (d, w) -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Siveweb/Utaun/releases/tag/" + t))))
                        .setNegativeButton("あとで", null)
                        .show());
                }
            } catch (Exception e) {
                // オフライン時などは静かにする
            }
        }).start();
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                view.evaluateJavascript(HOOK, null);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> cb, FileChooserParams params) {
                fileCallback = cb;
                startActivityForResult(params.createIntent(), FILE_REQ);
                return true;
            }
        });
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        checkForUpdates();
    }

    @Override protected void onActivityResult(int req, int result, android.content.Intent data) {
        super.onActivityResult(req, result, data);
        if (req == FILE_REQ && fileCallback != null) {
            Uri[] uris = null;
            if (result == RESULT_OK && data != null && data.getData() != null) {
                uris = new Uri[]{data.getData()};
            }
            fileCallback.onReceiveValue(uris);
            fileCallback = null;
        }
    }

    @Override public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}

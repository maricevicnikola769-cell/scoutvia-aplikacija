package rs.scoutvia.app;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;
import com.getcapacitor.BridgeActivity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

// Scoutvia za Android. Most "ScoutviaAndroid" omogućava sajtu da:
//  - sačuva fajl (logo, izveštaj u Word-u) u Preuzimanja/Scoutvia,
//  - otvori Android štampu, gde se bira "Sačuvaj kao PDF".
// Aplikacija otvara samo tvoju Scoutvia adresu; spoljni linkovi idu u pregledač.
public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getBridge().getWebView().addJavascriptInterface(new Most(), "ScoutviaAndroid");
    }

    private static String cistoIme(String ime) {
        String s = ime == null ? "" : ime.replaceAll("[^\\w.\\- ]", "_").trim();
        if (s.isEmpty()) s = "scoutvia";
        return s.length() > 90 ? s.substring(0, 90) : s;
    }

    private void poruka(String tekst) {
        runOnUiThread(() -> Toast.makeText(MainActivity.this, tekst, Toast.LENGTH_LONG).show());
    }

    class Most {
        @JavascriptInterface
        public void sacuvaj(String ime, String base64, String mime) {
            try {
                byte[] podaci = Base64.decode(base64, Base64.DEFAULT);
                if (podaci.length > 30 * 1024 * 1024) throw new Exception("fajl je prevelik");
                String fajl = cistoIme(ime);
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.Downloads.DISPLAY_NAME, fajl);
                    cv.put(MediaStore.Downloads.MIME_TYPE, mime == null || mime.isEmpty() ? "application/octet-stream" : mime);
                    cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Scoutvia");
                    Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                    if (uri == null) throw new Exception("nema mesta za fajl");
                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        if (out == null) throw new Exception("fajl ne može da se otvori");
                        out.write(podaci);
                    }
                    poruka("Sačuvano u Preuzimanja/Scoutvia: " + fajl);
                } else {
                    File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                    if (dir == null) throw new Exception("memorija nije dostupna");
                    dir.mkdirs();
                    File f = new File(dir, fajl);
                    try (FileOutputStream out = new FileOutputStream(f)) { out.write(podaci); }
                    poruka("Sačuvano: " + f.getAbsolutePath());
                }
            } catch (Exception e) {
                poruka("Fajl nije sačuvan: " + e.getMessage());
            }
        }

        @JavascriptInterface
        public void stampaj(String ime) {
            runOnUiThread(() -> {
                WebView wv = getBridge().getWebView();
                PrintManager pm = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                String naziv = cistoIme(ime);
                pm.print(naziv, wv.createPrintDocumentAdapter(naziv),
                        new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build());
            });
        }
    }
}

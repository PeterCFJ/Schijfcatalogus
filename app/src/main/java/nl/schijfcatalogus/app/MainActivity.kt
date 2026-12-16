package nl.schijfcatalogus.app

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/**
 * Dunne Android-schil om de app (assets/index.html):
 *  - Google-barcodescanner (via Play-services, geen camerarechten nodig)
 *  - internetverzoeken zonder CORS-beperkingen
 *  - bestanden opslaan / openen (export en import)
 *  - trillen als terugkoppeling
 */
class MainActivity : AppCompatActivity() {

    private lateinit var web: WebView
    private var teBewaren: String? = null

    private val bewaarDocument =
        registerForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
            val inhoud = teBewaren
            teBewaren = null
            var gelukt = false
            if (uri != null && inhoud != null) {
                try {
                    contentResolver.openOutputStream(uri)?.use { it.write(inhoud.toByteArray(Charsets.UTF_8)) }
                    gelukt = true
                } catch (e: Exception) {
                    gelukt = false
                }
            }
            js("window.__saved($gelukt)")
        }

    private val openDocument =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@registerForActivityResult
            try {
                val tekst = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                js("window.__opened(${JSONObject.quote(tekst)})")
            } catch (e: Exception) {
                js("window.__toast(${JSONObject.quote("Bestand kon niet worden gelezen")})")
            }
        }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(Brug(), "Android")
        web.loadUrl("file:///android_asset/index.html")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                web.evaluateJavascript("(window.__back && window.__back()) ? 'ja' : 'nee'") { r ->
                    if (r == null || !r.contains("ja")) finish()
                }
            }
        })
    }

    private fun js(code: String) {
        runOnUiThread { web.evaluateJavascript(code, null) }
    }

    inner class Brug {

        @JavascriptInterface
        fun scan() {
            runOnUiThread {
                val opties = GmsBarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A)
                    .build()
                GmsBarcodeScanning.getClient(this@MainActivity, opties)
                    .startScan()
                    .addOnSuccessListener { b -> js("window.__scan(${JSONObject.quote(b.rawValue ?: "")})") }
                    .addOnCanceledListener { js("window.__scanCancel()") }
                    .addOnFailureListener { e -> js("window.__scanError(${JSONObject.quote(e.message ?: "onbekende fout")})") }
            }
        }

        @JavascriptInterface
        fun httpGet(id: String, adres: String) {
            thread {
                var status = -1
                var body = ""
                try {
                    val c = URL(adres).openConnection() as HttpURLConnection
                    c.setRequestProperty("User-Agent", "Schijfcatalogus/1.1 ( https://github.com/PeterCFJ/Schijfcatalogus )")
                    c.setRequestProperty("Accept", "application/json")
                    c.connectTimeout = 15000
                    c.readTimeout = 20000
                    status = c.responseCode
                    val stroom = if (status in 200..299) c.inputStream else c.errorStream
                    body = stroom?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                    c.disconnect()
                } catch (e: Exception) {
                    status = -1
                    body = e.javaClass.simpleName
                }
                js("window.__http(${JSONObject.quote(id)}, $status, ${JSONObject.quote(body)})")
            }
        }

        @JavascriptInterface
        fun saveFile(naam: String, inhoud: String) {
            runOnUiThread {
                teBewaren = inhoud
                bewaarDocument.launch(naam)
            }
        }

        @JavascriptInterface
        fun openUrl(adres: String) {
            runOnUiThread {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(adres)))
                } catch (e: Exception) {
                    js("window.__toast(${JSONObject.quote("Geen browser gevonden")})")
                }
            }
        }

        @JavascriptInterface
        fun openFile() {
            runOnUiThread { openDocument.launch(arrayOf("application/json", "text/*", "*/*")) }
        }

        @JavascriptInterface
        fun vibrate(ms: Int) {
            try {
                val v: Vibrator = if (Build.VERSION.SDK_INT >= 31) {
                    (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }
                v.vibrate(VibrationEffect.createOneShot(ms.toLong(), VibrationEffect.DEFAULT_AMPLITUDE))
            } catch (e: Exception) {
                // geen trilmotor: negeren
            }
        }
    }
}

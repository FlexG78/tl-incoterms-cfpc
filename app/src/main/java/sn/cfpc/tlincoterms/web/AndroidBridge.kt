package sn.cfpc.tlincoterms.web

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.widget.Toast

/**
 * Bridge JavaScript <-> Kotlin strictement limité.
 * Aucun accès filesystem arbitraire, validation de longueur sur chaque entrée.
 */
class AndroidBridge(
    private val context: Context,
    private val onOpenStudio: () -> Unit,
    private val onOpenProfile: () -> Unit,
    private val onSaveQrRecord: (title: String, payload: String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun getAppVersion(): String = "19.1-android"

    @JavascriptInterface
    fun isNativeAndroid(): Boolean = true

    @JavascriptInterface
    fun showToast(message: String) {
        val safe = message.take(180)
        mainHandler.post {
            Toast.makeText(context, safe, Toast.LENGTH_SHORT).show()
        }
    }

    @JavascriptInterface
    fun openNativeStudio() {
        mainHandler.post { onOpenStudio() }
    }

    @JavascriptInterface
    fun openNativeProfile() {
        mainHandler.post { onOpenProfile() }
    }

    @JavascriptInterface
    fun saveQrExercise(title: String, payload: String) {
        val safeTitle = title.take(120)
        val safePayload = payload.take(4000)
        mainHandler.post { onSaveQrRecord(safeTitle, safePayload) }
    }
}

package ma7moud3ly.fast.compose.bindings.resources

import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.readRawBytes
import io.ktor.http.isSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ma7moud3ly.fast.compose.interpreter.Args
import ma7moud3ly.fast.compose.interpreter.Registry
import ma7moud3ly.fast.compose.interpreter.StandIn
import kotlin.concurrent.Volatile

/** `GoogleFont(name)` of Android's downloadable fonts. */
internal data class PreviewGoogleFont(val name: String)

/** `GoogleFont.Provider(…)`; previews download from Google Fonts whatever the provider. */
internal object PreviewFontProvider

/** `GoogleFont`, for its `Provider`. */
private object GoogleFontNamespace

/**
 * Android's downloadable fonts: `GoogleFont(name)`, `GoogleFont.Provider(…)` and `Font(googleFont, fontProvider, weight,
 * style)`. Fonts are downloaded from Google Fonts by family name and kept for the process; the preview runs again once
 * a font arrives, and uses the default font if it can't be downloaded.
 */
internal fun Registry.googleFonts() {
    type<PreviewGoogleFont>("GoogleFont")
    function("GoogleFont(name, bestEffort)") { a -> PreviewGoogleFont(a.string("name")) }
    value("GoogleFont", GoogleFontNamespace)
    member<GoogleFontNamespace>("Provider(providerAuthority, providerPackage, certificates)") { _, _ -> PreviewFontProvider }
    // Before `Font(resId, …)`, which would take a GoogleFont as its resource.
    function("Font(googleFont: GoogleFont, fontProvider, weight, style)") { a -> googleFont(a) }
}

private fun googleFont(a: Args): Any {
    val font = a.typed("googleFont", PreviewGoogleFont(""))
    val weight = a.typed("weight", FontWeight.Normal)
    val style = a.typed("style", FontStyle.Normal)
    return when (val state = GoogleFontDownloads.state(font.name, weight, style)) {
        is FontDownload.Done -> try {
            platformFont("google:${font.name}:${weight.weight}:$style", state.bytes, weight, style)
        } catch (e: Exception) {
            a.warn("Google font '${font.name}' could not be loaded (${e.message}); the default font is used")
            StandIn("Font")
        }

        is FontDownload.Failed -> {
            a.warn("Google font '${font.name}' could not be downloaded (${state.message}); the default font is used")
            StandIn("Font")
        }

        FontDownload.Loading -> {
            a.runAgainWhen { GoogleFontDownloads.state(font.name, weight, style) != FontDownload.Loading }
            StandIn("Font")
        }
    }
}

internal sealed interface FontDownload {
    data object Loading : FontDownload
    class Done(val bytes: ByteArray) : FontDownload
    class Failed(val message: String) : FontDownload
}

/** Fonts from the Google Fonts CSS API, by family, weight and style; each is downloaded once per process. */
internal object GoogleFontDownloads {
    private data class Key(val family: String, val weight: Int, val italic: Boolean)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val client by lazy { HttpClient() }
    private val mutex = Mutex()

    @Volatile
    private var fonts: Map<Key, FontDownload> = emptyMap()

    /** The download of a font, started on the first call. */
    fun state(family: String, weight: FontWeight, style: FontStyle): FontDownload {
        val key = Key(family, weight.weight, style == FontStyle.Italic)
        fonts[key]?.let { return it }
        scope.launch {
            mutex.withLock {
                if (key in fonts) return@launch
                fonts = fonts + (key to FontDownload.Loading)
            }
            val result = try {
                FontDownload.Done(download(key))
            } catch (e: Exception) {
                FontDownload.Failed(e.message ?: e::class.simpleName ?: "error")
            }
            mutex.withLock { fonts = fonts + (key to result) }
        }
        return FontDownload.Loading
    }

    private suspend fun download(key: Key): ByteArray {
        val family = key.family.trim().replace(' ', '+')
        val css = client.get("https://fonts.googleapis.com/css2?family=$family:ital,wght@${if (key.italic) 1 else 0},${key.weight}")
        check(css.status.isSuccess()) { "HTTP ${css.status.value}" }
        val url = FONT_URL.find(css.bodyAsText())?.groupValues?.get(1) ?: error("no font file for '${key.family}'")
        val file = client.get(url)
        check(file.status.isSuccess()) { "HTTP ${file.status.value}" }
        return file.readRawBytes()
    }

    private val FONT_URL = Regex("""url\((https://[^)]+)\)""")
}

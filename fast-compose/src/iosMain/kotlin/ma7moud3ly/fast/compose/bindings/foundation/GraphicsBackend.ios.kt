package ma7moud3ly.fast.compose.bindings.foundation

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.platform.registerSkikoComposeImplementation

@OptIn(InternalComposeUiApi::class)
internal actual fun registerGraphicsBackend() = registerSkikoComposeImplementation()

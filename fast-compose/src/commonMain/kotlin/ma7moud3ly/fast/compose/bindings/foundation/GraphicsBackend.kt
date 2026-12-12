package ma7moud3ly.fast.compose.bindings.foundation

/**
 * Registers the platform's Compose graphics backend, so graphics values such as `PathEffect` and `ColorFilter` can be
 * built outside a window. Does nothing on Android and when the backend is already registered.
 */
internal expect fun registerGraphicsBackend()

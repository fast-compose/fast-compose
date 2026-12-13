# Resources

Code can use images, strings, colors and fonts from Android `R` and Compose Multiplatform `Res`, as in an app:

```kotlin
Image(painterResource(R.drawable.logo), contentDescription = null)
Text(stringResource(Res.string.title))
```

Resources are part of the full API, so they work in `FastComposePreview` and `FastComposeContent`. The files come
from a `ResourceProvider` that the host app supplies.

## Providing files

Pass a provider to the preview:

```kotlin
val resources = MemoryResources()
resources.put("drawable/logo.xml", logoXml)
resources.put("drawable-night/logo.xml", darkLogoXml)
resources.put("values/strings.xml", stringsXml)
resources.put("values-ar/strings.xml", arabicStringsXml)

FastComposePreview(code, resources = resources)
```

Or provide `LocalResourceProvider` around the preview instead:

```kotlin
CompositionLocalProvider(LocalResourceProvider provides resources) {
    FastComposePreview(code)
}
```

Files are laid out like Android `res/` or Compose Multiplatform `composeResources/`. `R.drawable.logo` and
`Res.string.title` resolve by type and name.

## Providers

| Provider | Reads files from |
|---|---|
| `MemoryResources` | Files you put in it, e.g. from drag and drop or an editor |
| `StorageResources` | A folder, through a `ResourceStorage` such as `FileStorage` |
| `UrlResources` | A base URL, downloading files when previews need them |
| `ChainResources` | Several providers in order, e.g. a module's folders first, then its dependencies' |

### MemoryResources

Holds the files you put in it with `put(path, bytes)`. Previews update when files change.

### StorageResources

`StorageResources(storage, scope)` reads a folder through a `ResourceStorage`, which lists paths with versions and
reads files. Only paths are listed up front, from the folders previews use; a file is read when a preview first needs
it, then cached. Call `refresh()` after files change.

- `FileStorage(folder)`, on the JVM and Android, uses `java.io`. On the JVM, `storage.watch { resources.refresh() }`
  follows changes.
- Other file systems, such as FileKit or Okio, need a small `ResourceStorage` adapter.

### ChainResources

`ChainResources(providers)` looks resources up in each provider in order. While an earlier provider is still reading
a match, later ones are not used, so a resource never flips from a dependency's version to the module's own.

`GradleLayout.resourceFolders(files, path)` lists a Kotlin file's resource folders by Gradle layout, most specific
first: its own source set (`src/androidMain/res`), source sets the host passes (e.g. of modules it depends on), then
its module's `commonMain` and `main` (`src/commonMain/composeResources`). With `DiskFiles` on the JVM:

```kotlin
val folders = GradleLayout.resourceFolders(DiskFiles, DiskFiles.pathOf(file))
val resources = ChainResources(folders.map { StorageResources(FileStorage(File(it)), scope) })
```

### UrlResources

`UrlResources(baseUrl, scope, fetch)` downloads files when previews need them. An optional `resources.json` file, an
array of paths, lists the files; without it, strings come from `values*/strings.xml` and images are found by trying
`.png`, `.webp`, `.jpg` and `.xml`.

## Variants

Variants follow the preview's `@Preview` settings and screen density:

| Qualifier | Examples |
|---|---|
| Locale | `values-ar`, `values-pt-rBR`, `values-b+pt+BR` |
| Night mode | `drawable-night` |
| Density | `drawable-mdpi` … `drawable-xxxhdpi` |

## Formats

- **Images:** PNG, JPEG, WebP, BMP and vector drawable XML. SVG is not supported yet. Vector files are recognized by
  their root element, also after an XML declaration or a license comment. In vectors, `@color/…`,
  `@android:color/…` and theme attributes (`?attr/…`, drawn black) are replaced by colors.
- **Strings:** `strings.xml`, with `%s`, `%d`, `%.2f` and `%1$s` arguments.
- **Colors:** `colors.xml`, read by `colorResource(R.color.x)` and by vector drawables.
- **Fonts:** TTF and OTF files in `font/`, read by `Font(R.font.x, weight, style)` and `Font(Res.font.x, …)`.
- **Downloadable fonts:** `Font(GoogleFont("Inter"), provider, weight, style)` downloads the font from Google Fonts by
  name, once per process. The provider is ignored. A font that can't be downloaded uses the default font, with a
  warning.

## Sound

`rememberSound(source, loop, volume)` loads a WAV or MP3 file, from the project or from a URL:

```kotlin
val music = rememberSound("files/theme.mp3", loop = true, volume = 0.5f)
val jump = rememberSound(Res.files.jump)
val radio = rememberSound("https://example.com/stream.mp3")

Button(onClick = { music.play() }) { Text("Start") }
```

- **Sources:** a path such as `"files/theme.mp3"`, `Res.files.theme` or `R.raw.theme` from the resource provider, or
  an `http`/`https` URL. Browsers stream URLs; Android, iOS and the desktop download them first.
- **Members:** `play()` resumes a paused sound and otherwise plays it from the beginning; `pause()`, `stop()`,
  `loop`, `volume` (0 to 1), `isPlaying` and `isLoaded`. `play()` before the file has loaded plays it once it has. These properties are Compose
  state, so UI that reads them updates when they change, also when a sound ends.
- **Players:** an `Audio` element in browsers, `MediaPlayer` on Android, `AVAudioPlayer` on iOS, and Java Sound on
  the desktop, with MP3 decoded by [javamp3](https://github.com/Delthas/JavaMP3). The desktop streams the sound as it
  decodes it, so long music doesn't fill memory.
- **Browsers** play sound only after the user has clicked or tapped the page, so start music from an `onClick`.
- The sound stops when it leaves the composition. A missing file, or a file that is neither WAV nor MP3, stays
  silent, with a warning. Without an audio device, e.g. on a server, the desktop plays nothing.

## Missing files

- A missing image draws a placeholder, and a missing string shows its name; both are logged as warnings.
- While a file is being read, images show a placeholder and nothing is logged.
- A missing font uses the default font. Fonts still being read do too, and the code runs again once they are read,
  since a `FontFamily` is often a top-level value built only once.

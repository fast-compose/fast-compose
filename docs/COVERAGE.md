# Compose API coverage

Fast Compose can only call Compose APIs that have a binding. This page shows how much of the Compose API is bound and
how that is measured.

Numbers are for version 0.4.0, checked against the Jetpack Compose 1.13 API (Compose Multiplatform 1.13.0 is based on
1.13.0-beta01) and the latest Material 3 API (Compose Multiplatform Material 3 1.13.0 in use).

## What it can run

**Kotlin.** Functions, default and named arguments, lambdas (also labeled), classes with secondary constructors, data
classes, objects, enums, interfaces, type aliases, extension functions and properties (also local ones), `when`, ranges, string templates, destructuring, `try`/`catch`/`throw`, collections
and their common operations, delegated properties (`by remember`, `by lazy`, classes with `operator fun getValue`/`setValue`, and host
`PropertyDelegate` values), and coroutines (`LaunchedEffect`, `launch`,
`delay`, `suspend` functions, `Flow`).

**Compose.** Layouts, `Text` and text fields, lazy lists and grids, pagers, state and effects, modifiers, drawing,
gestures, animations and transitions, `CompositionLocal`, Material 3 components, theming and icons, and network
images with Coil's `AsyncImage`, and WAV and MP3 sound with `rememberSound`.

No imports are needed: bound APIs work without `import` lines.

## Limitations

Fast Compose runs a large, practical subset of Kotlin and Compose, not all of it:

- **Only bound APIs.** Code can call the APIs that have bindings, plus anything declared in the code itself. On the
  JVM, hosts with a `JarResolver` also run the project's real library code, including library composables (see
  [Library code on the JVM](LIBRARY.md#library-code-on-the-jvm)). Elsewhere, an imported library API without a binding runs as a stand-in, with a warning: calls and members on it give stand-ins, conditions on
  it are false, loops over it are empty, it shows as empty text, and components use their defaults instead. So the
  screen around it still renders. A library class called with named arguments keeps them, so `Theme(background = …).background`
  reads back. A library container still shows its content lambda. ViewModel factories (`viewModel()`,
  `hiltViewModel()`, `koinViewModel()`) can't run; preview the composable that takes the screen's state instead. The same goes for other APIs without a binding: a missing member gives a stand-in
  (an unknown `Modifier` call is skipped), an unknown name gives a stand-in unless it is close to a known one (a
  typo such as `Txet` stays an error), and an unknown or invalid argument to a component is a warning.
- **Platform code.** An `expect` function whose `actual` is not loaded does nothing if it returns nothing, and
  fails otherwise. A default argument that fails gives the empty value of its type (`0`, `""`, `false`, `null`, an
  empty list), with a warning, so sample data still builds.
- **Platform APIs.** Previews report `Build.VERSION.SDK_INT` 30 (so dynamic colors stay off), and set
  `LocalInspectionMode` to `true`. `Integer`, `Locale`, `kotlin.time.Clock`, `Random`, `Regex` and `StringBuilder`
  work; `Context` and `View` run as stand-ins, and `java.time` too unless the host runs library code on the JVM. The lifecycle is always resumed, and window size
  classes come from the preview frame's size. Paging data built from lists (`PagingData.from`) shows as loaded. Rounded, Sharp and TwoTone icons show
  the Filled icon of the same name.
- **Types are not checked.** Type annotations are parsed and used for overloads and `is` checks, but a wrong type is
  reported when the code runs, not before.
- **Not every language feature.** Advanced features such as reflection are not supported yet; unsupported code
  shows a clear error where it occurs.
- **Interpreted speed.** Fast enough for UI, but heavy computation runs slower than compiled code. Code that runs for
  more than 2 seconds without a pause is stopped, so a runaway loop cannot freeze the host app.

## Summary

| Category | Covered | |
|---|---|---|
| Composables | 182 of 182 | 100% |
| Modifiers | 108 of 191 | 56% |
| `remember*` functions | 31 of 52 | 59% |
| Members of `*Defaults` objects | 242 of 702 | 34% |

## By library

### Composables

| Library | Covered |
|---|---|
| runtime | 4 of 4 (100%) |
| ui | 3 of 3 (100%) |
| material3 | 144 of 144 (100%) |
| foundation | 16 of 16 (100%) |
| foundation-layout | 9 of 9 (100%) |
| animation | 6 of 6 (100%) |

Material 3 1.13 is covered: the Expressive components (short navigation bars, wide navigation rails, button
groups, toggle buttons, FAB menus, loading indicators, wavy progress indicators, floating toolbars, flexible app
bars, `AppBarRow` and `AppBarColumn`, `AppBarWithSearch`, `BottomSheet`, `ModalWideNavigationRail`,
`SegmentedListItem`, `DropdownMenuGroup`, `DropdownMenuPopup`, `ScrollField`, `TimeScroll`, `SplitButtonLayout`,
`Label` and `Scrim`), the state-based text fields, sliders, search bars and list items, carousels (also
`HorizontalCenteredHeroCarousel` and `Modifier.carouselParallaxScrollEffect`) and selectable menu items,
`TimePicker`, `TimeInput`, `TimePickerDialog` and `VibrantTimePickerDialog`, `DateRangePicker`, `SwipeToDismissBox`,
`SecureTextField` and `OutlinedSecureTextField`, and `Modifier.nonInteractiveScrollbar`. Foundation
1.13's polygon shapes (`PolygonShape` and its builder, `MorphPolygonShape`, `toPolygonShape()`, `transform`) and input
length limits are covered too, and `BasicSecureTextField`, `FlexBox` and `Grid` with their configuration DSLs,
`BasicTooltipBox`, `SharedTransitionScope` and `CapturedAnimatedVisibility`.

### Modifiers

| Library | Covered |
|---|---|
| animation | 7 of 9 (77%) |
| foundation-layout | 36 of 59 (61%) |
| ui | 32 of 54 (59%) |
| material3 | 10 of 18 (55%) |
| foundation | 23 of 51 (45%) |

The common layout, drawing, gesture, scrolling, focus and graphics modifiers are covered, with `anchoredDraggable`,
`basicMarquee` and the shared-element and drag and drop modifiers (previews show one state and don't drag, so these
leave the modifier as it is). Not covered yet are mostly window insets, handwriting, rotary input and Foundation
1.13's `styleable` and `style*` modifiers.

### `remember*` functions

| Library | Covered |
|---|---|
| material3 | 17 of 21 (80%) |
| foundation | 9 of 17 (52%) |
| runtime | 3 of 6 (50%) |
| animation-core | 1 of 3 (33%) |
| ui | 1 of 4 (25%) |
| animation | 0 of 1 |

### Defaults

`*Defaults` objects hold hundreds of design tokens, such as `AlertDialogDefaults.TonalElevation`. The bound ones are
those previews use most: the color functions of buttons, icon buttons, cards, text fields, navigation items, list
items, chips, menus, segmented buttons, date pickers and search bars; elevation and border functions; and the sizes,
paddings, shapes and colors of top app bars, dialogs, drawers, sheets, snackbars, dividers and progress indicators.
Without a binding, a component still uses its default, and reading the token in code gives a stand-in with a warning.

## How it is measured

The [binding check](../binding-check) reads the official AndroidX API files in `binding-check/api` and compares them
with every registered binding:

- **Composables:** public top-level `@Composable` functions whose name starts with an uppercase letter.
- **Modifiers:** extension functions on `Modifier`.
- **`remember*` functions:** public top-level functions whose name starts with `remember`.
- **Defaults:** members of objects whose name ends with `Defaults`.

An API counts as covered when a binding with its name exists, for the same receiver. APIs in
`binding-check/excluded.txt` are left out, such as Android-only APIs (`AndroidView`) and runtime internals
(`ComposeNode`).

To produce the numbers:

```bash
./gradlew :binding-check:jvmTest
```

The full report, with every API not covered yet, is written to `binding-check/build/reports/binding-check.txt`.

## Correctness

Coverage counts names; the binding check also verifies each binding's signature against Compose. A build fails when
a binding has:

- a parameter Compose does not have
- a required parameter missing
- parameters in a different order than Compose
- a trailing lambda that fills a different parameter than in Compose
- a parameter that it declares but never reads

So calls written for Fast Compose use the same parameter names and order as real Compose. Optional parameters that a
binding does not support yet are listed as warnings in the report.

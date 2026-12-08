# Carbon Compose website (spike)

Documentation website written in Kotlin with [Kobweb](https://kobweb.varabyte.com) (Compose HTML),
using IBM's official [Carbon web components](https://web-components.carbondesignsystem.com)
(`@carbon/web-components`) for the UI, and the catalog app (Compose for Web, wasm) for live demos.

## How it works

- **Pages** are `@Page` composables in `pages/`; the route comes from the file name
  (`pages/components/ContentSwitcher.kt` → `/components/content-switcher`). Component pages are
  generated from `data/ComponentDoc.kt` through the shared `ComponentPage` template.
- **Carbon web components** (`cds-*` custom elements) are wrapped as composables in `carbon/`
  (`CarbonElements.kt`, `CarbonUiShell.kt`). Importing a component module registers its elements
  (`CarbonImports.kt`).
- **Theming**: the `--cds-*` CSS variables of the four Carbon themes are generated at runtime from
  `@carbon/themes` (and type classes from `@carbon/type`), see `CarbonTheme.kt`. The theme is a
  `cds--<theme>` class on `<html>`, restored before the first paint by an inline script in
  `build.gradle.kts`.
- **Demos**: `ComponentDemo` embeds `catalog/index.html?embed=<route>&theme=<theme>` in an iframe.
  The catalog reports its content height and follows theme changes through `postMessage`. The
  catalog wasm distribution is copied into the site by the `syncCatalogApp` task.
- **Fonts**: IBM Plex woff2 files are copied from `@fontsource` packages by `syncFonts`.

## Run

```shell
# Development server with live reload, at http://localhost:8080/carbon-compose/
./gradlew :website:kobwebStart -t

# Static export into website/.kobweb/site (uses Playwright; KOBWEB_EXPORT_BROWSER_PATH reuses a
# local Chrome instead of downloading one)
./gradlew :website:kobwebExport -PkobwebReuseServer=false -PkobwebEnv=DEV \
  -PkobwebRunLayout=STATIC -PkobwebBuildTarget=RELEASE -PkobwebExportLayout=STATIC

# Stop the server started by the commands above
./gradlew :website:kobwebStop
```

The exported site is meant to be served under `/carbon-compose/` (GitHub Pages), with the Dokka API
reference published in `api/`.

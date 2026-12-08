# Carbon Compose documentation website

Documentation website written in Kotlin with [Kobweb](https://kobweb.varabyte.com) (Compose HTML),
using IBM's official [Carbon web components](https://web-components.carbondesignsystem.com)
(`@carbon/web-components`) for the UI, and the catalog app (Compose for Web, wasm) for live demos.

## How it works

- **Docs pages** are markdown files in `src/jsMain/resources/markdown/`, converted to pages by the
  Kobweb markdown plugin (`markdown/getting-started/ImportLib.md` → `/getting-started/import-lib`).
  The page title comes from the `title` front matter. Code blocks, links and tables are rendered
  with Carbon elements (`markdown/MarkdownElements.kt`), and widgets can be called with
  `{{{ .components.widgets.Callout("info", "Note") ... }}}` (see `components/widgets/`). Kobweb
  doesn't support nested widget blocks: `GradleTabs` and its `GradleTabPanel`s are siblings.
- **Component pages** are `@Page` composables in `pages/components/`; the route comes from the
  file name (`ContentSwitcher.kt` → `/components/content-switcher`). Their content comes from
  `data/ComponentDoc.kt`, through the shared `ComponentPage` template.
- **Layout**: every page uses `SiteLayout` (Kobweb `@Layout`): UI shell, page title and demo frame.
- **Carbon web components** (`cds-*` custom elements) are wrapped as composables in `carbon/`
  (`CarbonElements.kt`, `CarbonUiShell.kt`). Importing a component module registers its elements
  (`CarbonImports.kt`).
- **Theming**: the `--cds-*` CSS variables of the four Carbon themes are generated at runtime from
  `@carbon/themes` (and type classes from `@carbon/type`), see `CarbonTheme.kt`. The theme is a
  `cds--<theme>` class on `<html>`, restored before the first paint by an inline script in
  `build.gradle.kts`.
- **Demos**: `DemoFrame` embeds `catalog/index.html?embed=<route>&theme=<theme>` in an iframe.
  The catalog reports its content height and follows theme and route changes through
  `postMessage`. As layouts are kept across navigations, a single frame serves every component
  page: it is pre-loaded off-screen once the browser is idle (except with data saving enabled),
  and only switches demos when navigating, without reloading the wasm app. The catalog wasm
  distribution is copied into the site by the `syncCatalogApp` task.
- **Fonts**: IBM Plex woff2 files are copied from `@fontsource` packages by `syncFonts`.

## Run

```shell
# Development server with live reload, at http://localhost:8080/carbon-compose/
./gradlew :docs-website:kobwebStart -t

# Static export into docs-website/.kobweb/site (uses Playwright; KOBWEB_EXPORT_BROWSER_PATH reuses a
# local Chrome instead of downloading one)
./gradlew :docs-website:kobwebExport -PkobwebReuseServer=false -PkobwebEnv=DEV \
  -PkobwebRunLayout=STATIC -PkobwebBuildTarget=RELEASE -PkobwebExportLayout=STATIC

# Stop the server started by the commands above
./gradlew :docs-website:kobwebStop
```

The exported site is meant to be served under `/carbon-compose/` (GitHub Pages), with the Dokka API
reference published in `api/`.

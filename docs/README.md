# Carbon Compose documentation website

Built with [Astro Starlight](https://starlight.astro.build/) and published to GitHub Pages by the
`publish-docs.yml` workflow.

## Structure

| Path | Content |
|---|---|
| `src/content/docs/` | Pages (Markdown/MDX). One page per component under `components/`. |
| `src/components/ComponentDemo.astro` | Embeds the live demo of a component. |
| `scripts/link-artifacts.mjs` | Copies the catalog wasm app and Dokka output into `public/`. |
| `dokka-custom-*.css`, `assets/` | Used by the Dokka API reference (Gradle), not by the website. |

## Component demos

Component pages embed minimal demos rendered by the catalog wasm app in a Compose canvas:

```mdx
<ComponentDemo route="button" name="Button" spec="button" />
```

- `route` is the catalog destination route (`Destination.kt`). The demo is loaded from
  `catalog/index.html?embed=<route>`, which renders only the minimal demo registered for that
  destination in `catalog/.../embed/EmbeddedDemos.kt` (no header, navigation or parameters).
- The frame auto-resizes to the demo content and follows the website's light/dark theme.
- The "Open full demo" button deep-links to the full catalog screen (`catalog/#<route>`).

To add a demo for a new component: register it in `embeddedDemos`, then add a page in
`src/content/docs/components/`.

## Local development

```bash
# From the repository root: build the catalog (and optionally the API reference)
./gradlew :catalog:wasmJsBrowserDistribution
./gradlew dokkaGenerate # optional

cd docs
npm install
npm run catalog # copies Gradle outputs into public/
npm run dev     # http://localhost:4321/carbon-compose/
```

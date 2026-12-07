// Copies Gradle build outputs into `public/` so that they are served by `astro dev` and bundled by
// `astro build`:
// - The catalog wasm app (`./gradlew :catalog:wasmJsBrowserDistribution`) -> public/catalog
//   Component pages embed its minimal demos (`catalog/index.html?embed=<route>`).
// - The Dokka API reference (`./gradlew dokkaGenerate`) -> public/api
import { cpSync, existsSync, rmSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const docsDir = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const rootDir = resolve(docsDir, '..');

const artifacts = [
  {
    name: 'Catalog (wasm)',
    from: resolve(rootDir, 'catalog/build/dist/wasmJs/productionExecutable'),
    to: resolve(docsDir, 'public/catalog'),
    task: './gradlew :catalog:wasmJsBrowserDistribution',
    required: true,
  },
  {
    name: 'API reference (Dokka)',
    from: resolve(rootDir, 'build/dokka/html'),
    to: resolve(docsDir, 'public/api'),
    task: './gradlew dokkaGenerate',
    required: false,
  },
];

let failed = false;
for (const { name, from, to, task, required } of artifacts) {
  rmSync(to, { recursive: true, force: true });
  if (!existsSync(from)) {
    console.warn(`${required ? '✖' : '⚠'} ${name}: not found, run \`${task}\` first.`);
    failed ||= required;
    continue;
  }
  cpSync(from, to, { recursive: true });
  console.log(`✔ ${name}: copied to ${to}`);
}

process.exit(failed ? 1 : 0);

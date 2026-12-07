// @ts-check
import { defineConfig } from 'astro/config';
import starlight from '@astrojs/starlight';

const repoUrl = 'https://github.com/gabrieldrn/carbon-compose';

// https://astro.build/config
export default defineConfig({
  site: 'https://gabrieldrn.github.io',
  base: '/carbon-compose',
  integrations: [
    starlight({
      title: 'Carbon Compose',
      description: 'Carbon Design System implementation with Kotlin Multiplatform and Compose Multiplatform.',
      logo: { src: './src/assets/carbon_docs_icon.png' },
      favicon: '/favicon.png',
      social: [{ icon: 'github', label: 'GitHub', href: repoUrl }],
      editLink: { baseUrl: `${repoUrl}/edit/main/docs/` },
      customCss: [
        '@fontsource/ibm-plex-sans/400.css',
        '@fontsource/ibm-plex-sans/600.css',
        '@fontsource/ibm-plex-mono/400.css',
        './src/styles/custom.css',
      ],
      sidebar: [
        { label: 'Overview', link: '/' },
        { label: 'Getting started', items: [{ autogenerate: { directory: 'getting-started' } }] },
        { label: 'Components', items: [{ autogenerate: { directory: 'components' } }] },
        { label: 'Test utilities', link: '/test-utils/' },
        {
          label: 'Resources',
          items: [
            { label: 'Catalog app', link: '/catalog/', attrs: { target: '_blank' } },
            { label: 'API reference', link: '/api/', attrs: { target: '_blank' } },
          ],
        },
      ],
    }),
  ],
});

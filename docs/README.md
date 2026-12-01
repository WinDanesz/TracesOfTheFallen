# Traces of the Fallen Wiki

Documentation for **Traces of the Fallen**, a Minecraft 1.12.2 adventure and worldgen mod.

Pages live in `docs/`, one folder per sidebar category. Each folder's `_category_.json` sets its label and order.
Screenshots are in `static/img/screenshots`, item icons (copied from the mod's textures) in `static/img/icons`.

## Local Development

The wiki is built using [Docusaurus](https://docusaurus.io/). To run it locally:

```bash
npm install
npm start
```

## Build

```bash
npm run build
```

This generates static content into the `build` directory, which can be served by any static hosting service.

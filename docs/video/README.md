# Hydra+ product animation

This is an editable **Remotion** project, not a pre-rendered video. It uses React, JavaScript and JSX to render a 1080 × 1920 portrait product animation (18 seconds, 30 fps). The Home, History and Drinks scenes use fictional, deterministic sample data and a bundled bottle image. It does not connect to real Android app data or the interactive HTML demo's browser storage.

## Preview and render

On a computer with Node.js 18 or newer:

```sh
cd docs/video
npm install
npm run studio
```

Remotion Studio opens in your browser; select `HydraProductVideo` and use the timeline. To export an MP4:

```sh
npm run render
```

The video is written to `out/hydra-product.mp4`. Remotion may need to download its supported browser on the first run. Audio is not included.

## Make it yours

- `src/sample-data.js` contains the fictional goal, intake, 30 daily totals, drinks and containers. These are fixed values so repeated renders match.
- `src/HydraProduct.jsx` contains the animated phone, scenes, text, styling and timing. The scenes start at frames 0, 165, 325 and 460.
- `src/index.jsx` sets the composition name, dimensions, frame rate and duration.
- `public/bottle.png` is the app's bottle asset. Use `staticFile()` for any other images you add.

For a hands-on browser demonstration instead, open `../hydra-demo.html`. It is a separate, self-contained interactive file; its data is stored locally in your browser. Open it with `?clean=1` to hide the explanatory sidebar for screen recording.

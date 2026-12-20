# ClojureScript Quest

An interactive ClojureScript course that runs entirely in the browser. One static page, no backend, no framework runtime.

**[Live demo →](https://dev-nagisa.github.io/clojurescript-quest/)**

The page is itself written in ClojureScript — the last lesson links to a source viewer that reads the very file it was compiled from, so you can match every concept in the course against real code.

## What's inside

**16 lessons** grouped into six stages — basics, core data, state, browser interop, engineering, advanced — covering values and prefix notation, `let` and scope, functions, conditionals, collections, destructuring, sequence abstractions, threading macros, atoms, `core.async`, JS interop, declarative UI, `cljs.spec`, the build pipeline and macros.

Several lessons are live widgets rather than prose:

- **条件与逻辑** — type a score, watch `if` branch at 59 vs 60
- **解构** — fill in a name and a role, see `{:keys [...]}` pull them apart
- **序列抽象** — feed a comma-separated list through `filter` → `map` → `reduce`
- **响应式状态** — click to drive an `atom` with `swap!` / `reset!`

**16 quiz questions**, one set per lesson, with hints and instant feedback.

**20 practice problems**（入门 / 简单 / 中等 / 挑战），each with examples, a reveal-able reference implementation and a completion toggle. Problem style follows [4ever-clojure](https://github.com/oxalorg/4ever-clojure) and [Clojure Koans](https://github.com/functional-koans/clojure-koans); all problem text is original.

**Progress persistence** — completed lessons, correct answers, solved problems and the playground input are saved to `localStorage` under `cljs-learning-progress`.

**Source viewer** — the build copies the pre-compilation `app.cljs` into `dist/source/`, so the "项目源码" page shows the real source with line numbers and a copy button.

## How it renders

No React, no Reatom, no hiccup runtime. The whole app is:

- a single `app-state` atom holding view, lesson id, quiz answers and problem state
- a `persist!` watch on that atom — every state change re-renders and writes to `localStorage`
- `render!` building an HTML string, with two delegated listeners (`click` and `input`) on the root node reading `data-action` attributes

That is deliberate: the point of the course is to show that declarative UI is a way of thinking, not a library you install.

## Run it

Requires a JDK (17+) and Node 20+.

```bash
npm install
npm run dev          # http://localhost:9630
```

Production build:

```bash
npm run build        # shadow-cljs release app + copy source into dist/
npm run serve        # serve the repo root, open http://localhost:3000
```

`index.html` loads `./dist/js/main.js`, so the built `dist/` directory sits next to it — no path rewriting needed for static hosting.

## Layout

```
index.html                          entry page
styles.css                          all styling
shadow-cljs.edn                     build config
src/main/cljs_learning/app.cljs     the entire app: data, state, render, events
scripts/copy-source.js              copies source into dist for the viewer
```

## Deploying

`.github/workflows/pages.yml` builds the app on every push to `main` and publishes it to GitHub Pages. To deploy elsewhere, run `npm run build` and upload `index.html`, `styles.css` and `dist/`.

## Credits

- Problem format inspired by [4ever-clojure](https://github.com/oxalorg/4ever-clojure) and [Clojure Koans](https://github.com/functional-koans/clojure-koans)
- Built with [shadow-cljs](https://github.com/thheller/shadow-cljs)

## License

MITNC-1.0. See [LICENSE](LICENSE).

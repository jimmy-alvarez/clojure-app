# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Leiningen-based Clojure 1.12 starter project (`clojure-app`). Entry point is `clojure-app.core/-main` (declared `:main ^:skip-aot` in `project.clj`).

`src/clojure_app/core.clj` is currently used as a scratchpad: alongside `-main`, it contains a series of self-contained Clojure exercises (data transformation challenges, atom/concurrency examples) with top-level `def`/`->>` forms that execute at load time. Treat these as REPL-driven learning exercises rather than production code — they are intentionally heterogeneous.

The placeholder test in `test/clojure_app/core_test.clj` asserts `(= 0 1)` and is expected to fail until real tests are written.

## Commands

```bash
lein run                              # run -main
lein test                             # run all tests
lein test :only clojure-app.core-test/a-test   # run a single test
lein repl                             # start nREPL (also see .nrepl-port for running REPL)
lein uberjar                          # build standalone jar in target/uberjar/
```

The repo includes `.clj-kondo/` and `.lsp/` caches and a `.calva/` directory — Calva (VS Code) and clojure-lsp are the expected dev tooling. A running nREPL writes its port to `.nrepl-port`; prefer evaluating in the live REPL over re-running `lein` for fast iteration.

## Conventions

Source uses `_` for namespace path segments (e.g. `clojure_app/core.clj` → `clojure-app.core`) per standard Clojure/Lein layout — don't rename directories to match the kebab-case namespace.

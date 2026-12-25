# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this repo is

A personal Clojure learning workspace (Leiningen project), not an application. The owner is a Java engineer learning Clojure; recent work (schema.core lessons, reviews, challenges 12–13) is prep for a presentation on `prismatic/schema`. Files are meant to be read and evaluated top-to-bottom in a REPL, not run as a program.

## Commands

```bash
lein repl                 # interactive REPL (primary workflow)
lein run                  # runs clojure-basics.core/-main (just prints Hello, World!)
lein test                 # runs test/ — only the Leiningen template test, which fails on purpose (= 0 1)
lein test :only clojure-basics.core-test/a-test   # single test
```

Evaluate a single lesson file in the REPL:

```clojure
(load-file "src/clojure_basics/topics/schema_coercion.clj")
```

Loading a file executes all its top-level `println` forms — that's how the lessons "show" results.

## Layout and conventions

Under `src/clojure_basics/`:

- `topics/` — one lesson per file. Examples are top-level forms with trailing `; prints ...` comments showing expected output, separated by `; ----` banner comments. Explanations often draw comparisons to Java.
- `challenges/` — exercises with a requirements comment block at the top; the user implements them. `challenge_10.clj` depends on `challenge_10_utils.clj` (first multi-namespace challenge); `topics/namespaces.clj` similarly requires `topics/namespace_helpers.clj`.
- `review/` — review exercises for the schema.core lessons, written as prompts with empty space for the user to fill in ("Sem esqueleto pronto"), sharing a food-delivery domain across files. Some prompts ask the user to write a prediction before running code.

Conventions to follow when adding material:

- Namespace must match the path (`clojure-basics.topics.schema-coercion` ↔ `topics/schema_coercion.clj`, dashes → underscores).
- Earlier topics/challenges are commented in English; the schema-track lessons, reviews, and challenges 12–13 are commented in Portuguese (Brazilian), with domain names like Nubank/delivery. Match the language of the surrounding track.
- When adding a topic or challenge, add a row to the corresponding table in `README.md`.
- Exercise files for the user (challenges, reviews) should state requirements but leave the implementation for the user to write.

## Dependencies

Clojure 1.12.2, `prismatic/schema` (schema.core, schema.coerce, schema.utils), `prismatic/schema-generators` (`schema-generators.generators`), and `org.clojure/test.check` (generators, properties, quick-check).

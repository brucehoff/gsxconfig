# gsxconfig

Swing desktop utility for configuring a Roving Networks WiFly GSX module over its
telnet command interface (default ad-hoc address `169.254.1.1`, port 2000).
"Upload" reads the device's current settings; "Download" writes wi-fi credentials
(or the full configuration) back to the device and verifies them.

## Build & run

```sh
mvn package
java -jar target/gsxconfig.jar
```

Requires JDK 9+ to build (compiles with `--release 8`, so it runs on Java 8+).
Produces a self-contained jar (commons-net 3.3, JUnit 4.11, Hamcrest 1.3 bundled),
same as the original.

## Provenance: reconstructed source

The original source was lost. This tree was rebuilt on 2026-12-17 by decompiling
`original/gsxconfig.jar` (built 2021-07-15 with Maven / JDK 1.8.0_292) using
Vineflower, then hand-edited until the compiled output matched the original.

Verification:
- Every class in package `gsxconfig` compiles to the same bytecode instruction
  sequence as the original (same opcodes, local-variable slots, exception tables,
  member order, inner-class numbering). The remaining differences come only from
  the compiler: constant-pool layout (`ldc` vs `ldc_w`), and javac 9+ no longer
  marks anonymous classes `final` (`GSXConfig$2`).
- Local variable names come from the original debug info, so they're the real
  names. Interface parameter names and catch variables were filled in by hand.
- The rebuilt fat jar has the same entries as the original, and the bundled
  third-party classes are byte-identical.

Things the bytecode can't recover:
- Comments, javadoc, and the exact formatting.
- Code inside `if (VERBOSE)` / `if (VERBOSE2)` blocks, which javac removed because
  the flags are compile-time `false`. The logging lines in `GSXConfig.connect` are
  placeholders, and so is an empty anonymous class in `GSXConfig.getInput`, which is
  only there so the reader thread keeps the class name `GSXConfig$2`. Each one is
  marked with a comment.

Notes on layout (kept to match the original artifact):
- `GSXConfigTest` (a JUnit test that needs a live device) is in `src/main`, and
  JUnit is a compile-scope dependency, because the original jar shipped them that
  way.
- `Corr` and `CRLF` are unrelated scratch utilities with their own `main` methods.
  They were in the original jar.

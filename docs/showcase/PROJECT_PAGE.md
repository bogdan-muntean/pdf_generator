# PDF Generator: one CV, many tailored versions

*A local-first tool that keeps CVs and cover letters as structured data and generates a clean, ATS-friendly PDF
for every job application. Java 21 · Spring Boot · React · TypeScript.*

Source code: <https://github.com/bogdan-muntean/pdf_generator>

![A CV generated from a fictional sample](images/cv-base.png)

## The problem

Applying to jobs means sending a slightly different CV and cover letter every time: another job title, a reordered
skills list, a different paragraph for each company. Copying a Word document for each application leads to dozens
of near-identical files, and a fix in one of them never reaches the others. Online CV builders solve the layout but
store your personal data on someone else's server.

## The idea

Keep **one base document** as data, and create **variants** that store only what is different:

```
cv-en                           the general CV
└── cv-en-fullstack             another job title and skills order
    └── cv-en-fullstack-acme    one changed bullet for one company
```

A variant is a patch over its parent, not a copy. Fix a typo in the base and every variant follows. A variant can have
variants of its own (up to five levels), and each language is its own base (`cv-en`, `cv-ro`). Cover letters work the
same way: one letter with `[Company Name]` placeholders, and one small variant per company.

Everything runs on the user's own computer: no account, no server, no network calls.

## What it does

- **CVs and cover letters** as separate modes, each with its own rules and themes (two cover-letter themes: a
  classic and a modern one).
- **Browser-based editor** with a live PDF preview, undo/redo, reordering with arrow buttons, photo upload, and a
  *revert* button that shows what a variant changes compared with its parent.
- **ATS-friendly PDFs:** the text can be selected, copied and read back in the right order by recruiting software.
- **One-click install on Windows:** double-click an installer that finds or installs Java, builds the app and creates a
  desktop shortcut. Double-click the shortcut to use it.
- **Safe with your data:** one-file backup and restore (checked completely before anything changes), and deleting a
  document together with its variants is recoverable.

| A CV that is a variant of a variant | A cover letter in the "modern" theme |
|---|---|
| ![A CV that is a variant of a variant](images/cv-variant-of-variant.png) | ![A cover letter, modern theme](images/letter-modern.png) |

*All examples use a fictional person.*

## How it works

```
YAML files → load the chain (base → variant → variant) → apply patches → validate → HTML → PDF
```

Four engineering decisions that shaped it:

1. **Variants are patches on a plain tree, addressed by stable ids.** Every section and item has an `id`, so a variant
   never breaks when the base is reordered or renamed. When you save a variant, the app computes the difference from
   its parent and stores only that. The core property, `apply(parent, diff(parent, edited)) == edited`, is covered by
   tests.
2. **Hexagonal architecture, enforced by the build.** The domain knows nothing about Spring, YAML or PDF libraries;
   ArchUnit tests fail the build if a dependency points the wrong way. Adding cover letters meant adding a document
   type and a theme, not rewriting the engine.
3. **PDFs that machines can read.** Typeset text often extracts as scrambled order or broken ligatures. The renderer
   turns ligatures off and keeps text in normal flow, and end-to-end tests extract the text back from the real PDF
   and check the reading order, fonts, colours and links.
4. **Security even though it is local.** The server only listens on `127.0.0.1`; mutating requests from other sites
   are rejected; dangerous actions need a custom header a web page cannot send; uploaded photos are identified by their
   bytes and stripped of location data; restoring a backup is validated against path traversal and zip bombs, and rolls
   back on failure.

## Numbers

| | |
|--|--|
| Backend | about 5,900 lines of Java 21 |
| Editor | about 2,200 lines of TypeScript / React |
| Tests | 192 Java tests + 32 frontend tests, all run by one command (`mvnw verify`) |
| Documents | 31 architecture decision records, a user guide, an architecture overview, a data-format reference |

## Stack

Java 21 · Spring Boot 4 · picocli · Thymeleaf · OpenHTMLtoPDF / Apache PDFBox · SnakeYAML · ZXing ·
React 19 · TypeScript · Vite · Vitest · JUnit 5 · AssertJ · ArchUnit · Maven (wrapper)

## How it was built

The project was built with AI assistance (Claude Code). Technical choices were delegated to an "architect" agent
instead of being decided ad hoc, and every choice is written down as an ADR with the question, the decision, the
reasons and the rejected alternatives, so the reasoning can be reviewed. The result was checked by the test suite and
by inspecting the generated PDFs, not only by reading code.

## Try it

1. Download the project from GitHub (*Code → Download ZIP*) and unzip it.
2. Double-click `Install PDF Generator.bat`.
3. Open **PDF Generator** from the Desktop shortcut.

More in the [user guide](../USER_GUIDE.md) and the [architecture overview](../ARCHITECTURE.md).

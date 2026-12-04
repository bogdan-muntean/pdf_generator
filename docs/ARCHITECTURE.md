# Architecture

An overview for people who read or change the code. Every non-trivial choice has an ADR in [adr/](adr/README.md);
the conventions are in [../CLAUDE.md](../CLAUDE.md). The data format is in [DATA_FORMAT.md](DATA_FORMAT.md).

## 1. What it is

A local-only application: one Java 21 jar (Spring Boot) that renders YAML documents to PDF and serves a small
React editor on `127.0.0.1`. No database, no accounts, no network calls while running.

```
 browser (React editor) ──HTTP──▶ web adapter ─┐
 CLI (picocli) ────────────────────────────────┼─▶ application ──▶ domain
 desktop launcher (tray, shortcut) ────────────┘    (use cases,      (tree, overlay,
                                                     ports)           model, mapping)
        ports:  DocumentRepository  AssetSource  PdfRenderer  ThemeCatalog  DataArchive
        adapters: YAML files        │            Thymeleaf +   classpath     ZIP files
                  (data folder)     │            OpenHTMLtoPDF index.txt
```

## 2. Layers (hexagonal) and packages

Dependencies point **inward only**; `ArchitectureTest` (ArchUnit) fails the build if a rule is broken.

| Layer | Package `com.pdfgen…` | What lives there |
|-------|----------------------|------------------|
| domain | `domain.tree` | immutable raw trees (maps/lists), id generation, the starter documents |
| domain | `domain.overlay` | variant operations (`set` `unset` `add` `remove` `order`), `OverlayEngine`, `OverlayDiff` |
| domain | `domain.model` | typed records: `Document`, `Person`, `Letter`, `Section`, sealed `SectionContent`, `DocumentTypeRules` |
| domain | `domain.mapping` | raw tree → typed model with validation (`DocumentMapper`), field-level problems |
| application | `application` | use cases (`DocumentService`, `PhotoLibrary`, `BackupService`) and the ports |
| adapters | `adapters.storage` | YAML repository confined to the data folder, canonical YAML writer, ZIP archive |
| adapters | `adapters.render` | HTML (Thymeleaf), PDF (OpenHTMLtoPDF), fonts, QR codes, theme catalog |
| adapters | `adapters.web` | REST controllers, error mapping, the local-host request filter |
| adapters | `adapters.cli` | `list`, `render`, `serve` commands |
| adapters | `adapters.desktop` | single-instance lock, tray icon, browser opening, clean shutdown |
| bootstrap | `bootstrap` | Spring wiring (`WiringConfig`), properties, port finder |

The domain imports no framework, no Jackson and no PDF library.

## 3. The data model

- A document is **a tree** `meta` / `person` / `letter` (cover letters) / `sections`. `meta.type` is `cv` or
  `cover-letter`. Sections have a `kind` (`contact`, `text`, `entries`, `categories`, `list`, `lines`) and items.
- **Every section and item has a stable `id`.** Variants refer to ids, never to array positions or titles, so
  reordering or renaming the base never breaks a variant.
- Per-type rules (which kinds, whether a photo, QR code or letter block is allowed) live in one place,
  `DocumentTypeRules`; the mapper enforces them and the editor receives them from the server.
- Content is separate from presentation: the same data renders in any theme of its type.

## 4. Variants: patches over a raw tree

A variant file is `extends: <parent>` plus a list of operations. Resolving a document means loading its chain (base →
… → document), applying each variant's operations in order on a **raw tree** (plain maps and lists, so the overlay
engine knows nothing about CVs), and only then mapping and validating the result.

```
load chain → apply ops level by level → map + validate → HTML → PDF
```

The editor shows the full resolved document. On save, `OverlayDiff` computes the operations that turn the parent
into the edited document, and only those are written. The tested invariant is
`apply(parent, diff(parent, edited)) == edited`, and the YAML writer keeps `load(write(tree)) == tree`.
Chains are resolved only by `DocumentService.loadChain`: it detects cycles, missing parents and more than 5 levels.

## 5. Rendering

1. `HtmlRenderer` picks the theme folder `themes/<type>/<name>/` (checked against `themes/index.txt` through the
   `ThemeCatalog` port) and fills `document.html` with **Thymeleaf**, escaping all text. A helper object
   (`ThemeHelper`) supplies what templates need (contact grouping, link labels, defaults).
2. The HTML is normalised with jsoup and handed to **OpenHTMLtoPDF** (PDFBox 3), which writes the PDF with
   embedded fonts (bundled Carlito, Liberation Serif and Sans; system Calibri/Arial/Times when present).
3. Two rules keep the PDF readable by recruiting software (ATS): OpenType ligatures are **disabled**
   ([ADR-0019](adr/0019-disable-gsub-ligatures.md)) and theme text stays in **normal flow**, with no absolute
   positioning or floats on text ([ADR-0020](adr/0020-themes-keep-text-in-flow.md)). End-to-end tests extract
   the text back from the PDF and check the order.
4. Rendering is deterministic: same input, same content; no network, QR codes are generated locally.

Adding a theme: a folder with `document.html` and `style.css`, plus a line in `themes/index.txt`;
`ThemeCatalogTest` fails if they disagree.

## 6. The editor

React 19 + TypeScript + Vite, built into the jar's static resources by Maven (frontend-maven-plugin; Node is
downloaded into `frontend/node`).

- State is a draft with an **undo/redo history**; a word typed in one field is one step.
- A debounced **live preview** posts the unsaved draft to `/api/preview`; stale requests are cancelled.
- The server tells the editor what the document type allows (`rules`: section kinds, photo, QR, themes), so the
  browser does not guess.
- Saving uses optimistic locking with a content hash (`If-Match`): a file changed on disk is detected, not overwritten.

## 7. Storage

`FileDocumentRepository` reads and writes `<data>/<id>.yaml` and nothing outside the data folder. Saves go through a
temp file and an atomic move, and keep the previous version in `.history/<id>/` (newest 20). SnakeYAML is configured
strictly: safe constructor only, no duplicate keys, low alias limits, and numbers, dates and `yes/no` stay text.

## 8. Security (local does not mean careless)

- The server binds to `127.0.0.1` only.
- Template output is escaped; document ids and asset paths are validated against the data folder (no traversal).
- A filter rejects cross-site mutating requests (`Sec-Fetch-Site`, `Origin`). Dangerous actions (shutdown, delete,
  backup, restore) also need a custom `X-Pdfgen-Action` header, which a web page from another site cannot send.
- **Photo upload:** raw image bytes (not multipart, so no cross-site form post), type taken from magic bytes (never
  the file name or header), size limit, JPEG metadata (EXIF/GPS/comments) stripped, files never overwritten, and only
  allow-listed images are served back.
- **Restore** validates everything before changing anything: manifest and SHA-256 per file, safe entry names (no `..`,
  drive letters, Windows reserved names, case-insensitive duplicates), entry and size limits against zip bombs, every
  YAML parsed. It writes a safety ZIP, swaps the data, and rolls back on failure.
- **Delete** with its variants is all-or-nothing, checked against the list the user confirmed, with a recoverable ZIP.
- Personal data lives in the git-ignored `data/` folder; the repository only has fictional samples.

## 9. Desktop and packaging

One fat jar with two modes: `render` (CLI) and `serve` (web). `create-shortcut.ps1` installs a **copy** of the jar
into `app\` and creates shortcuts that run it with `javaw` (no console). The copy means rebuilding never touches the
jar of a running app. The app picks a free port, is single-instance (a lock/port file plus a ping), shows a tray icon
and shuts down cleanly through `POST /api/shutdown`. `Install PDF Generator.bat` + `installer/JavaSetup.ps1` find or
install JDK 21 and build with the checksum-verified Maven Wrapper ([ADR-0030](adr/0030-setup-on-a-new-computer.md)).

## 10. Testing

`mvnw verify` runs everything: **192 Java tests** and **32 frontend tests** (Vitest).

| Level | Examples |
|-------|----------|
| Unit (domain) | overlay operations, diff and round trip, mapper validation, per-type rules |
| Integration | YAML repository, canonical writer, ZIP archive, HTTP endpoints (MockMvc), photo library |
| End-to-end | sample YAML → real PDF → assert page count, text in reading order, fonts, colours, links |
| Architecture | ArchUnit: layer direction, no framework in the domain |
| Frontend | editor flows, variants, create, upload, delete, backup/restore, hover styles |

Tests never depend on the owner's personal files: they use `samples/` and temporary folders.

## 11. Decisions

The log is in [adr/](adr/README.md). Decisions were taken by a *lead architect* agent, not asked of the owner, and
each ADR records the question, the decision, the reasons and the alternatives that were rejected.

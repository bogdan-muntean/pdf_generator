# pdf-generator

Local generator for career documents: **CVs and cover letters**. Keep **one base document** as data and create
**variants** (change content, items, order or section titles) without copying the whole document. A variant can
have variants of its own (for example `cv-en` → `cv-en-fullstack` → `cv-en-fullstack-luxoft`).
It runs only on your machine and makes no network calls.

## Documentation

| For | Read |
|-----|------|
| Using the app (variants, cover letters, backup, delete…) | [docs/USER_GUIDE.md](docs/USER_GUIDE.md) |
| Writing documents by hand (YAML format) | [docs/DATA_FORMAT.md](docs/DATA_FORMAT.md) |
| Understanding or changing the code | [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [CLAUDE.md](CLAUDE.md) |
| Why things are the way they are | [docs/adr/](docs/adr/README.md) (31 decision records) |
| Roadmap | [docs/PLAN.md](docs/PLAN.md) |
| Presenting the project (personal page, LinkedIn) | [docs/showcase/](docs/showcase/PROJECT_PAGE.md) |

## Install on a new computer

You need only Windows 10/11 and an internet connection the first time. Git, Maven and Node are not needed.

1. On GitHub: **Code → Download ZIP**. Unzip it into a normal folder (for example `Documents\pdf_generator`; not a
   OneDrive/synced folder). If Windows asks about a file downloaded from the internet, choose *Run* (or right-click the
   ZIP → *Properties* → *Unblock* before unzipping).
2. Double-click **`Install PDF Generator.bat`**.
   - If Java 21 is missing, it offers to install it: type `y` and press Enter.
   - It then builds the app; the first time this takes a few minutes and downloads Maven, Node and the libraries.
   - At the end it says *Done* and waits for a key. If something fails, it says what, plus the log file
     (`logs\install-….log`).
3. Start the app from the **PDF Generator** shortcut on the Desktop or in the folder.

**Update:** first make a *Backup…* in the app (or copy the `data\` folder). Then download the new ZIP, unzip it over
the old folder or into a new one (copy `data\` into it), and double-click `Install PDF Generator.bat` again.

**Uninstall:** quit the app, delete the folder and the *PDF Generator* shortcuts (Desktop, Start Menu). If Java was
installed by the installer, it can be removed from *Settings → Apps* (*Microsoft Build of OpenJDK*).

## Requirements
- Java 21 (JDK). The installer finds it, or offers to install it. Maven comes with the project (`mvnw.cmd`, the Maven
  Wrapper) and Node is downloaded by the build.
- Windows: Calibri/Arial are used from `C:\Windows\Fonts` when available; otherwise the bundled Carlito font is used.

## Quick start

**Double-click `Install PDF Generator.bat`.** It builds the app and creates the **PDF Generator** shortcut on the
Desktop and in this folder (see *Install on a new computer* above). Run it again after changing the code: it rebuilds, closes the
running app (after asking) and installs the new version into `app\`, which is what the shortcut runs.

The same from a terminal, with options:

```bat
powershell -ExecutionPolicy Bypass -File create-shortcut.ps1            :: Desktop + this folder
powershell -ExecutionPolicy Bypass -File create-shortcut.ps1 -StartMenu :: + Start Menu
```

It creates **PDF Generator** on the Desktop and also in this project folder (`PDF Generator.lnk`, git-ignored;
`-NoFolderShortcut` skips it).

Double-click **PDF Generator**:
- the app uses port 8080, or **any free port** if 8080 is taken, and opens the browser at the right address;
- a tray icon (bottom right, near the clock) offers *Open viewer* and *Quit*. Double-clicking it opens the editor;
- starting it again while it runs just opens the browser at the running copy;
- **Quit** (tray or the *Quit app* button) first stops the web server and frees the port, then closes the app.

## Editing in the app

The screen has three columns: **documents** | **editor** | **PDF preview**. The **CVs | Cover letters** switch at the
top of the documents column selects the mode; variants are listed under the document they extend.

- **+ new document** (choose CV or cover letter), **+ variant** on any document, **delete** (removes the document and
  all its variants, with a recoverable copy), **Save** (Ctrl+S), **Undo/Redo**, **Download PDF**.
- A variant opens as the full document; only what differs from its parent is stored, and *revert* goes back to the
  parent's version.
- Cover letters have a *Letter* card and two themes (*Classic*, *Modern*); CVs can have an uploaded photo.
- **Backup…** saves everything into one ZIP wherever you choose; **Restore…** brings it back (checked first, with a
  safety copy of your current data).

Everything is explained, with examples and troubleshooting, in the [user guide](docs/USER_GUIDE.md).

Other launchers:

```bat
start.bat                  :: same app, with a console window showing the logs (Ctrl+C = Quit)
render.bat list            :: list documents in data\
render.bat render cv-en    :: write output\CV_....pdf
render.bat render --all
```

If the shortcut does nothing visible, see `logs\pdf-generator.log`.

Without the `.bat` files:

```bat
mvnw package
java -jar target\pdf-generator.jar serve
java -jar target\pdf-generator.jar render --all --pdfgen.data-dir=samples
```

## Your documents
- `data/` is **git-ignored** (personal data). It can be its own private git repository.
- Format reference: [docs/DATA_FORMAT.md](docs/DATA_FORMAT.md)
- Fictional examples: [samples/](samples/)
- **Adding a theme:** a folder `src/main/resources/themes/<type>/<name>/` with `document.html` and `style.css`,
  plus the line `<type>/<name>` in `themes/index.txt` (ADR-0027).

## Settings
`src/main/resources/application.yml`, or override any of these on the command line:

| property | default | meaning |
|----------|---------|---------|
| `pdfgen.data-dir` | `data` | documents + assets |
| `pdfgen.output-dir` | `output` | where `render` writes PDFs |
| `pdfgen.system-font-dir` | `C:/Windows/Fonts` | Calibri/Arial source; empty = bundled fonts only |
| `pdfgen.preferred-port` | `8080` | viewer port if free, otherwise a free port is chosen (always bound to 127.0.0.1) |

## Development
- `mvnw verify` builds everything and runs all tests: Java (unit, integration, end-to-end PDF, architecture rules)
  and the editor's Vitest tests. The first build downloads Node into `frontend\node`.
- Editor UI: `frontend/` (React + TypeScript + Vite). For UI work run the app, then `cd frontend && npm run dev`
  (hot reload on http://localhost:5173, API proxied to port 8080).
  Quick Java-only build: `mvnw package -Dskip.npm -Dskip.installnodenpm`.
- Architecture and conventions: [CLAUDE.md](CLAUDE.md). Plan: [docs/PLAN.md](docs/PLAN.md). Decisions: [docs/adr/](docs/adr/).
- A theme is `src/main/resources/themes/<type>/<name>/document.html` + `style.css`
  (Thymeleaf + CSS 2.1 / paged media, rendered by OpenHTMLtoPDF). Theme rules:
  - use `th:text` (escaped) for all document text;
  - keep text in normal flow: no `position: absolute/fixed` or `float` on text, and tables for columns
    ([ADR-0020](docs/adr/0020-themes-keep-text-in-flow.md)). Otherwise the PDF's text order breaks for ATS;
  - fonts: `Calibri, Carlito` / `Arial, Carlito`, icons `"FA Solid"` / `"FA Brands"`.

## Third-party assets
See [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).

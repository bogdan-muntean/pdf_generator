# User guide

PDF Generator keeps your **CVs and cover letters as data** and turns them into PDFs on your own computer.
Nothing is uploaded anywhere. This guide is for the person who uses the app; for the file format see
[DATA_FORMAT.md](DATA_FORMAT.md), for the internals see [ARCHITECTURE.md](ARCHITECTURE.md).

## 1. The idea in two minutes

- A **base document** is a complete CV or cover letter, for example `cv-en`.
- A **variant** is a copy of a document that changes only what you want, for example `cv-en-fullstack` (another job
  title and a reordered skills list). It stores only the **differences**. Everything you do not change keeps
  following the document it extends, so fixing a typo in the base fixes every variant too.
- A variant can have variants of its own, up to 5 levels:
  `cv-en` → `cv-en-fullstack` → `cv-en-fullstack-luxoft` (the CV tailored for one company).
- Another language is **its own base document** (`cv-ro`), not a translation of fields.
- CVs and cover letters are separate: the **CVs | Cover letters** switch at the top of the left column shows one
  kind at a time.

## 2. Installing and starting

See the [README](../README.md#install-on-a-new-computer): download the project, double-click
**Install PDF Generator.bat**, then start the app from the **PDF Generator** shortcut (Desktop or the project folder).

- The app opens in your browser. It uses port 8080, or a free port if that one is taken, and listens on your own
  computer only.
- A tray icon (near the clock) offers *Open viewer* and *Quit*. Starting the app again just opens the browser at
  the running copy.
- **Quit app** (bottom of the left column, or the tray icon) stops it and frees the port.

## 3. The screen

Three columns: **documents** | **editor** | **PDF preview**. The preview follows what you type, before you save.

### Documents
- **+ new document** asks for a *type* (CV or cover letter) and a *name* (lowercase letters, digits, `-`, `_`, `.`;
  it becomes the file name, e.g. `cv-de`). A new CV starts with contact, summary, experience, education, skills and
  languages; a new letter with sender, recipient and body.
- Click a document to open it. Variants appear under the document they extend.
- **+ variant** next to any document creates a variant of it.
- **delete** removes a document **and every variant built on it** (see section 7).
- Files the app cannot read are listed under **Needs fixing**, with the reason.

### Editor
Each section is a card. Change its title or its items, move things with ↑ ↓, remove with ✕, add with *+ entry*,
*+ bullet*, *+ category*, *+ add section*. Problems (for example an empty heading) show under the field and at the
top.

- **Undo / Redo** (Ctrl+Z / Ctrl+Y): a word typed in one field is one step. **Discard** goes back to the saved
  version, and can itself be undone.
- **Save** (Ctrl+S) writes the file. The previous version is kept in `data\.history\` (the newest 20).
- **Download PDF** gives the PDF of the *saved* version, named from *PDF file name* in Document settings.
- If the file changes on disk while you edit (for example in VS Code), the editor tells you and offers to reload.
- The first save of a file you wrote by hand rewrites it in a tidy format and drops its comments (you are asked first).

## 4. Variants

Open a variant: you see the **full** document and can change anything. On save, only what differs from its
**parent** is stored. Changed elements show *changed in this variant* with a **revert** button (back to the parent's
version). Things you never touched keep following the parent.

What a variant can do: change texts, add or remove sections, items and bullets, reorder them, rename section
titles, change the job title, switch theme.

**Example.** `cv-en` is your general CV. You apply to a QA role: *+ variant* on `cv-en`, name it `cv-en-qa`, change
the job title and the summary, move *Testing* first in skills. Later you apply to Acme: *+ variant* on `cv-en-qa`,
name it `cv-en-qa-acme`, change one bullet. The Acme CV follows the QA CV, which follows the base.

## 5. Cover letters

A cover letter has a **Letter** card (salutation, closing, optional signature, date and subject), a sender block
(contact lines), recipient lines and the paragraphs.

**Workflow:** keep `[Company Name]`-style placeholders in the base letter (`cover-letter-en`). For each company make a
variant (*+ variant*), then change the recipient lines, the paragraphs that differ, and maybe the subject. The
signature defaults to your name.

**Themes** (Document settings → Theme): *Classic* (Times New Roman, left-aligned) and *Modern* (Arial, centred
header with the name in capitals and a blue rule). The same data fits both, and a variant can switch only the theme.

## 6. Photo and QR code (CVs)

- **Photo:** pick one from `data\assets\`, or **Upload photo…** (JPEG or PNG, up to 10 MB). The file is copied into
  `data\assets\` and its location/camera data (EXIF/GPS) is removed. Files are never overwritten.
- **QR code:** a contact section can show a QR code for a link, scanned from the PDF.

## 7. Deleting

**delete** removes the document and **all variants built on it**: delete `cv-en` and `cv-en-fullstack` and
`cv-en-fullstack-luxoft` go too. A dialog lists everything first, and the button says how many documents will go
("Delete 3 documents"). If a variant was created in the meantime, nothing is deleted and you are asked again.

Deleting is all or nothing, and a copy of the deleted files is kept in `data\.history\delete-<name>-<time>.zip`
(the newest 20). Photos are not deleted.

To get a deleted document back, open that ZIP and copy the files you want into `data\` (restoring it with
*Restore…* would replace everything, see below).

## 8. Backup and restore

- **Backup…** saves all documents and photos into **one ZIP**. Chrome and Edge ask where to save it (any folder, a
  USB stick, a cloud-synced folder); other browsers put it in Downloads.
- **Restore…** picks a backup ZIP and, after you confirm, **replaces all documents and photos** with its content.
  - The file is checked completely first (it must be a PDF Generator backup, every file must match its checksum, file
    names must be safe, every YAML file must be readable). If anything is wrong, nothing changes.
  - Your data from just before is saved in `data\.history\restore-<time>.zip` (the newest 5), so a mistaken restore
    can be undone by restoring that ZIP.
  - Documents whose parent is missing are restored anyway and listed as warnings, so nothing is lost.
- Backups contain your personal data (and the photo): keep them somewhere private.

## 9. Moving to another computer

Install the app there (README), then on the old computer *Backup…* and on the new one *Restore…* with that file.

## 10. Updating and uninstalling

- **Update:** make a *Backup…* first. Download the new ZIP of the project, unzip it (copy your `data\` folder into
  it if it is a new folder), and double-click **Install PDF Generator.bat** again. It closes the running app (after
  asking) and installs the new version.
- **Uninstall:** quit the app, delete the project folder and the *PDF Generator* shortcuts (Desktop, Start Menu).

## 11. Command line

```bat
render.bat list              :: list the documents in data\ with their type
render.bat render cv-en      :: write output\CV_....pdf
render.bat render --all
start.bat                    :: the app with a console window showing the logs (Ctrl+C = Quit)
```

## 12. Where things are

| Path | What |
|------|------|
| `data\<name>.yaml` | your documents (plain text, you can also edit them by hand) |
| `data\assets\` | photos |
| `data\.history\` | previous versions, and the safety ZIPs of deletes and restores |
| `output\` | PDFs written by `render.bat` |
| `logs\pdf-generator.log` | the app's log; `logs\install-….log` is the installer's |

## 13. Troubleshooting

| Problem | What to do |
|---------|-----------|
| The shortcut does nothing visible | Look at `logs\pdf-generator.log`. |
| The installer says Java is missing | Answer `y` to let it install Java 21, or install a JDK 21 yourself and run it again. |
| The installer cannot download | Check the internet connection, proxy and antivirus; the log path is in the message. |
| A document is under *Needs fixing* | The reason is shown. Typical: a typo in a hand-edited file, or a variant whose parent was deleted. |
| *Theme … unknown* on save | The theme folder does not exist for that document type: choose one from the list. |
| *Restore* says "Not a valid backup" | The file is not a backup made by this app, or it was changed or damaged. |
| The PDF text cannot be selected or copied | It should be: report it, this is checked by the tests. |
| Port 8080 is used by another program | Nothing to do: the app picks a free port and opens the browser there. |

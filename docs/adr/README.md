# Architecture decision records

Every non-trivial technical decision is recorded here: the **question**, the **decision**, the **reasons** and the
**alternatives that were rejected**. The decisions were taken by a *lead architect* agent
([.claude/agents/lead-architect.md](../../.claude/agents/lead-architect.md)) instead of being asked of the owner
([ADR-0000](0000-record-decisions.md)). A later ADR can supersede an earlier one; the earlier file then carries a note.

Overview of the code: [../ARCHITECTURE.md](../ARCHITECTURE.md).

| ADR | Decision |
|-----|----------|
| [0000](0000-record-decisions.md) | Record architecture decisions; delegate choices to the lead-architect agent |
| [0001](0001-java-21.md) | Java 21 as the only backend language |
| [0002](0002-pdf-engine-openhtmltopdf.md) | OpenHTMLtoPDF (PDFBox) as PDF engine, behind a port |
| [0003](0003-app-shape-cli-and-local-viewer.md) | One jar, two modes: CLI `render` + local web viewer `serve` |
| [0004](0004-spring-boot.md) | Spring Boot 4.x + picocli |
| [0005](0005-yaml-and-id-based-overlays.md) | YAML data + custom id-based overlay operations for variants |
| [0006](0006-thymeleaf.md) | Thymeleaf templates, normalized through jsoup W3CDom |
| [0007](0007-file-storage.md) | Plain files in a configurable data directory |
| [0008](0008-typed-section-kinds.md) | Typed section kinds (sealed interface) + a `person` block |
| [0009](0009-multi-language.md) | A language is a separate base document, not field translations |
| [0010](0010-personal-data-outside-git.md) | Real personal data is git-ignored; fictional samples for tests |
| [0011](0011-testing-strategy.md) | Test pyramid with PDF text/structure assertions |
| [0012](0012-packaging.md) | Fat jar + .bat launchers |
| [0013](0013-overlay-on-raw-tree.md) | Overlay engine runs on a framework-free raw tree, then maps to typed records |
| [0014](0014-bullets.md) | Bullets are a plain string or `{id, text}` |
| [0015](0015-reserved-roots.md) | `person` and `meta` are reserved overlay targets |
| [0016](0016-snakeyaml.md) | SnakeYAML directly, with strict typing (supersedes the parser choice in ADR-0005) |
| [0017](0017-icon-font.md) | Contact icons from an embedded icon font (Font Awesome Free) |
| [0018](0018-pagination.md) | Repeated section titles and keep-together rules in the MVP |
| [0019](0019-disable-gsub-ligatures.md) | Disable OpenType glyph substitution (ligatures) so PDF text extracts correctly |
| [0020](0020-themes-keep-text-in-flow.md) | Theme rule: content text stays in normal flow (reading order) |
| [0021](0021-desktop-launcher.md) | Desktop launcher: shortcut, automatic port, single instance, clean shutdown |
| [0022](0022-in-app-editor.md) | In-app document editor (supersedes "viewer, not editor" in ADR-0003) |
| [0023](0023-undo-redo.md) | Undo / redo in the editor |
| [0024](0024-editor-hover-new-documents-photo-upload.md) | Editor: theme hover states, new documents, photo upload |
| [0025](0025-variant-chains.md) | Variant chains (base → variant → variant …) |
| [0026](0026-cover-letters.md) | Cover letters |
| [0027](0027-theme-catalog-modern-letter.md) | Theme catalog and the "modern" cover letter theme |
| [0028](0028-backup-restore-folder-shortcut.md) | Backup, restore and a shortcut in the project folder |
| [0029](0029-cascading-delete.md) | Deleting a document together with its variants |
| [0030](0030-setup-on-a-new-computer.md) | Setup on a new computer |

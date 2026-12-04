# LinkedIn texts

Three texts: a post (English and Romanian) and a short description for the *Projects* section of a profile.
Attach one or two images from [images/](images/) to the post (the CV and the modern cover letter work best), and put
the link in the first comment if you want more reach.

## Post (English)

I got tired of maintaining a pile of near-identical CV files, so I built a tool for it.

Every application needs a slightly different CV and cover letter: another job title, another skills order, another
paragraph for each company. Copy-pasting Word files means a typo fixed in one place stays broken in the others.

So I turned my documents into data:

→ one base CV
→ variants that store only what differs (a variant of a variant is fine: CV → full-stack → one company)
→ a clean PDF for each, generated on my own computer

What I enjoyed building:
• a small patch engine where every section has a stable id, so variants survive changes to the base
• PDFs that recruiting software can actually read (no scrambled text), checked by end-to-end tests
• a local React editor with live preview, undo/redo, photo upload and one-file backup/restore
• architecture rules enforced in the build (hexagonal, with ArchUnit), 190+ tests, and every design decision written
  down as an ADR

Java 21, Spring Boot, React, TypeScript. Nothing leaves my machine.

Built with AI assistance (Claude Code), with the decisions documented so they can be reviewed.

Code and docs: https://github.com/bogdan-muntean/pdf_generator

#java #springboot #react #typescript #softwarearchitecture #sideproject

## Post (Romanian)

M-am săturat să țin un morman de CV-uri aproape identice, așa că am construit o unealtă pentru asta.

Fiecare aplicare cere un CV și o scrisoare de intenție puțin diferite: alt titlu, altă ordine a competențelor, alt
paragraf pentru fiecare companie. Dacă copiezi fișiere Word, o greșeală corectată într-un loc rămâne în celelalte.

Așa că am transformat documentele în date:

→ un CV de bază
→ variante care rețin doar ce se schimbă (și o variantă a unei variante: CV → full-stack → o companie)
→ un PDF curat pentru fiecare, generat pe propriul calculator

Ce mi-a plăcut să construiesc:
• un mic motor de „patch-uri”, în care fiecare secțiune are un id stabil, deci variantele rezistă schimbărilor din bază
• PDF-uri pe care programele de recrutare le pot citi corect (fără text amestecat), verificate prin teste end-to-end
• un editor React local, cu previzualizare live, undo/redo, încărcare de poză și backup/restaurare dintr-un singur fișier
• reguli de arhitectură impuse la build (hexagonală, cu ArchUnit), peste 190 de teste și fiecare decizie de design
  scrisă într-un ADR

Java 21, Spring Boot, React, TypeScript. Nimic nu părăsește calculatorul meu.

Construit cu ajutorul AI (Claude Code), cu deciziile documentate ca să poată fi verificate.

Cod și documentație: https://github.com/bogdan-muntean/pdf_generator

#java #springboot #react #typescript #arhitectura #proiectpersonal

## Profile → Projects (short description)

**PDF Generator**: a local tool that keeps CVs and cover letters as data and generates a tailored, ATS-friendly PDF for
each application.

A base document plus variants (a variant of a variant, up to five levels) that store only the differences, so one
fix updates every version. Browser editor with live preview, undo/redo, photo upload, two cover-letter themes,
one-file backup/restore, and a double-click Windows installer. Runs entirely on the user's computer.

Java 21, Spring Boot, React, TypeScript. Hexagonal architecture enforced with ArchUnit, 190+ automated tests,
31 documented architecture decisions.

Link: https://github.com/bogdan-muntean/pdf_generator

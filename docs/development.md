# Development workflow

JUranometria combines two practices already proven in the Nam projects:

- NamDesktop supplies the simple, direct Java/Swing organization.
- NamWeb supplies issue-sized work, sprint milestones, pull requests,
  changelog discipline, and deliberate releases.

The workflow should remain lightweight enough for a personal project. Its
purpose is to preserve intent and make AI-assisted work reviewable, not to
imitate a large organization.

## Unit of work

Every implementation change starts with a GitHub issue. An issue describes:

- the observable result;
- why it belongs in the product;
- what is deliberately outside its scope;
- acceptance criteria;
- relevant design or data-source notes.

Work one issue at a time. Use a short descriptive branch, implement and verify
the issue, open a pull request, and merge it before beginning the next issue.
Follow-up discoveries become separate issues unless they are required for the
current acceptance criteria.

## Sprint milestones

A sprint is a coherent vertical step, represented by a GitHub milestone. It is
not a time box and does not need a deadline. Name milestones after the result,
for example:

```text
Sprint 1 — The first convincing chart
Sprint 2 — Move around the atlas
```

Before implementation, create the sprint milestone and attach its ordered
issues. Keep a sprint small enough that its completed result can be judged as a
whole. Close the milestone only after the integrated application has been run
and reviewed.

Sprint 1 has a Markdown sprint document (`docs/sprint-01.md`); from
Sprint 2 onward the sprint record is the GitHub milestone with its
ordered issues, plus the handover and independent-review pair
committed under `docs/reviews/` before each release. GitHub issues are
the live execution record; decision documents under `docs/decisions/`
hold the measured design gates.

## Branches, commits, and pull requests

1. Start from current `main`.
2. Create a branch such as `feature/gnomonic-projection` or
   `fix/east-left-orientation`.
3. Keep the branch limited to one issue.
4. Add or adjust focused tests alongside the implementation.
5. Run the application for visual changes and run the full test suite.
6. Add an entry under `Unreleased` in `CHANGELOG.md` for user-visible work.
7. Open a pull request that links the issue with `Closes #NN`.
8. Merge only after checks pass and the result has been reviewed. The
   check is the `test` GitHub Actions workflow
   (`.github/workflows/test.yml`): it bootstraps the pinned
   dependencies with `scripts/download-libs.sh` and runs `make test`
   on JDK 21 for every pull request to `main` - the same command a
   contributor runs locally. Branch protection on `main` requires the
   check (administrators included), so a red or absent `test` status
   technically blocks the merge, not just culturally.

   After the merge, run only the checks the merge needs. A pull
   request's CI already qualified GitHub's trial merge of its head into
   `main`. When the landed commit is proved to be that exact tree,
   `main`'s `test` verifies it in its `landing` job instead of rerunning
   the suites, and no `app-image` is dispatched. Main-only deployments
   such as `pages` and the release workflow always run. Anything
   unproved runs the full route. The rule and its proof are in
   `docs/decisions/post-merge-qualification.md` (#494), and
   `scripts/verify-merge-identity.sh <merge>` answers it locally.
9. Know which route the change takes before pushing: `make classify`
   (against `origin/main`, or `BASE=<ref>`) prints, path by path,
   which of three routes it takes and why, and CI's `classify` job
   says the same in its summary:

   | route | when | CI runs |
   |---|---|---|
   | **narrow** | prose, tests, and code nothing ships or generates reaches | `test`, `display` |
   | **interaction** | interface work no chart producer reaches: Swing chrome, menus, dialogs, input handling, interface words and photographs, packaged journeys | `test`, `display`, `interaction-evidence` (the interface and report evidence reproduced, every chart picture held as committed, the tree unchanged), `app-image` with packaged acceptance, `dist` |
   | **wide** | anything that can reach chart ink or its evidence, `JUranometriaMain`, the build and the guard - and every push to `main`, tag and release | everything, `evidence` included |

   A path in both closures, an unknown owner, a key or file nothing
   names, a removed source: all wide. The rules are in
   `docs/decisions/rendering-neutral-gate.md` (issue #398) and
   `docs/decisions/interaction-ci.md` (issues #427, #428).

Prefer a small number of meaningful commits over preserving every experiment.
Commit messages state the result and may include `Closes #NN` when the commit
itself completes the issue.

## Definition of done

An issue is complete when:

- its acceptance criteria are met;
- relevant focused tests pass;
- the complete test suite passes;
- visual behaviour has been exercised by running the application;
- source/data attribution is present where applicable;
- the changelog describes user-visible behaviour;
- no known regression or unexplained warning is being carried forward.

For a renderer issue, also save or inspect a deterministic reference image so
the chart can be judged rather than inferred from tests alone.

## Documentation voice

Reader-facing prose — the gallery, the README, release notes,
captions, and documentation generally — keeps the quiet-chart
principle. The rule, first recorded for the gallery
([docs/decisions/gallery.md](decisions/gallery.md)) and general
from Sprint 27 on:

> **Describe what JUranometria lets the reader see and do. Do not
> imply that other charts, tools, or readers failed to see it.**

In practice:

- Describe what a reader sees and does; let precision and
  restraint carry the confidence.
- Avoid unsupported superlatives, uniqueness claims, marketing
  comparisons, and implied criticism of other tools or of readers.
  JUranometria exists alongside Stellarium, printed atlases,
  planetarium software, and the chart sheet on a desk; it does not
  need to defeat them.
- Acknowledge sources and the wider ecosystem where relevant — the
  project stands on catalogues, geography, algorithms, and a
  cartographic tradition it is grateful for, and its notices and
  provenance lines are part of its voice.
- This is a human editorial judgment applied in review, not a
  banned-word test; a word is not the problem, the posture is.
  Pride belongs in the care of the work, not in comparison.

## Tests and evidence

The evidence taxonomy and the contract each class keeps are decided in
[docs/decisions/test-evidence.md](decisions/test-evidence.md) (Sprint 26) and
are executable, not aspirational:

- **`make test`** runs the whole suite. Every process-wide disturbance — look
  and feel, default font, locale, time zone, repaint manager, preferences —
  rides the shared `SwingSession` guard or its deliberate local fixture shape,
  and the gate (`TestEvidenceGateTest`) pins the corpus: no test reaches the
  reader's real preference store through any derived production door, display
  tests state their premises, and exactly one file (`ReaderInput`) may build
  and dispatch a raw key event.
- **The suite runs in one process under a stated 4 GiB heap** (`-Xmx4g` in
  `make test`, #708), the maximum the CI runners already gave it unstated.
  Planetary services are read once and shared: a computational test takes its
  service from `juranometria.solar.SharedServices` and never keeps a service,
  pack or kernel in a static field of its own, where it would hold 15 to 95 MB
  of kernel bytes until the last test has run. `StaticServiceHolderTest`
  refuses a new static holder outside that fixture and a short reviewed list;
  `SharedServicesTest` holds the shared services to answering by the question
  alone. A test whose subject is the reading itself — a pack's contract, a
  corrupt resource, an excerpt, independence — reads its own into a local.
  Measured without raw sources on 2026-11-15: about 3.6 GB held at the end of
  the run before the fixture, about 0.8 GB with it, and no full collection. A
  suite that outgrows the cap is repaired by finding what it keeps, not by
  raising the cap.
- **Display tests press what a reader presses**, through `ReaderInput`:
  premise-asserted pointer clicks, focus-insisting typing that aborts honestly
  where a desktop refuses, pointer-chosen tabs, and focus-proven shortcuts. A
  menu item's `doClick()` is the one recorded back-door convention.
- **`make evidence-contracts`** regenerates the generated evidence and holds
  every artifact to its class's contract, exiting nonzero on any breach. The
  six classes: deterministic reports (byte-for-byte from their mains),
  byte-exact fixtures (digest-pinned; a change is a provenance event),
  renderer-drawn images (byte-reproducible per machine, compared against
  their generators), widget-rendered inspection artifacts (restored on drift,
  never silently churned), session photographs (display-bound; structure
  asserted in the suite), and captured evidence (operating-system
  screenshots, digest-pinned; re-capture is a reviewed provenance event).
- **Read the contract's own verdict, never a wrapper's exit status.** The
  run takes minutes, so it is usually backgrounded into a log — and a
  compound command ending in anything else (`make evidence-contracts > log
  2>&1; echo done`) reports the *last* command's status, not `make`'s. A
  2.0.0 preparation run breached seven artifacts and was reported as exit 0
  by exactly that shape. Write the real status into the log
  (`…; echo "MAKE_EXIT=$?" >> log`) and confirm `EVIDENCE CONTRACTS OK`
  appears, because a truncated or wrapped run reads exactly like a passing
  one. The same applies to `tail -n`: piping the run through it discards
  the header carrying the generator and invocation counts.
- **`VERSION` is a contract input.** The exported chart sheets embed the
  version string — six vector documents in their provenance line, the
  300 dpi raster in its PNG `iTXt` *Software* chunk — so bumping `VERSION`
  rewrites seven artifacts and their provenance hashes with no pixel and
  no measured geometry changed. That is the contract working. Regenerate
  with `make evidence-provenance`, and check the count of moved hashes
  equals the count of breaches.
- **Studies are reproducibility paths** (`make <name>-study`); their chosen
  pages are production output, and the contracts compare them against their
  generators' build output rather than trusting the commit. **A study's make
  target runs it the way the contract runs it** — headless, so that typing
  the documented command reproduces the committed bytes. Four of them did
  not, and each rewrote its own `platform.md` with `headless | false` for
  anyone who followed their own instructions (issue #323).

## Qualifying a change

A head is qualified once, by name, before its pull request is merged;
the records of every run - passed, stopped or incomplete - are kept
under the run directory outside the repository, each under the head it
ran on, and a stopped run is never rerun into green: a gate that passes
on the second try has not been shown to hold. A fix is a new head,
qualified from the first gate.

### The seven local gates

For any change to the application, its tests, its evidence, its
decision records, its packaging or its build machinery:

1. **The full suite** (`make test`): zero failures, zero skipped, every
   test found started, and no abort outside the desktop-focus family
   (the display journeys abort honestly when the desktop declines
   keyboard focus; CI's display job is the zero-abort proof).
2. **The interface evidence gate** (`InterfaceEvidenceGateTest`): every
   registered photographer reproduces its committed sheets.
3. **The canonical evidence contract** (`make evidence-contracts`).
4. **The portable evidence contract** (`make evidence-contracts-ci`).
5. **Packaged acceptance** (`make app-image`): the packaged
   application's own journeys, every expected acceptance line present,
   the image at `VERSION`.
6. **The portable archive** (`make dist`), built twice and verified.
7. **The tree unchanged**: the gates moved no file and no provenance
   row.

Then CI once on the head, on its pull request, and the merge pinned to
that head under the merge-identity rule (issue #494): the landing's
second parent is the accepted head, its first parent the qualified
base, its tree the qualified trial merge's.

**A capture refusal** - a photographer refusing fail-closed because a
native window answered a resize late, the kind recorded on issue #362 -
may let a run continue past its gate without a new ruling only when
all seven conditions of the owner's precedent hold: the refusal's trace
and output kept; a known kind of transition; no generated artifact
disagreeing with committed bytes; no unrelated failure; a change that
cannot affect capture sizing, window lifecycle, the refused generator
or its surface; a record calling the refused test unexecuted, never
passed, on that head; and CI's display run executing that exact test
with zero failures, aborts and skips. The refused gate is not rerun; the
remaining gates run once. If any condition is unclear, the run stops
for a ruling.

### The JDK a qualification runs on

Local qualification on the Mac runs on **Eclipse Temurin 21.0.12.1+1**,
the build CI pins (`TEMURIN_PIN` in `.github/workflows/app-image.yml`),
unpacked beside the run records - not on whichever JDK the machine has
installed (issue #748, the owner's choice of 2026-12-14). The reason is
issue #745: Homebrew's `openjdk@21` 21.0.13.1 on macOS 27.2.1 dies
intermittently in native Java2D code before the full suite reports a
tally - three of five gate-1 attempts on the day 7.1.0 was qualified -
while both Temurin builds tried ran the suite and the canonical
contract to the end. The root cause of that crash is not known; #745
keeps it.

The choice is made by the run, not by the build:

- **A bare `make` is unchanged.** Its precedence stays an explicit
  `JAVA_HOME`, then a local Homebrew `openjdk@21`, then the `PATH`
  tools, so development on any machine works as before.
- **A qualification names its JDK.** The gate runner refuses to start
  without a JDK home. It gives that home to every `make` as
  `JAVA_HOME`, uses its `java` for gate 2, and puts its `bin` first on
  the `PATH` - which matters, because `scripts/build-app-image.sh`
  calls `jpackage`, `jlink` and `jdeps` bare, and would otherwise
  package the image with another JDK than the one that ran the tests.
  Gate 5 holds the packaged runtime and the packager to that JDK, and
  every gate log is held to launching no other JDK's tools.
- **The run record says which JDK it was**: the resolved `java`, the
  `java -version` text, and the SHA-256 of the archive the JDK was
  unpacked from, verified before anything runs against the sum its
  publisher gives.

**The JDK is an input to committed evidence**, in two ways, both
measured on clean 7.1.0 before the move (recorded on #745):

- *It is named.* Every platform record carries the vendor and version
  of the JVM that wrote it (`Recorded on: ...`, and a `| Java |` row).
  A record names the JDK of the run that produced it and is rewritten
  only when its study is run again: 49 records and
  `interface-language/export-strings.md` were regenerated for the move
  and name Temurin; records held as committed (`all-sky`,
  `figure-anchors`, `wider-field/released-text.txt`) still name the
  Homebrew JDK that drew them, and are right to. `PROVENANCE.md`
  records the Java version without the vendor; that format was left as
  it is.
- *It can move a picture.* macOS draws a window's title bar for the
  SDK its program was linked against. Homebrew's JDK is linked against
  the macOS 27.2 SDK and reports a 32-pixel title bar; Temurin, linked
  against 14.2, reports 28. The companion window caps its height at
  900, so its content - and its sixteen photographs - is 868 rows tall
  under the one and 872 under the other. Nothing else differs: the
  shared rows are pixel-identical, and only the scroll bar's thumb is
  longer. No chart rendering moved at all. A photograph of an
  application-sized window is therefore tied to the JDK build as well
  as to the machine, and a change of JDK is an evidence migration -
  measured first, then regenerated - never a flag.

### The prose route

A later, prose-only correction to an already qualified article cannot
be faulted by gates 2-7, which never read `docs/articles`; what can
fault it is the article's own test and the site builder. So such a
correction takes a narrower route, decided by the diff and never by
judgement. The whole change against the merge base with `main` must
lie within this allowlist:

- `docs/articles/**/*.md` (the index included);
- `CHANGELOG.md`;
- the article's `test/juranometria/tool/*ArticleTest.java`.

Images are not in it; nor is `scripts/build-articles.py`, which is
build-system code. A new article, a changed figure, or any other path
takes the seven gates. On the route:

1. the full suite once, under gate 1's rules - the article test holds
   every figure byte for byte and every cited number to its report,
   and the ledger and evidence-register pins run with it;
2. the article site built as the Pages workflow builds it
   (`make gallery-site`), into a clean directory, with its link and
   image validation;
3. the tree unchanged;
4. CI once on the head, on its pull request.

The tooling inspects the diff and refuses the route when any other
path changed, so a change is never under-tested by a judgement call.
Ruled on 2026-10-22, after the Mercury article's review correction
(PR #597) had taken the seven gates for a change they could not see.

## Worktrees, dependencies and links

Each checkout - the main one and every worktree - bootstraps its own
`lib/` with `scripts/download-libs.sh` (idempotent: a jar whose pinned
SHA-256 verifies is kept, anything else is fetched and verified) and
fills its own `imports/` through the import targets. Neither is ever
tracked, and since #619 neither may be a link either: a worktree once
carried `lib` and `imports` as symbolic links to the main checkout, a
`git add -A` committed both, and a clean clone's `make run` failed on
a link that pointed at one machine's absolute path - and, in that
checkout, at itself. No gate saw it: in the worktree the links
resolved, and on CI the dependency cache restored a real `lib/` over
the dangling link before the bootstrap ran. The ignore rules now
refuse both names whatever their kind, and `TrackedLinksTest` reads
the index: `lib` and `imports` tracked as nothing, and no tracked
symbolic link naming an absolute path or leaving the tree.

## Releases

Merging is not the same as releasing. Changes accumulate under `Unreleased`.
The natural release boundary is a completed sprint whose integrated result is
worth naming.

Use semantic versions:

- `0.MINOR.0` for a completed pre-1.0 sprint or coherent feature milestone;
- `0.MINOR.PATCH` for an off-cycle fix worth releasing independently;
- `1.0.0` only when the atlas is useful and its core behaviour is stable.

### The human part

1. Review the complete change since the previous release.
2. Run all tests and exercise the packaged application.
3. Move the accumulated changelog entries into a dated version section.
4. Update `VERSION` in a release pull request, **and regenerate what
   `VERSION` feeds** — see below — and merge it. Then record the
   post-merge result the rule in
   `docs/decisions/post-merge-qualification.md` gives: a structural
   verification by run ID, or the full runs, plus any main-only
   deployment. It never stands in for the rehearsal or the tag's
   release checks.
5. Create and push an annotated tag on the merged commit:
   `git tag -a v1.2.3 -m "JUranometria 1.2.3" && git push origin v1.2.3`
6. Watch the `release` workflow, then check the published downloads.
7. Close the sprint milestone if it is not already closed.

**`VERSION` is an input to committed artifacts, not only a number.**
The first two were missed at 1.12.0 and had to be corrected afterwards,
once in the release branch and once on the published site. The third
surfaced during 2.1.0 only because the images had been regenerated
while their provenance rows had not, so the contract reported bytes
disagreeing with their record — an accident of ordering, not a check
for staleness. Had both been done, or neither, nothing would have
asked:

- **The chart sheets.** `juranometria.sheet.SheetMetadata` writes
  `AppInfo.version()` into every exported sheet — the SVG `<metadata>`
  element, the PDF `/Producer` entry, the PNG text chunk — so every
  sheet under `docs/studies/chart-sheet/` (ten at 4.0.0, with the
  solar-system sheet's three) carries the version that drew them. `make chart-sheet-study`, then `make evidence-provenance`,
  which re-dates only the rows whose bytes moved. The Jovian study's
  A4 sheet (`docs/studies/jupiter-on-the-chart/sheet-a4-jovian.*`,
  #486) carries it too: `make jupiter-on-the-chart-study`; so do the
  Saturn study's (`saturn-on-the-chart/sheet-a4-saturn.*`, #579:
  `make saturn-on-the-chart-study`), the two closer-field sheets
  (#544: `make closer-fields-study`), the Mercury printable
  (`mercury-cartography/printable-a4-1.png`, #539:
  `make mercury-cartography-study`) and the chart-instant furniture
  sheet (`chart-instant-furniture/sheet-a4.png`, #259:
  `make chart-instant-furniture`) - the last of which reached the
  5.4.0 preparation at 5.3.0 because `GalleryReleaseTest` did not yet
  name its study; it does now, with every study above. At 5.1.0
  every sheet PNG stayed pixel-identical and each PDF differed by one
  byte, the version digit.
- **The gallery.** `docs/gallery/manifest.json` carries `release` and
  `downloads` by hand; `GalleryMain` only reads them. Update both, run
  `make gallery`, and commit the regenerated pages — the `pages`
  workflow is path-filtered, so a release that touches no gallery file
  never rebuilds the site and it goes on advertising the previous
  version.
- **The About sheets.** The dialog draws the running version into
  itself, so the four images under
  `docs/studies/interface-language/about-*-compact-*.png` show the
  digits of whatever release drew them. Run
  `juranometria.tool.AboutSheetMain`, then `make evidence-provenance`.
  At 2.1.0 each changed exactly 127 pixels, all inside the same 10×15
  version-digit box, with no size or other content change — which is
  what a version bump should look like here, and a useful shape to
  compare against: anything outside the changed digits' cells moved
  for some other reason and is not a version bump. The box is one
  digit cell wide per changed digit: at 3.0.0 two digits changed
  (2→3 and 1→0), and each image changed exactly 231 pixels in two
  cells, columns 206–216 and 222–231 of rows 33–47, with the dot
  between them untouched. At 4.0.0 one digit changed (3→4), and each
  image changed exactly 125 pixels in the first cell alone, columns
  206–216 of rows 33–47. At 5.0.0 (4→5) the same cell alone moved,
  123 pixels in each dark image and 124 in each light one — the count
  is the two glyphs' difference, the cell is the invariant. At 5.1.0
  (0→1) the second cell alone moved, 127 pixels in each image,
  columns 222–231 of rows 33–47. At 5.2.0 (1→2) the same second cell
  alone moved again, 108 pixels in each image, columns 222–231 of rows
  33–46; every sheet PNG stayed pixel-identical and each PDF differed
  by one byte. At 5.3.0 (2→3) the second cell moved again, 104 pixels
  in each image, columns 222–232 of rows 33–47 - the wider glyph
  reaching one column further; every sheet PNG stayed pixel-identical
  and each PDF and SVG differed by one byte. At 5.4.0 (3→4) the same
  second cell moved again, 125 pixels in each image, columns 222–232
  of rows 33–47; every sheet PNG stayed pixel-identical, the Saturn
  A4 sheet now among the seven, and each of the ten PDFs and SVGs
  differed by one byte. At 5.5.0 (4→5) the same second cell moved
  again, 124 pixels in each light image and 123 in each dark one,
  columns 222–232 of rows 33–47; all eight sheet PNGs (the chart-instant
  furniture sheet among them) stayed pixel-identical and each of the
  ten PDFs and SVGs differed by one byte. At 6.0.0 (5.5→6.0, two digits
  for the first time) the same cell moved again, wider: 201 pixels in
  each light image and 199 in each dark one, columns 206–232 of rows
  33–47; all eight sheet PNGs stayed pixel-identical and each of the
  ten PDFs and SVGs differed by two bytes. At 6.1.0 (6.0→6.1) only the
  last digit moved again: 127 pixels in each of the four images,
  columns 222–231 of rows 33–47; all eight sheet PNGs stayed
  pixel-identical and each of the ten PDFs and SVGs differed by one
  byte. At 6.2.0 (6.1→6.2) the last digit moved once more: 108 pixels
  in each of the four images, columns 222–231 of rows 33–46; the eight
  sheet PNGs stayed pixel-identical and each of the ten PDFs and SVGs
  differed by one byte. At 6.3.0 (6.2→6.3) the last digit moved once more: 104
  pixels in each of the four images, columns 222–232 of rows 33–47; the
  eight sheet PNGs stayed pixel-identical and each of the ten PDFs and
  SVGs differed by one byte. At 6.4.0 (6.3→6.4) the last digit moved once more: 125
  pixels in each of the four images, columns 222–232 of rows 33–47; the
  ten sheet PNGs, the complete-figures study's A4 sheet now among them,
  stayed pixel-identical and each of the ten PDFs and SVGs differed by
  one byte. At 6.5.0 (6.4→6.5) the last digit moved once more: 124
  pixels in each light image and 123 in each dark one, columns 222–232
  of rows 33–47, the counts 5.5.0's 4→5 gave; the ten sheet PNGs stayed
  pixel-identical and each of the ten PDFs and SVGs differed by one
  byte. At 6.6.0 (6.5→6.6) the last digit moved once more: 99 pixels
  in each light image and 97 in each dark one, columns 222–231 of rows
  33–47; the ten sheet PNGs stayed pixel-identical and each of the ten
  PDFs and SVGs differed by one byte. At 7.0.0 (6.6→7.0, two digits as
  at 6.0.0) both cells moved: 213 pixels in each light image and 212
  in each dark one, columns 206–216 and 222–232 of rows 33–47, the dot
  between them untouched; the ten sheet PNGs stayed pixel-identical
  and each of the ten PDFs and SVGs differed by two bytes. At 7.1.0
  (7.0→7.1) only the last digit moved, as at 6.1.0: 127 pixels in each
  of the four images, columns 222–231 of rows 33–47; the ten sheet PNGs
  stayed pixel-identical and each of the ten PDFs and SVGs differed by
  one byte. At 7.2.0 (7.1→7.2) again one digit: 108 pixels in each of
  the four images, columns 222–231 of rows 33–46; the ten sheet PNGs
  stayed pixel-identical and each of the ten PDFs and SVGs differed by
  one byte. At 7.3.0 (7.2→7.3) again one digit: 104 pixels in each of
  the four images, columns 222–232 of rows 33–47; the ten sheet PNGs
  stayed pixel-identical and each of the ten PDFs and SVGs differed by
  one byte. At 7.4.0 (7.3→7.4) again one digit: 125 pixels in each of
  the four images, columns 222–232 of rows 33–47; the ten sheet PNGs
  stayed pixel-identical and each of the ten PDFs and SVGs differed by
  one byte. At 7.5.0 (7.4→7.5) again one digit: 124 pixels in each of
  the two light images and 123 in each of the two dark ones, columns
  222–232 of rows 33–47; the ten sheet PNGs stayed pixel-identical and
  each of the ten PDFs and SVGs differed by one byte. At 7.6.0 (7.5→7.6)
  again one digit: 99 pixels in each of the two light images and 97 in
  each of the two dark ones, columns 222–231 of rows 33–47; the ten
  sheet PNGs stayed pixel-identical and each of the ten PDFs and SVGs
  differed by one byte.
- **The articles.** Their footer names the release, and
  `scripts/build-articles.py` reads it from `VERSION` when the site is
  built rather than carrying a number - so there is nothing to
  regenerate, and `GalleryReleaseTest` fails if a release number is
  ever written into the script again. Like the gallery, the articles
  are rebuilt by `pages` only when a watched path changes; a release's
  gallery-manifest change is what rebuilds them.
- **The page-language study.** Its companion,
  `docs/studies/interface-language/page-language-strings.md`, quotes
  the producer line every exported file carries, version included.
  Run `juranometria.tool.PageLanguageSheetMain`; its images draw no
  version and do not move.

**`GalleryReleaseTest` holds them all to `VERSION`** — the gallery
manifest and pages, every chart sheet's embedded producer, the About
and page-language companions, and the articles' build — and fails naming the command
that regenerates whichever is stale. It reads committed bytes, so it
says *which release* they are of; the gates below say only that they
reproduce. A new surface that draws `AppInfo.version()` into a
committed artifact belongs in that test.

**None of them is caught by the evidence contract**, and not by
oversight: the portable route holds a rendering to reproducing on the runner that
drew it, so a sheet drawn twice at the new version agrees with itself,
and provenance compares the committed bytes with the record of those
same committed bytes. Both pass while the artifacts are stale. Issue
#324 carries the general problem — that neither same-runner
reproduction nor provenance can say whether committed bytes are current
for today's generator inputs.

### What the tag sets off

Pushing `vX.Y.Z` runs `.github/workflows/release.yml`, which does the rest
(issue #88):

- **Provenance first.** `scripts/release-provenance.sh` requires the tag to be
  annotated, to point at the commit being built, and for that commit to be on
  `origin/main` — a release is published from reviewed, merged work or not at
  all. It runs before anything is built and **again immediately before the
  draft is created**, because a tag can be force-moved while a build runs.
  Runs are serialized per tag, so two runs cannot race to publish one.
- **Agreement next.** `scripts/release-metadata.sh check` requires the tag,
  `VERSION`, and exactly one non-empty dated `## [X.Y.Z] - YYYY-MM-DD`
  changelog section to agree. A malformed tag, a mis-tagged commit, a missing,
  undated, or duplicated section fails in seconds — so a bad release never
  half-exists.
- **One packaging path.** The four application images and the portable archive
  are built by `app-image.yml` and `dist.yml` through `workflow_call` — the
  same jobs that gate every pull request, with their native verification,
  packaged acceptance, licensing inventory, determinism, and cross-architecture
  smoke comparison. Nothing reaches publication that those checks did not pass.
- **The set is verified before it is published.** `scripts/release-artifacts.sh`
  requires exactly the contract's five archives, refuses a stray file, checks
  that each archive carries the version it is named for, that each
  application image records the **source commit** it was packaged from and
  **which runner built it** (see the fallback runner below), and only then
  writes `SHA256SUMS.txt`. The commit argument is required, not
  optional: the duplicate-delivery guard compares published releases by it, and
  a check that can be skipped by omitting an argument will eventually be
  skipped.
- **Notes are assembled, not written.** `scripts/release-metadata.sh notes`
  emits the download table, the unsigned Gatekeeper/SmartScreen reality, the
  offline statement, this version's changelog section, and the licensing map
  including the non-commercial consequence.
- **Publication is never assembled in public.** The release is created as a
  draft, all six files are uploaded, the asset list is read back from GitHub
  and compared with the expected set, and only then is the release made
  public. A failed upload leaves an invisible draft, never a public release
  missing a platform.
- **Only a tag push can publish.** A manual run is always a rehearsal, whatever
  ref it is started from.
- **Least privilege.** Only the publishing job holds `contents: write`, and it
  runs only for a tag push; every other job, including the rehearsal, is
  `contents: read`.

### When a release run fails

The workflow is safe to re-run: everything before publication is a check, and
publication is one call carrying all six files, so there is no half-populated
release to clean up.

- **Failed before publishing** (agreement, a build cell, artifact verification):
  fix the cause on `main`, then move the tag to the corrected commit
  (`git tag -f -a vX.Y.Z`, `git push -f origin vX.Y.Z`) and let it run again.
  Force-moving a tag is acceptable only while no release exists for it. The tag
  must stay annotated, must point at the commit being built, and that commit
  must be on `main`; the workflow checks all three before it builds anything
  and once more before it publishes.
- **Failed during upload**: the release is still a draft and nothing is public.
  Delete the draft and re-run, or upload the missing file to it by hand and
  publish it deliberately.
- **A release already exists for the tag**: the run stops rather than replacing
  it, because a silently rewritten release is worse than a failed one. The
  verified artifacts are attached to the run, so publish them by hand if the
  existing release is merely incomplete, or delete that release deliberately
  and re-run.
- **Never reuse a version to fix a published release.** Release the next patch
  version; the published checksums of a version must keep meaning what they
  said.

### Rehearsing without publishing

Run the `release` workflow manually (optionally naming a tag; it defaults to
`v` + `VERSION`). A manual run **cannot publish** — the publishing job exists
only for a tag push, and the rehearsal job holds no write access — so it simply
builds and verifies everything and writes the artifacts, the checksums, and the
notes it *would* publish into the run summary. The same
scripts are exercised by `ReleaseAutomationTest` over fixtures, including every
way the agreement can fail.

### The macOS arm64 fallback runner

GitHub's hosted runners build every release by default. One cell can be
moved: the macOS Apple silicon image and the macOS verification of the
portable archive may run on a **release-fallback runner** the project
brings itself (issue #774). It exists because of December 2026, when
hosted macOS arm64 jobs waited fifteen minutes for a machine, were
cancelled with no step run, and a 7.4.0 rehearsal staged nothing.

It is an explicit choice of one run, never a default and never a retry:

- **A rehearsal** chooses it with the `macos_arm64_runner` input of the
  `release` workflow: `hosted` (the default) or `fallback`.
- **A publishing run** has no inputs, so it is chosen with the repository
  variable `RELEASE_MACOS_ARM64_FALLBACK`, which must **name the tag
  being released** (`v7.4.0`). Empty, or naming another tag, is hosted:
  a variable left over from one release cannot reach the next. Unset it
  after the release.

`scripts/release-runner-choice.sh` is that rule, and
`ReleaseFallbackRunnerTest` runs it over every case. A run that chose
the fallback queues the two macOS arm64 jobs for a label of its own,
`release-fallback-<run id>`, and they wait there until the owner's Mac
serves them:

```sh
scripts/release-fallback-runner.sh check      # reads; changes nothing
scripts/release-fallback-runner.sh selftest   # one VM, no GitHub
scripts/release-fallback-runner.sh <run id>   # serve that run's jobs
```

For each waiting job the script clones a fresh macOS 15 virtual machine
(Tart, from the image pinned in `scripts/fallback-runner.env`), asks
GitHub for a single-job runner registration carrying the run's label,
starts the pinned and checksum-verified GitHub runner in the guest's
desktop session, and deletes the machine when the job ends. One job, one
machine, one registration.

**What the guest holds.** No host folder is shared with it, nor the
clipboard. Its network is Softnet with every private and link-local
address range blocked, and the script checks from inside each guest,
before giving it anything, that the host's side of the virtual machine
bridge does not answer and that GitHub does. The blocking is there
because it was measured (2026-12-28): under Softnet alone a guest could
not reach the Mac's own address on the local network or the router, but
it did reach services the Mac offers on every interface, through the
bridge's gateway address. Blocking that address takes the guest's name
server with it, so the guest is given public name servers. Softnet runs
as root through a set-user-ID bit the owner sets once by hand; the
script prints the command and refuses to serve a run without it, unless
`FALLBACK_NET=nat` is given, which it records. The only credential that enters it is the single-job
registration, which GitHub spends on that one job. The job itself holds
read access to a public repository and nothing else: the publishing job,
the only one with write access, stays on a GitHub-hosted runner, as do
agreement, staging and the cross-architecture comparison.

**What a fallback job does differently**, and it is one thing: where a
hosted job takes its JDK from `actions/setup-java`, the fallback job runs
`scripts/provision-temurin.sh`, which downloads the Temurin build pinned
in `scripts/jdk-pins.env` and refuses it unless the archive's SHA-256 is
the recorded one. Every check a hosted job runs, it runs: the image is
built twice and compared, the runtime pin, the launches, the archive
seal, `scripts/verify-dist.sh`, and the byte comparison of its smoke
render against the Intel image's.

**What the release records.** Each image's `build-info.txt` carries
`runner:` and `jdk archive sha256:` (the release contract,
`docs/decisions/one-point-zero-contract.md`), the job summary repeats
them with the runner's name, and `scripts/release-artifacts.sh` stages a
fallback-built image only if its digest is the pinned one. The script on
the Mac writes its own record under `build/fallback-runner/<run id>/`:
the run and its commit, the label, the network mode, the Tart, guest
image and runner versions, and which job each machine served.

#### Who can reach it

This is a public repository owned by a personal account, and GitHub
gives such a repository no way to bind a runner to one workflow: a
repository's runner takes any waiting job in the repository whose labels
match, and a pull request's run uses the workflow files of the pull
request, so it can ask for any label. GitHub's own advice is that
self-hosted runners should almost never be used with public
repositories. The fallback is therefore protected by what follows, and
each is a safeguard, not a proof:

1. **No runner exists except while a release is being served.** The
   script registers one for a job that is already waiting and refuses if
   any other is registered. A registration runs one job and is gone.
2. **The label is the run's own.** No workflow on `main` names it.
3. **A fork's pull request runs nothing until the owner approves it.**
   The repository requires approval for *all external contributors*
   (set on 2026-12-28), and the script refuses to register a runner if
   that setting is anything else.
4. **The run must be the release workflow**, started by a dispatch or a
   tag push, by the owner, from this repository. The script reads that
   from GitHub before it registers anything.

What remains open, deliberately recorded:

- **Workflow code the owner approves or pushes.** A fork's run that the
  owner approved, or a branch pushed to this repository, can ask for
  `self-hosted` labels. If such a job were waiting with the release's
  exact label while that release was being served, it could take the
  machine meant for the release job. The label contains a run id that
  does not exist until the release run starts, so this takes somebody
  watching for it with code the owner has already let run.
- **What such a job would find**: a virtual machine with no host
  folder, no host credential, and a registration already spent on it.
  It could use the machine's network and processor until the job
  timeout, and the release job it displaced would stay queued.
- **`pull_request_target` workflows** run without approval. The
  repository has none, and must not gain one that names a self-hosted
  runner; `ReleaseFallbackRunnerTest` requires that only
  `app-image.yml` and `dist.yml` name one, each behind the release's
  input or the owner's selector for one pull request head.
- **The Mac itself.** The virtual machine is the boundary between a job
  and the owner's account. Nothing here defends against a flaw in the
  hypervisor.

**The fork safeguard was demonstrated on 2026-12-29** (#774, pull
request #776 from an outside account, whose added workflow asked for
`[self-hosted, macOS, ARM64]`): GitHub created five runs, held each as
`action_required`, and created no job for any of them; the pull request
was closed unapproved. Two cases were not exercised: an outside author
who already has a merged commit, and an idle runner waiting beside an
unapproved run.

#### A pull request's checks on the fallback

The same shortage stops pull requests: the merge-identity rule needs the
pull request's own `image (...)` and `verify (...)` jobs green, and
those ask for a hosted macOS arm64 runner. The owner can send the two
jobs of **one pull request head** to the fallback instead (issue #778).
Hosted stays the default.

- **Opting in.** Set the repository variable `PR_MACOS_ARM64_FALLBACK`
  to the pull request's full head commit id. A `pull_request` run of
  `app-image.yml` or `dist.yml` for exactly that commit then queues its
  macOS arm64 job for a label of its own, `pr-fallback-<run id>`. Any
  other value is hosted, so a value left from an earlier head does
  nothing. Unset it when the pull request has landed.
- **Before the push** is the ordinary way: the commit has its id once
  it is made, so set the variable and then push, and the first runs
  use the fallback.

  ```sh
  gh variable set PR_MACOS_ARM64_FALLBACK --body "$(git rev-parse HEAD)"
  git push
  scripts/release-fallback-runner.sh pr <number>   # from a checkout of main
  ```

- **After a hosted job was cancelled** is the second way. Set the
  variable to the head and rerun the failed jobs of the two runs
  (`gh run rerun <run id> --failed`). Measured on 2026-12-29, on this
  change's own pull request (#779): the rerun reads the variable as it
  is then, so the jobs that had asked for `macos-15` and `macos-latest`
  asked on their second attempt for `pr-fallback-<run id>`, and the run
  id - so the label - is the same on every attempt. GitHub does not
  document this. Both jobs were then served and passed, and the
  cross-architecture comparison after them. If a rerun ever keeps
  asking for a hosted runner, close and reopen the pull request: by
  GitHub's documentation that starts fresh `pull_request` runs for the
  same head, and the verifier takes the latest run. That route was not
  needed and has not been exercised here.

**Nothing changes for the merge-identity rule.** The jobs are still jobs
of the pull request's own runs, they qualify the same trial merge, and
`scripts/verify-merge-identity.sh` reads them as it reads any other.

**Who is served.** Only a pull request from this repository, opened by
the owner. `scripts/pr-fallback-eligible.sh` is the rule, and
`ReleaseFallbackRunnerTest` runs it over every case. Before registering
each single-job runner, `scripts/release-fallback-runner.sh pr <number>`
establishes from GitHub and from git objects:

1. the pull request: open, its head in this repository, opened by the
   owner, at the head the variable names;
2. the trial merge: the `test`, `app-image` and `dist` runs for that
   head recorded one trial merge, and its parents are the pull
   request's base now and that head;
3. the workflow run: a `pull_request` run of `app-image.yml` or
   `dist.yml` for that head, started by the owner, belonging to that
   pull request, not finished;
4. the queued job: a job of that run waiting for that run's label, with
   no job of any other run waiting for it, and no run from a fork
   queued, running or waiting.

It checks again, before each registration, that the head and the
variable have not moved, and after each runner exits that the runner ran
the very job it was registered for. The script must itself run from a
clean checkout of `main`: the copy that decides who gets a machine is
never the pull request's own.

**Outside approvals wait.** While a runner is registered the owner
approves no outside pull request's workflows. GitHub has no setting that
pauses approvals, so this is the owner's rule; the script's part of it is
to register nothing while a fork's run is doing anything.

**What this adds to "Who can reach it"**, and does not remove:

- **Branch code runs on the owner's Mac.** A release builds `main`. A
  pull request builds a branch, with that branch's own workflow files
  and build scripts, before anybody has merged it. The virtual machine
  is the boundary: one fresh guest per job, no host folder, no reusable
  credential, the host and the local network out of reach.
- **A commit id is not an author.** Anybody can open a pull request
  whose head is a commit that already exists here, so the variable alone
  proves nothing about who asks. The script serves a run only after
  reading who opened the pull request and where its head lives.
- **The variable is repository-wide.** Whoever may set repository
  variables may opt a commit in. That is the owner alone.

## Working with AI coding agents

The issue is the contract. Before editing, the agent reads the issue, relevant
project documents, and current code. During implementation it should prefer the
smallest direct design that meets the acceptance criteria. It reports what
changed, how it was verified, and any decision that should alter the project
documents.

An agent should not silently begin the next sprint issue. Finishing one issue
is a review point for the human owner, especially while the atlas's visual
language is being discovered.

### Automated Claude–Codex review handoff

Issue #177 provides an opt-in review loop for owner-authored pull requests.
GitHub is the handoff boundary: opening a ready pull request or pushing a new
head starts `.github/workflows/codex-review.yml`; the independent reviewer
posts a result tied to that exact commit; the coding agent follows
`CLAUDE.md`, fixes reviewed findings, and pushes the next head.

The loop is deliberately bounded at six Codex reviews per pull request. It
stops earlier on approval or whenever product judgment, disagreement,
credentials, or external state require the owner. It never merges, closes a
milestone, changes a version, creates a tag, publishes a release, or begins the
next issue.

#### One-time repository setup

1. Create an OpenAI API key for this repository's review usage and store it as
   the Actions secret `OPENAI_API_KEY`. This is API usage and is billed
   separately from a ChatGPT/Codex desktop subscription. Give its API project
   a conservative spend limit while the experiment is new.
2. Create repository variable `CODEX_AUTOREVIEW_ENABLED` with value `true`.
   Until this variable is exactly `true`, the workflow's guard job is skipped
   and ordinary pull requests are unaffected.
3. Open a small owner-authored test pull request and inspect the first
   `Automated Codex review` comment before relying on the loop for a sprint.

The workflow accepts only ready, same-repository pull requests authored by the
repository owner. The Codex job checks out the exact PR head without persisted
GitHub credentials. It may write only inside its disposable runner workspace
to run focused checks; a separate job with `pull-requests: write` posts the
final message. Stale runs are cancelled when a newer head arrives.

To pause the experiment without editing code, set
`CODEX_AUTOREVIEW_ENABLED=false` or delete the variable. Removing the
`OPENAI_API_KEY` alone is not a safe pause after enabling: it turns reviews
red rather than skipping them.

The implementation follows OpenAI's documented
[Codex GitHub Action](https://learn.chatgpt.com/docs/github-action). The
workflow's owner-only guard, non-persisted checkout credentials, separate
posting job, and disabled-by-default switch are part of its security boundary
and should not be weakened merely to support untrusted fork pull requests.

## Native access

FlatLaf loads a small native library for platform window integration
(macOS full-window content, window decorations). From JDK 24, JEP 472
("Prepare to Restrict the Use of JNI") makes that a restricted call:
without explicit permission the JVM prints a four-line warning, and
under `--illegal-native-access=deny` FlatLaf logs SEVERE and its
platform integration degrades. The permission is therefore granted
deliberately in two places and must not be removed as noise:

- the `run` target passes `--enable-native-access=ALL-UNNAMED`
  (required for `-cp` launches, where the manifest attribute is
  ignored);
- the packaged jar carries `Enable-Native-Access: ALL-UNNAMED` in its
  manifest, honoured by `java -jar` even under `deny`.

JDK 21, the recorded minimum, accepts the flag and is unaffected.
Measured on JDK 26.0.1 with FlatLaf 3.4.1 (issue #82): the flag
silences the warning, and the manifest attribute keeps a plain
`java -jar` launch silent even under the stricter default.

## Packaging

`make app-image` builds this platform's self-contained native
application image (jpackage over the built JAR with the pinned
six-module runtime; `scripts/build-app-image.sh` asserts the module
inventory, runtime legal notices, the packaged licensing inventory,
and runs the inner smoke and acceptance launchers, and starts the
bookmark adapter's launcher to require its handshake, its six tools
and a status of off). The `app-image`
GitHub workflow builds and verifies all four platform images. The
portable fallback:

Both carry the bookmark adapter (#781,
[bookmark-integration.md](decisions/bookmark-integration.md)): the
launcher `juranometria-mcp` in the image (beside the application's own
launcher; `Contents/MacOS` on macOS, `bin` on Linux, the image's root
on Windows, where it is built with a console and has not been tested)
and a script of the same name in the portable archive. It is the same
JAR started at `juranometria.mcp.McpMain`, without a window, speaking
the Model Context Protocol on standard input and output. An MCP client
starts it; nothing else does.

`make dist` builds the unpack-and-run release archive
(`build/dist/JUranometria-X.Y.Z.zip`) deterministically from checked
source - application JAR (with normalized entry dates), the pinned
`lib/` dependencies, launch helpers, and every licence and notice -
and immediately verifies it with `scripts/verify-dist.sh`: exact
contents against the contract, the non-commercial notice present,
and a packaged headless smoke render from a directory whose path
contains a space. The `dist` GitHub workflow rebuilds the artifact
and verifies that exact zip on macOS, Linux, and Windows runners,
including real GUI launches (xvfb on Linux) in light and `--dark`.

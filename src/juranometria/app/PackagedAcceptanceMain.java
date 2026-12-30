package juranometria.app;

import java.awt.image.BufferedImage;
import java.util.prefs.Preferences;

import juranometria.chart.ChartViewport;
import juranometria.chart.ChartViewState;
import juranometria.chart.ChartScene;
import juranometria.chart.Selection;
import juranometria.chart.SelectionDetails;
import juranometria.chart.SelectionModel;
import juranometria.chart.SkyPosition;
import juranometria.chart.StarSizePolicy;
import juranometria.project.PanSolver;
import juranometria.project.PixelPoint;
import juranometria.render.ChartOptions;
import juranometria.render.ChartHitTest;
import juranometria.render.ChartRenderer;
import juranometria.ui.ChartViewController;

/**
 * The packaged acceptance surface of issue #150, run INSIDE the
 * native application image through its inner launcher (no system
 * Java, no display): exercises the About dialog's real content
 * paths - the packaged licensing summary and the complete
 * concatenated notice texts, which throw on any missing resource -
 * and a genuine preference change-and-reload through the bundled
 * runtime's java.prefs backend (the registry on Windows, plists on
 * macOS, the file store on Linux), against the application's own
 * preference node with the prior value restored afterwards. Prints
 * one line per verified surface and exits nonzero on any failure.
 */
public final class PackagedAcceptanceMain {

    /**
     * The packaged Venus journey's sample (#501), restated once from
     * docs/studies/venus/horizons/named-oslo-299.txt and held equal to
     * that row by {@code PackagedVenusSampleTest}.
     */
    static final java.time.Instant VENUS_SAMPLE_INSTANT =
            java.time.Instant.parse("2026-08-15T06:00:00Z");
    static final double VENUS_SAMPLE_RA = 186.752756659;
    static final double VENUS_SAMPLE_DEC = -4.447125032;

    /**
     * The packaged Mercury journey's sample (#529), restated once from
     * docs/studies/mercury/horizons/elongations-oslo-199.txt - Oslo at
     * the 2026 greatest eastern elongation - and held equal to that row
     * by {@code PackagedMercurySampleTest}.
     */
    static final java.time.Instant MERCURY_SAMPLE_INSTANT =
            java.time.Instant.parse("2026-02-19T18:00:00Z");
    static final double MERCURY_SAMPLE_RA = 349.258401325;
    static final double MERCURY_SAMPLE_DEC = -3.334449558;

    /**
     * The packaged Saturn journey's samples (#575), restated once: Oslo at
     * the named sample row of docs/studies/saturn-system/horizons/named-saturn-oslo.txt
     * (2026-Jun-21 10:00), held equal to that row, and the card's instant -
     * the 2026 daily Oslo row nearest the Earth - held equal to the
     * fixture by {@code PackagedSaturnSampleTest}.
     */
    static final java.time.Instant SATURN_SAMPLE_INSTANT =
            java.time.Instant.parse("2026-06-21T10:00:00Z");
    static final double SATURN_SAMPLE_RA = 13.179527229;
    static final double SATURN_SAMPLE_DEC = 3.104845694;

    /**
     * The packaged Mars journey's samples (#602), restated once from the
     * committed Horizons responses and held equal to them by
     * {@code PackagedMarsSampleTest}: Mars for Oslo at the study's "today"
     * row (docs/studies/mars-system/horizons/named-mars-oslo.txt), and
     * Phobos from the Earth's centre in a row Horizons codes U, behind
     * Mars and totally eclipsed
     * (docs/studies/mars-system/horizons/opposition-2018-phobos-geocentric-10m.txt).
     */
    static final java.time.Instant MARS_SAMPLE_INSTANT =
            java.time.Instant.parse("2026-10-25T12:00:00Z");
    static final double MARS_SAMPLE_RA = 137.820963691;
    static final double MARS_SAMPLE_DEC = 17.762945775;
    /**
     * The moons-on-the-chart sample (#606 part 2): the first ten-minute step
     * after 2018-07-27 06:00 UTC at which the service puts Deimos more than
     * 70″ from Mars's centre and clear of it, for Oslo - the study's
     * "Deimos near its greatest elongation" page
     * (docs/studies/mars-on-the-chart/measurements.md), restated once.
     */
    static final java.time.Instant MARS_MOONS_SAMPLE_INSTANT =
            java.time.Instant.parse("2018-07-27T13:00:00Z");
    /**
     * The packaged Uranus journey's samples (#634), restated once from the
     * committed Horizons responses and held equal to them by
     * {@code PackagedUranusSampleTest}: Uranus for Oslo at the study's
     * "today" row (docs/studies/uranus-system/horizons/named-uranus-oslo.txt),
     * and Miranda from Oslo in a row Horizons codes U, behind Uranus and
     * totally eclipsed (docs/studies/uranus-system/horizons/matrix-7d-miranda-oslo.txt).
     */
    static final java.time.Instant URANUS_SAMPLE_INSTANT =
            java.time.Instant.parse("2026-10-27T12:00:00Z");
    static final double URANUS_SAMPLE_RA = 62.512161152;
    static final double URANUS_SAMPLE_DEC = 20.879366485;
    /**
     * The packaged Uranus moons' sample (#638 part 2): Espenak's 2026
     * opposition hour (docs/studies/uranus-system/uranus-events.txt), where at
     * the minimum field Titania and Oberon stand clear of Uranus's mark.
     */
    static final java.time.Instant URANUS_MOONS_SAMPLE_INSTANT =
            java.time.Instant.parse("2026-11-25T23:00:00Z");
    static final java.time.Instant MIRANDA_ECLIPSE_INSTANT =
            java.time.Instant.parse("2005-03-19T00:00:00Z");
    /**
     * The packaged Neptune journey's samples (#655), restated once from the
     * committed Horizons responses and held equal to them by
     * {@code PackagedNeptuneSampleTest}: Neptune for Oslo at the study's
     * "today" row (docs/studies/neptune-system/horizons/named-neptune-oslo.txt),
     * and Triton from Oslo in the first row of the moons' years Horizons codes
     * U, behind Neptune and totally eclipsed
     * (docs/studies/neptune-system/horizons/matrix-7d-triton-oslo.txt).
     */
    static final java.time.Instant NEPTUNE_SAMPLE_INSTANT =
            java.time.Instant.parse("2026-10-29T12:00:00Z");
    static final double NEPTUNE_SAMPLE_RA = 2.173809494;
    static final double NEPTUNE_SAMPLE_DEC = -0.600840866;
    static final java.time.Instant TRITON_ECLIPSE_INSTANT =
            java.time.Instant.parse("2044-09-26T00:00:00Z");
    /**
     * The packaged Neptune moons' sample (#659 part 2): Espenak's 2026
     * opposition hour (docs/studies/neptune-system/neptune-events.txt), where
     * at the minimum field Nereid stands clear of Neptune's mark and Triton
     * on it.
     */
    static final java.time.Instant NEPTUNE_MOONS_SAMPLE_INSTANT =
            java.time.Instant.parse("2026-09-26T00:00:00Z");
    static final java.time.Instant PHOBOS_ECLIPSE_INSTANT =
            java.time.Instant.parse("2018-07-26T12:30:00Z");
    static final java.time.Instant SATURN_CARD_INSTANT =
            java.time.Instant.parse("2026-10-05T00:00:00Z");

    /** M31's catalogue identity: the opening page's own galaxy. */
    private static final String ANDROMEDA_ID = "NGC 224";

    private PackagedAcceptanceMain() {
    }

    /**
     * Runs something with a temporary chart-options choice in the
     * reader's own store, and puts theirs back whatever happens.
     *
     * <p>An acceptance run that changes a real preference and
     * restores it on the way out restores it only when it passes -
     * so the run that finds a defect is also the run that leaves the
     * reader with galaxies switched off (sprint review). A check
     * that damages what it is checking is worse than no check.
     */
    static void withTemporaryOptions(ChartOptionsStore store,
                                     ChartOptions temporary,
                                     ThrowingRunnable body) throws Exception {
        // Read first, and mutate nothing until the guard is up: the
        // save and the flush that follows can each fail, and the
        // first version left them outside the try, so a flush that
        // threw left the reader wearing this run's choice with
        // nobody to put theirs back (sprint review).
        ChartOptions theirs = store.load();
        Throwable failure = null;
        try {
            store.save(temporary);
            // Asked of this store rather than of a node assumed to
            // be behind it - the helper used to flush the
            // application's own node even when handed another store.
            store.flush();
            body.run();
        } catch (Throwable thrown) {
            failure = thrown;
            throw thrown;
        } finally {
            try {
                store.save(theirs);
                store.flush();
            } catch (RuntimeException | Error restoring) {
                // A restoration that failed must not replace the
                // failure it was cleaning up after: that would hide
                // the very thing the run exists to report.
                if (failure == null) {
                    throw restoring;
                }
                failure.addSuppressed(restoring);
            }
        }
    }

    /** A body that may fail, which is the case that matters here. */
    interface ThrowingRunnable {
        void run() throws Exception;
    }

    /**
     * The language this acceptance run asserts the image renders in.
     *
     * <p>Named, not inherited. Packaged acceptance checks that the
     * ENGLISH page is what ships and what it has always been; a
     * Norwegian assertion joins it when the page vocabulary is
     * translated. Stating it is the claim (#350).
     */
    private static final juranometria.project.PageWords ENGLISH_PAGE =
            juranometria.ui.language.PageText.in(
                    juranometria.ui.language.InterfaceText
                            .forLanguage("en"));

    public static void main(String[] args) throws Exception {
        // About, through its real static content paths: the packaged
        // summary must state every licence family and the
        // non-commercial consequence; the full notice view must load
        // every bundled notice resource (it throws on a missing one).
        String summary = AboutDialog.summaryText();
        require(summary.contains("CC BY-NC 3.0 IGO")
                        && summary.contains("non-commercially")
                        && summary.contains("BSD-3-Clause")
                        && summary.contains("CC BY-SA 4.0"),
                "About summary states the licence families");
        String notices = AboutDialog.noticesText(juranometria.ui.language.InterfaceText.forLanguage("en"));
        require(notices.contains("may not be used commercially")
                        && notices.contains("Redistribution and use in"
                                + " source and binary forms"),
                "About notices load every packaged resource");
        require(!AppInfo.version().isBlank()
                        && !"unknown".equals(AppInfo.version()),
                "the packaged version is a real version, not the"
                        + " 'unknown' fallback: " + AppInfo.version());
        // The 1.0 acceptance binding (issue #146): the application
        // running inside this image must report the version the
        // image was built for and named after. An archive that
        // claims one version while its application reports another
        // is exactly the artifact a release must never publish, and
        // only the packaged runtime can answer this.
        if (args.length > 0 && !args[0].isBlank()) {
            require(args[0].equals(AppInfo.version()),
                    "the packaged application reports the version"
                            + " this image was built for: expected "
                            + args[0] + ", running "
                            + AppInfo.version());
            System.out.println("version binding OK (image and"
                    + " application both " + args[0] + ")");
        }
        System.out.println("about surface OK (summary, "
                + notices.length() + " chars of notices, version "
                + AppInfo.version() + ")");

        // Language availability, inside the image (#348). Both
        // registries are resource discovery over generated indexes,
        // and an index that the packaging step failed to carry is
        // exactly the defect no unit test can see: on a developer's
        // machine the build directory answers, and in the image
        // nothing does. The interface side would then either throw
        // at startup or - if anyone ever adds a fallback - silently
        // offer English from a mechanism that never ran.
        // Sorted for the message: a Set prints in whatever order it
        // hashes, and a failure a reader of the log has to squint at
        // is a failure that wastes their time.
        java.util.List<String> interfaces = new java.util.TreeSet<>(
                Atlas.languages().interfaceLanguages()).stream().toList();
        java.util.List<String> charts = new java.util.TreeSet<>(
                Atlas.languages().chartLanguages()).stream().toList();
        require(interfaces.equals(java.util.List.of("en", "nb-NO")),
                "the packaged image offers the interface languages it"
                        + " ships descriptors for: " + interfaces);
        require(charts.equals(java.util.List.of("nb-NO")),
                "and the chart languages it ships packs for: " + charts);
        require(!charts.contains("en"),
                "with neither list claiming what the other ships. The"
                        + " two share nb-NO legitimately since #350 -"
                        + " a pack AND a descriptor - so the direction"
                        + " worth checking is the one with nothing"
                        + " behind it: no English constellation names"
                        + " exist, and a registry that borrowed from"
                        + " its neighbour would claim a sky it cannot"
                        + " draw");

        // The status the image actually ships (#350). The twelve
        // study companions state the Norwegian translation is
        // reviewed, and they read that from the descriptor rather
        // than asserting it. This is the other end of the same
        // claim: that the descriptor reaching a reader's machine
        // says what the evidence beside the source says. An image
        // built from a tree whose manifest still said draft would
        // ship a reviewed-looking set of reports over a draft
        // language, and nothing outside the image could tell.
        String manifest = packagedManifest("nb-NO");
        require(manifest.contains("\nstatus=reviewed"),
                "the packaged nb-NO descriptor records the reviewed"
                        + " status the committed companions state");
        require(manifest.contains("\ntag=nb-NO")
                        && manifest.contains("\ninterface-schema=1"),
                "and is a real interface descriptor, not a chart pack"
                        + " read by the wrong discovery");
        require(interfaces.contains("nb-NO")
                        && Atlas.languages().interfaceLanguages()
                                .contains("nb-NO"),
                "with availability still discovered from the"
                        + " descriptors present rather than from any"
                        + " list in Java - the reason English was"
                        + " registered before it had strings (#348)");
        System.out.println("interface manifest OK (the packaged nb-NO"
                + " descriptor says status=reviewed, and availability"
                + " is still read from the descriptors themselves)");
        // The words themselves, inside the image (#350). Resource
        // discovery that worked on a developer's classpath and not in
        // the packaged runtime is exactly the defect no unit test can
        // see, and an interface that fell back to English everywhere
        // would look like a translation nobody had written.
        juranometria.ui.language.InterfaceText norsk =
                juranometria.ui.language.InterfaceText.forLanguage("nb-NO");
        require("Innstillinger".equals(norsk.say("settings.title")),
                "the packaged image speaks Norwegian: settings.title"
                        + " is \"" + norsk.say("settings.title") + "\"");
        require("Latin (IAU)".equals(
                        norsk.say("settings.language.chart.latin")),
                "and falls back to English where a translation leaves"
                        + " a key alone, rather than showing the key");
        // Resolved through the real store semantics, against what
        // this image actually installed rather than a fixture.
        juranometria.ui.language.SkyLanguageChoice packaged =
                juranometria.ui.language.SkyLanguageChoice.read(
                        java.util.Map.of(
                                juranometria.ui.language
                                        .SkyLanguageChoice.CHART_KEY,
                                "nb-NO"),
                        Atlas.languages());
        require("nb-NO".equals(packaged.namesOnTheChart())
                        && "en".equals(packaged.interfaceLanguage()),
                "and a stored Norwegian chart choice resolves inside"
                        + " the image to a Norwegian sky under English"
                        + " controls");
        System.out.println("language availability OK (interface "
                + interfaces + ", chart " + charts
                + ", resolved independently)");

        // The licensing summary, from inside the image (#350).
        //
        // A Norwegian summary that existed only in the source tree
        // would be a legal statement the reader never sees, and a
        // classpath check on a developer's machine cannot tell the
        // two apart. So this asks the image: does a Norwegian
        // document ship, is it the one selected for a Norwegian
        // reader, does it still carry the whole licensing map, and
        // does it still state the consequence that the packaged
        // whole is non-commercial?
        juranometria.ui.language.AboutText about =
                juranometria.ui.language.AboutText.in(norsk);
        require(about.hasOwnSummary(),
                "a Norwegian licensing summary ships inside the"
                        + " image, at " + about.summaryPath());
        String norwegianSummary = about.summary();
        require(!norwegianSummary.equals(
                        juranometria.ui.language.AboutText
                                .canonicalSummary()),
                "and is the document a Norwegian reader is shown,"
                        + " rather than the English one falling"
                        + " through");
        for (String identifier : new String[] {"MIT",
                "CC BY-NC 3.0 IGO", "CC BY-SA 4.0", "BSD-3-Clause"}) {
            require(norwegianSummary.contains(identifier),
                    "the packaged Norwegian summary keeps the licence"
                            + " identifier " + identifier
                            + " exactly, untranslated");
        }
        for (String source : new String[] {"Tycho-2", "OpenNGC",
                "d3-celestial", "Tabler"}) {
            require(norwegianSummary.contains(source),
                    "and names the source family " + source);
        }
        require(norwegianSummary.contains("bare brukes og"
                        + " videredistribueres til\nikke-kommersielle"
                        + " formål")
                        || norwegianSummary.replaceAll("\\s+", " ")
                                .contains("bare brukes og"
                                        + " videredistribueres til"
                                        + " ikke-kommersielle formål"),
                "and states the approved Norwegian consequence: the"
                        + " packaged whole may be used and"
                        + " redistributed non-commercially only");

        // And the documents behind the button, from the image, in
        // the Norwegian route: translated headings over untranslated
        // bodies.
        String norwegianNotices = AboutDialog.noticesText(norsk);
        require(norwegianNotices.contains("Stjernedata fra Tycho-2")
                        && norwegianNotices.contains(
                                "Lisens for Tabler-ikonene"),
                "the notices view carries Norwegian headings inside"
                        + " the image");
        for (juranometria.app.AboutDialog.Notice notice
                : AboutDialog.NOTICES) {
            String body = juranometria.ui.language.AboutText
                    .noticesBody(notice);
            require(body.length() > 400
                            && norwegianNotices.contains(body),
                    "and the bundled document " + notice.id()
                            + " is present and unchanged beneath it ("
                            + body.length() + " characters)");
        }
        // The drawn page's own words, from inside the image (#350).
        //
        // Not read from a file: composed through the adapter the
        // renderer and the exporter both use, so what is proved here
        // is what a reader would actually be shown and what an
        // exported file would actually say.
        juranometria.project.PageWords norwegianPage =
                juranometria.ui.language.PageText.in(norsk);
        String facts = norwegianPage.titleFacts("60.0", "6.0",
                norwegianPage.projection("stereographic"));
        require(facts.contains("Stjerner ned til V 6.0"),
                "the packaged image draws its title block in"
                        + " Norwegian: " + facts);
        require(facts.contains("60.0") && !facts.contains("60,0"),
                "and a chart value keeps its decimal point: " + facts);
        require("stereografisk".equals(
                        norwegianPage.projection("stereographic"))
                        && "gnomonisk".equals(
                                norwegianPage.projection("gnomonic"))
                        && "ortografisk".equals(
                                norwegianPage.projection("orthographic")),
                "every projection has its Norwegian name in the image");
        String paper = norwegianPage.paper("A4", "297.0", "210.0",
                "10.0", "277.0", "190.0");
        require(paper.contains("i liggende format")
                        && paper.contains("marger på")
                        && paper.contains("297.0 x 210.0 mm"),
                "the paper sentence is Norwegian and its measurements"
                        + " are untouched: " + paper);
        require("hvitt papir".equals(
                        norwegianPage.ground("white-paper"))
                        && "svart himmel".equals(
                                norwegianPage.ground("black-sky")),
                "and both grounds read as phrases rather than tokens");
        require(norsk.say("inspector.designation.bayer", "α And")
                        .endsWith("(Bayer-betegnelse)")
                        && norsk.say("inspector.designation.flamsteed",
                                "21 And").endsWith("(Flamsteed-nummer)"),
                "the designation qualifiers are the approved forms");
        boolean projectionRefused = false;
        try {
            norwegianPage.projection("spherical-mercator");
        } catch (RuntimeException refused) {
            projectionRefused = true;
        }
        boolean groundRefused = false;
        try {
            norwegianPage.ground("grey-dusk");
        } catch (RuntimeException refused) {
            groundRefused = true;
        }
        require(projectionRefused && groundRefused,
                "and an unknown projection or ground is refused inside"
                        + " the image rather than printed as its id");
        System.out.println("page vocabulary OK (Norwegian title block,"
                + " paper, grounds and designations composed from the"
                + " packaged classpath; unknown identities refused)");

        // The failure reporter, from inside the image (#350).
        //
        // This is the surface that runs when everything else has
        // failed, so "the files are there" is not the claim worth
        // making: the claim is that the ATOMIC ADAPTER composes a
        // whole Norwegian message from this packaged classpath, and
        // that removing one document turns the whole message English
        // rather than mixing the two.
        Throwable[] failures = {
            new juranometria.catalog.PackIntegrityException(
                    "acceptance-probe"),
            new java.util.prefs.BackingStoreException(
                    "acceptance-probe"),
            new IllegalStateException("acceptance-probe"),
        };
        for (Throwable failure : failures) {
            String composed = StartupFailure.message(failure, "nb-NO",
                    juranometria.ui.language.StartupText.PACKAGED);
            require(composed.startsWith("JUranometria kunne ikke"
                            + " starte."),
                    "the packaged image reports a startup failure in"
                            + " Norwegian: " + composed.substring(0,
                                    Math.min(60, composed.length())));
            require(!composed.contains("could not start"),
                    "and does not also say it in English");
            require(composed.split("acceptance-probe", -1).length - 1
                            == 1,
                    "with the technical cause exactly once");
        }
        // Each document, read through the adapter rather than listed.
        for (juranometria.ui.language.StartupText.Remedy remedy
                : juranometria.ui.language.StartupText.Remedy.values()) {
            var said = juranometria.ui.language.StartupText.forFailure(
                    "nb-NO", remedy);
            require(said != null && !said.remedy().isBlank()
                            && said.remedy().length() > 120,
                    "the packaged image carries a readable Norwegian"
                            + " remedy for " + remedy + " ("
                            + remedy.documentFor("nb-NO") + ")");
        }
        require(StartupFailure.message(failures[1], "nb-NO",
                        path -> path.endsWith("startup-settings.txt")
                                ? null
                                : juranometria.ui.language.StartupText
                                        .PACKAGED.open(path))
                        .startsWith("JUranometria could not start."),
                "and a missing document turns the WHOLE message"
                        + " English rather than mixing languages");
        System.out.println("startup failure OK (three Norwegian"
                + " remedies composed from the packaged classpath;"
                + " a missing document falls back whole)");

        System.out.println("about licensing OK (Norwegian summary"
                + " ships and is selected, " + norwegianSummary.length()
                + " characters, every identifier exact; "
                + AboutDialog.NOTICES.size() + " upstream documents"
                + " unchanged under translated headings)");

        // Preferences, changed and reloaded through the bundled
        // runtime against the application's real node - snapshot the
        // reader's actual choice, flip it, prove a FRESH store reads
        // the flip, then restore and prove the restoration.
        ChartOptionsStore store = ChartOptionsStore.user();
        ChartOptions before = store.load();
        ChartOptions flipped = new ChartOptions(before.deepSkyObjects(),
                before.deepSkyLabels(), before.constellationFigures(),
                before.constellationBoundaries(),
                before.constellationNames(), before.starNames(),
                before.bayerLetters(), before.flamsteedNumbers(),
                !before.equatorialGrid());
        withTemporaryOptions(store, flipped, () ->
                require(ChartOptionsStore.user().load().equals(flipped),
                        "a fresh store reloads the changed preference"));
        require(ChartOptionsStore.user().load().equals(before),
                "the original preference is restored");
        System.out.println("preference change-and-reload OK"
                + " (equatorialGrid flipped and restored through the"
                + " bundled runtime's preference backend)");

        toolkitChromeJourney();
        readerJourney();
        onThisPageJourney();
        meridianJourney();
        eclipticLongitudeJourney();
        emphasisJourney();
        emphasisThroughNavigation();
        allStarIdentities();
        combinedEmphasisJourney();
        solarSystemLabelsJourney();
        emphasisControlsJourney();
        horizonPanJourney();
        javax.swing.SwingUtilities.invokeAndWait(() ->
                cardinalLandmarkJourney());
        sunTableJourney();
        moonTableJourney();
        venusTableJourney();
        mercuryTableJourney();
        menuHelpJourney();
        sunOnTheChartJourney();
        venusOnTheChartJourney();
        mercuryOnTheChartJourney();
        marsOnTheChartJourney();
        uranusOnTheChartJourney();
        neptuneOnTheChartJourney();
        marsMoonsOnTheChartJourney();
        uranusMoonsOnTheChartJourney();
        neptuneMoonsOnTheChartJourney();
        closerFieldsJourney();
        moonOnTheChartJourney();
        solarSystemSheetJourney();
        zoomLockJourney();
        pointerNavigationJourney();
        dogfoodingJourney();
        wholeSkyJourney();
        companionJourney();
        controllerTabsJourney();
        occurrenceJourney();
        chartOptionsJourney();
        chartControlsJourney();
        cleanChartJourney();
        solarSystemControlsJourney();
        jupiterTableJourney();
        saturnTableJourney();
        marsTableJourney();
        uranusTableJourney();
        neptuneTableJourney();
        centreOnChartJourney();
        jupiterOnTheChartJourney();
        saturnOnTheChartJourney();
        saturnMoonsOnTheChartJourney();
        jovianMoonsOnTheChartJourney();
        jovianSheetJourney();
        meridianClockJourney();

        System.out.println("PACKAGED ACCEPTANCE OK");
    }

    /**
     * The Sun table inside the packaged image (issue #400): the
     * reader's surface over the bundled pack, headless-constructible,
     * in both languages, answering an instant, a range and a refusal
     * with the words the language files ship.
     */
    private static void sunTableJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer[] observer = {new juranometria.sky.Observer(
                59.91, 10.75, java.time.Instant.parse("2026-06-21T10:00:00Z"))};
        juranometria.ui.solar.SolarTableDialog.Content[] table =
                new juranometria.ui.solar.SolarTableDialog.Content[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> table[0] =
                juranometria.ui.solar.SolarTableDialog.content(() -> observer[0],
                        solar, juranometria.ui.language.InterfaceText
                                .forLanguage("en"),
                        juranometria.ui.solar.SolarTable.sun()));
        require(table[0].model.getRowCount() == 1
                        && "51.01\u00b0".equals(table[0].model.getValueAt(0, 4))
                        && "1.016165 AU (152.016 mill. km)".equals(
                                table[0].model.getValueAt(0, 6)),
                "the packaged Sun table shows Oslo's midsummer row as the"
                        + " contract spells it: " + table[0].model.getValueAt(0, 4)
                        + ", " + table[0].model.getValueAt(0, 6));
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            table[0].rangeView.setSelected(true);
            table[0].update();
        });
        require(table[0].model.getRowCount() == 8
                        && "2026-06-21 10:00".equals(table[0].model.getValueAt(0, 0)),
                "a week of daily rows from the chart time, the first row the chart"
                        + " time: " + table[0].status());
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            table[0].span.setSelectedIndex(4);
            table[0].step.setSelectedIndex(0);
            table[0].update();
        });
        require(table[0].model.getRowCount() == 0
                        && table[0].status().contains("8761"),
                "a year of hourly rows is refused with its reason: "
                        + table[0].status());
        juranometria.ui.solar.SolarTableDialog.Content[] norsk =
                new juranometria.ui.solar.SolarTableDialog.Content[1];
        observer[0] = new juranometria.sky.Observer(-0.18, -78.5,
                java.time.Instant.parse("2026-12-21T20:50:09Z"));
        javax.swing.SwingUtilities.invokeAndWait(() -> norsk[0] =
                juranometria.ui.solar.SolarTableDialog.content(() -> observer[0],
                        solar, juranometria.ui.language.InterfaceText
                                .forLanguage("nb-NO"),
                        juranometria.ui.solar.SolarTable.sun()));
        require("Tidspunkt (UTC)".equals(norsk[0].model.getColumnName(0))
                        && "1 rader.".equals(norsk[0].status())
                        && norsk[0].observerNote.getText().startsWith("Beregnet for karttid")
                        && String.valueOf(norsk[0].model.getValueAt(0, 4))
                                .contains(",")
                        && !String.valueOf(norsk[0].model.getValueAt(0, 4))
                                .contains("."),
                "and speaks Norwegian through the packaged classpath: "
                        + norsk[0].status());
        System.out.println("sun table OK (Oslo's midsummer row, a four-row"
                + " range with its appended end, a stated refusal, and the"
                + " Norwegian surface, all inside the image)");
    }

    /**
     * The Moon table inside the packaged image (issue #408): the same
     * shell over the Moon's columns, in both languages, with the phase
     * and lit-side words the language files ship.
     */
    private static void moonTableJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer[] observer = {new juranometria.sky.Observer(
                59.91, 10.75, java.time.Instant.parse("2026-06-21T10:00:00Z"))};
        juranometria.ui.solar.SolarTableDialog.Content[] table =
                new juranometria.ui.solar.SolarTableDialog.Content[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> table[0] =
                juranometria.ui.solar.SolarTableDialog.content(() -> observer[0],
                        solar, juranometria.ui.language.InterfaceText
                                .forLanguage("en"),
                        juranometria.ui.solar.SolarTable.moon()));
        String litSide = String.valueOf(table[0].model.getValueAt(0, 10));
        require(table[0].model.getRowCount() == 1
                        && table[0].model.getColumnCount() == 11
                        && "waxing crescent".equals(table[0].model.getValueAt(0, 8))
                        && String.valueOf(table[0].model.getValueAt(0, 9)).endsWith("\u00b0 E")
                        && litSide.matches("\\d+\u00b0 \\([a-z-]+\\)")
                        && String.valueOf(table[0].model.getValueAt(0, 5)).endsWith(" km"),
                "the packaged Moon table shows Oslo's midsummer morning as a"
                        + " waxing crescent east of the Sun with a lit side: "
                        + table[0].model.getValueAt(0, 8) + ", "
                        + table[0].model.getValueAt(0, 9) + ", " + litSide);
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            table[0].rangeView.setSelected(true);
            table[0].update();
        });
        require(table[0].model.getRowCount() == 8
                        && "2026-06-21 10:00".equals(table[0].model.getValueAt(0, 0)),
                "the Moon's range behaves as the Sun's: a week of daily rows from"
                        + " the chart time: " + table[0].status());
        juranometria.ui.solar.SolarTableDialog.Content[] norsk =
                new juranometria.ui.solar.SolarTableDialog.Content[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> norsk[0] =
                juranometria.ui.solar.SolarTableDialog.content(() -> observer[0],
                        solar, juranometria.ui.language.InterfaceText
                                .forLanguage("nb-NO"),
                        juranometria.ui.solar.SolarTable.moon()));
        require("Fase".equals(norsk[0].model.getColumnName(8))
                        && "tiltagende m\u00e5nesigd".equals(norsk[0].model.getValueAt(0, 8))
                        && String.valueOf(norsk[0].model.getValueAt(0, 9)).endsWith("\u00b0 \u00d8")
                        && String.valueOf(norsk[0].model.getValueAt(0, 7)).contains(",")
                        && "1 rader.".equals(norsk[0].status()),
                "and speaks Norwegian: " + norsk[0].model.getValueAt(0, 8)
                        + ", " + norsk[0].model.getValueAt(0, 9));
        System.out.println("moon table OK (Oslo's midsummer morning as a waxing"
                + " crescent with its lit side, a four-row range with its"
                + " appended end, and the Norwegian surface, all inside the"
                + " image)");
    }

    /**
     * The Venus table inside the packaged image (issue #502): the Sun's
     * and the Moon's shell over Venus's columns, through the service's
     * Venus and the planets pack, in both languages, at the named cases
     * the contract ruled on #500 - Espenak's 2026 greatest eastern
     * elongation, a daily range through the 2026 inferior conjunction in
     * which the side of the Sun changes, and the 2012 transit - and the
     * Controller's Venus group between the Sun's and the Moon's,
     * computing nothing when built, with no chart switch and no Centre
     * on chart.
     */
    /**
     * Menu help inside the packaged image (issue #508): the bar the
     * application builds, with the items it adds afterwards, in both
     * languages - every menu tooltip is plain text, because the platform
     * draws it, and the five helped items say their language file's
     * words exactly.
     */
    private static void menuHelpJourney() throws Exception {
        int checked = 0;
        for (String language : java.util.List.of("en", "nb-NO")) {
            juranometria.ui.language.InterfaceText said =
                    juranometria.ui.language.InterfaceText.forLanguage(language);
            javax.swing.JMenuBar[] bar = new javax.swing.JMenuBar[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                bar[0] = AppMenuBar.create(new juranometria.ui.ChartViewController(),
                        () -> { }, () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                        () -> { }, () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                        () -> { }, () -> { }, said);
                AppMenuBar.addVenusTable(bar[0], said, () -> { });
                // Mercury... (#530), added the same way, between Sun... and Venus...
                AppMenuBar.addMercuryTable(bar[0], said, () -> { });
                AppMenuBar.addJupiterTable(bar[0], said, () -> { });
                AppMenuBar.addJupiterOnChart(bar[0], said, () -> { });
                AppMenuBar.addVenusOnChart(bar[0], said, () -> { });
                AppMenuBar.addMercuryOnChart(bar[0], said, () -> { });
            });
            java.util.Deque<javax.swing.JMenuItem> walk = new java.util.ArrayDeque<>();
            for (int m = 0; m < bar[0].getMenuCount(); m++) {
                if (bar[0].getMenu(m) != null) {
                    walk.add(bar[0].getMenu(m));
                }
            }
            java.util.Map<String, String> hovers = new java.util.HashMap<>();
            while (!walk.isEmpty()) {
                javax.swing.JMenuItem item = walk.poll();
                String tip = item.getToolTipText();
                if (tip != null) {
                    require(!tip.contains("<") && !tip.contains("&lt;") && !tip.contains("&amp;"),
                            "menu help is plain text in " + language + ": " + item.getText()
                                    + " says " + tip);
                    hovers.put(item.getText(), tip);
                }
                if (item instanceof javax.swing.JMenu menu) {
                    for (int i = 0; i < menu.getItemCount(); i++) {
                        if (menu.getItem(i) != null) {
                            walk.add(menu.getItem(i));
                        }
                    }
                }
            }
            for (String stem : java.util.List.of("menu.sun", "menu.mercury", "menu.venus", "menu.moon",
                    "menu.jupiter", "menu.viewReport")) {
                require(said.say(stem + ".hover").equals(hovers.get(said.say(stem + ".label"))),
                        stem + " in " + language + " says its words exactly: "
                                + hovers.get(said.say(stem + ".label")));
                checked++;
            }
        }
        System.out.println("menu help OK (" + checked + " helped menu items in English and"
                + " Norwegian say their words as plain text, and no menu tooltip carries"
                + " markup, inside the image)");
    }

    private static void venusTableJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer[] observer = {new juranometria.sky.Observer(
                59.91, 10.75, java.time.Instant.parse("2026-08-15T06:00:00Z"))};
        juranometria.ui.solar.SolarTableDialog.Content[] table =
                new juranometria.ui.solar.SolarTableDialog.Content[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> table[0] =
                juranometria.ui.solar.SolarTableDialog.content(() -> observer[0], solar,
                        juranometria.ui.language.InterfaceText.forLanguage("en"),
                        juranometria.ui.solar.SolarTable.venus()));
        String litSide = String.valueOf(table[0].model.getValueAt(0, 10));
        require(table[0].model.getRowCount() == 1
                        && table[0].model.getColumnCount() == 11
                        && "near half lit".equals(table[0].model.getValueAt(0, 8))
                        && String.valueOf(table[0].model.getValueAt(0, 9)).endsWith("\u00b0 E")
                        && litSide.endsWith("(west-northwest)")
                        && String.valueOf(table[0].model.getValueAt(0, 5)).contains(" AU ("),
                "the packaged Venus table shows the 2026 greatest eastern elongation near"
                        + " half lit, east of the Sun, its lit side to the west-northwest: "
                        + table[0].model.getValueAt(0, 8) + ", "
                        + table[0].model.getValueAt(0, 9) + ", " + litSide);
        observer[0] = new juranometria.sky.Observer(59.91, 10.75,
                java.time.Instant.parse("2026-10-20T03:00:00Z"));
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            table[0].rangeView.setSelected(true);
            table[0].update();
        });
        StringBuilder sides = new StringBuilder();
        for (int r = 0; r < table[0].model.getRowCount(); r++) {
            String e = String.valueOf(table[0].model.getValueAt(r, 9));
            sides.append(e.substring(e.length() - 1));
        }
        require(table[0].model.getRowCount() == 8
                        && sides.toString().matches("E+W+")
                        && "near inferior conjunction".equals(table[0].model.getValueAt(4, 8)),
                "the range through the 2026 inferior conjunction: nine rows, the appended end"
                        + " marked, the side changing once from E to W: " + sides + ", "
                        + table[0].status());
        observer[0] = new juranometria.sky.Observer(59.91, 10.75,
                java.time.Instant.parse("2012-06-06T01:00:00Z"));
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            table[0].instantView.setSelected(true);
            table[0].update();
        });
        require("in front of the Sun".equals(table[0].model.getValueAt(0, 8))
                        && "not well-defined (near inferior conjunction)"
                                .equals(table[0].model.getValueAt(0, 10)),
                "the 2012 transit reads in front of the Sun, its lit side not well-defined: "
                        + table[0].model.getValueAt(0, 8) + ", "
                        + table[0].model.getValueAt(0, 10));
        juranometria.ui.solar.SolarTableDialog.Content[] norsk =
                new juranometria.ui.solar.SolarTableDialog.Content[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> norsk[0] =
                juranometria.ui.solar.SolarTableDialog.content(() -> observer[0], solar,
                        juranometria.ui.language.InterfaceText.forLanguage("nb-NO"),
                        juranometria.ui.solar.SolarTable.venus()));
        require("Fase".equals(norsk[0].model.getColumnName(8))
                        && "foran Solen".equals(norsk[0].model.getValueAt(0, 8))
                        && String.valueOf(norsk[0].model.getValueAt(0, 9)).endsWith("\u00b0 V")
                        && "1 rader.".equals(norsk[0].status()),
                "and speaks Norwegian: " + norsk[0].model.getValueAt(0, 8) + ", "
                        + norsk[0].model.getValueAt(0, 9));

        // The Controller's Venus group, between the Sun's and the Moon's.
        java.util.prefs.Preferences scratch = java.util.prefs.Preferences.userRoot()
                .node("juranometria-packaged-venus-" + System.nanoTime());
        try {
            juranometria.ui.language.InterfaceText en =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            juranometria.ui.solar.SolarTableSession sun = new juranometria.ui.solar
                    .SolarTableSession(() -> observer[0], solar,
                    juranometria.ui.solar.SolarTable.sun());
            juranometria.ui.solar.SolarTableSession venus = new juranometria.ui.solar
                    .SolarTableSession(() -> observer[0], solar,
                    juranometria.ui.solar.SolarTable.venus());
            juranometria.ui.solar.SolarTableSession moon = new juranometria.ui.solar
                    .SolarTableSession(() -> observer[0], solar,
                    juranometria.ui.solar.SolarTable.moon());
            juranometria.ui.solar.BodyOnChart still = new juranometria.ui.solar.BodyOnChart() {
                @Override
                public boolean showing() {
                    return false;
                }

                @Override
                public void show(boolean wanted) {
                }

                @Override
                public void onChange(java.util.function.Consumer<Boolean> listener) {
                    listener.accept(false);
                }
            };
            javax.swing.JComponent[] groups = new javax.swing.JComponent[1];
            juranometria.ui.solar.SolarSystemSection[] section =
                    new juranometria.ui.solar.SolarSystemSection[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                section[0] = new juranometria.ui.solar.SolarSystemSection(sun, venus, moon,
                        still, still, null, null, null, en);
                groups[0] = section[0].inController(
                        juranometria.ui.companion.CompanionStore.forNode(scratch), en);
            });
            java.util.List<String> order = new java.util.ArrayList<>();
            java.util.Deque<java.awt.Component> walk = new java.util.ArrayDeque<>();
            walk.add(groups[0]);
            while (!walk.isEmpty()) {
                java.awt.Component c = walk.poll();
                if (c.getName() != null && c.getName().startsWith("heading.solarsystem.")) {
                    order.add(c.getName());
                }
                if (c instanceof java.awt.Container container) {
                    walk.addAll(java.util.List.of(container.getComponents()));
                }
            }
            require(order.equals(java.util.List.of("heading.solarsystem.sun",
                            "heading.solarsystem.venus", "heading.solarsystem.moon")),
                    "the Controller orders the groups outward from the Sun: " + order);
            require(venus.computations() == 0 && section[0].venus().onChart == null
                            && section[0].venus().centreOnChart == null,
                    "Venus's group computes nothing when built and offers no chart switch"
                            + " and no Centre on chart");
            javax.swing.SwingUtilities.invokeAndWait(section[0]::release);
        } finally {
            scratch.removeNode();
        }
        System.out.println("venus table OK (the 2026 greatest eastern elongation near half"
                + " lit in the evening sky, a nine-row range through the 2026 inferior"
                + " conjunction with the side changing from E to W and its appended end, the"
                + " 2012 transit in front of the Sun, the Norwegian surface, and the"
                + " Controller's Venus group between the Sun and the Moon, all inside the"
                + " image)");
    }

    /** The packaged Mercury table (#530): Venus's journey, over Mercury's named instants. */
    private static void mercuryTableJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer[] observer = {new juranometria.sky.Observer(
                59.91, 10.75, java.time.Instant.parse("2026-02-19T18:00:00Z"))};
        juranometria.ui.solar.SolarTableDialog.Content[] table =
                new juranometria.ui.solar.SolarTableDialog.Content[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> table[0] =
                juranometria.ui.solar.SolarTableDialog.content(() -> observer[0], solar,
                        juranometria.ui.language.InterfaceText.forLanguage("en"),
                        juranometria.ui.solar.SolarTable.mercury()));
        String litSide = String.valueOf(table[0].model.getValueAt(0, 10));
        require(table[0].model.getRowCount() == 1
                        && table[0].model.getColumnCount() == 11
                        && "near half lit".equals(table[0].model.getValueAt(0, 8))
                        && String.valueOf(table[0].model.getValueAt(0, 9)).endsWith("\u00b0 E")
                        && litSide.endsWith("(west-southwest)")
                        && String.valueOf(table[0].model.getValueAt(0, 5)).contains(" AU ("),
                "the packaged Mercury table shows the 2026 greatest eastern elongation near"
                        + " half lit, east of the Sun, its lit side to the west-southwest: "
                        + table[0].model.getValueAt(0, 8) + ", "
                        + table[0].model.getValueAt(0, 9) + ", " + litSide);
        observer[0] = new juranometria.sky.Observer(59.91, 10.75,
                java.time.Instant.parse("2026-03-03T11:00:00Z"));
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            table[0].rangeView.setSelected(true);
            table[0].update();
        });
        StringBuilder sides = new StringBuilder();
        for (int r = 0; r < table[0].model.getRowCount(); r++) {
            String e = String.valueOf(table[0].model.getValueAt(r, 9));
            sides.append(e.substring(e.length() - 1));
        }
        require(table[0].model.getRowCount() == 8
                        && sides.toString().matches("E+W+")
                        && "near inferior conjunction".equals(table[0].model.getValueAt(4, 8)),
                "the range through the 2026 inferior conjunction: nine rows, the appended end"
                        + " marked, the side changing once from E to W: " + sides + ", "
                        + table[0].status());
        observer[0] = new juranometria.sky.Observer(59.91, 10.75,
                java.time.Instant.parse("2019-11-11T15:20:00Z"));
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            table[0].instantView.setSelected(true);
            table[0].update();
        });
        require("in front of the Sun".equals(table[0].model.getValueAt(0, 8))
                        && "not well-defined (near inferior conjunction)"
                                .equals(table[0].model.getValueAt(0, 10)),
                "the 2019 transit reads in front of the Sun, its lit side not well-defined: "
                        + table[0].model.getValueAt(0, 8) + ", "
                        + table[0].model.getValueAt(0, 10));
        juranometria.ui.solar.SolarTableDialog.Content[] norsk =
                new juranometria.ui.solar.SolarTableDialog.Content[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> norsk[0] =
                juranometria.ui.solar.SolarTableDialog.content(() -> observer[0], solar,
                        juranometria.ui.language.InterfaceText.forLanguage("nb-NO"),
                        juranometria.ui.solar.SolarTable.mercury()));
        require("Fase".equals(norsk[0].model.getColumnName(8))
                        && "foran Solen".equals(norsk[0].model.getValueAt(0, 8))
                        && String.valueOf(norsk[0].model.getValueAt(0, 9)).endsWith("\u00b0 \u00d8")
                        && "1 rader.".equals(norsk[0].status()),
                "and speaks Norwegian: " + norsk[0].model.getValueAt(0, 8) + ", "
                        + norsk[0].model.getValueAt(0, 9));

        // The Controller's Mercury group, between the Sun's and Venus's.
        java.util.prefs.Preferences scratch = java.util.prefs.Preferences.userRoot()
                .node("juranometria-packaged-mercury-" + System.nanoTime());
        try {
            juranometria.ui.language.InterfaceText en =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            juranometria.ui.solar.SolarTableSession sun = new juranometria.ui.solar
                    .SolarTableSession(() -> observer[0], solar,
                    juranometria.ui.solar.SolarTable.sun());
            juranometria.ui.solar.SolarTableSession mercury = new juranometria.ui.solar
                    .SolarTableSession(() -> observer[0], solar,
                    juranometria.ui.solar.SolarTable.mercury());
            juranometria.ui.solar.SolarTableSession venus = new juranometria.ui.solar
                    .SolarTableSession(() -> observer[0], solar,
                    juranometria.ui.solar.SolarTable.venus());
            juranometria.ui.solar.SolarTableSession moon = new juranometria.ui.solar
                    .SolarTableSession(() -> observer[0], solar,
                    juranometria.ui.solar.SolarTable.moon());
            juranometria.ui.solar.BodyOnChart still = new juranometria.ui.solar.BodyOnChart() {
                @Override
                public boolean showing() {
                    return false;
                }

                @Override
                public void show(boolean wanted) {
                }

                @Override
                public void onChange(java.util.function.Consumer<Boolean> listener) {
                    listener.accept(false);
                }
            };
            javax.swing.JComponent[] groups = new javax.swing.JComponent[1];
            juranometria.ui.solar.SolarSystemSection[] section =
                    new juranometria.ui.solar.SolarSystemSection[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                section[0] = new juranometria.ui.solar.SolarSystemSection(sun, mercury, venus,
                        moon, still, null, still, null, null, null, en);
                groups[0] = section[0].inController(
                        juranometria.ui.companion.CompanionStore.forNode(scratch), en);
            });
            java.util.List<String> order = new java.util.ArrayList<>();
            java.util.Deque<java.awt.Component> walk = new java.util.ArrayDeque<>();
            walk.add(groups[0]);
            while (!walk.isEmpty()) {
                java.awt.Component c = walk.poll();
                if (c.getName() != null && c.getName().startsWith("heading.solarsystem.")) {
                    order.add(c.getName());
                }
                if (c instanceof java.awt.Container container) {
                    walk.addAll(java.util.List.of(container.getComponents()));
                }
            }
            require(order.equals(java.util.List.of("heading.solarsystem.sun",
                            "heading.solarsystem.mercury", "heading.solarsystem.venus",
                            "heading.solarsystem.moon")),
                    "the Controller orders the groups outward from the Sun: " + order);
            require(mercury.computations() == 0 && section[0].mercury().onChart == null
                            && section[0].mercury().centreOnChart == null,
                    "Mercury's group computes nothing when built and offers no chart switch"
                            + " and no Centre on chart");
            javax.swing.SwingUtilities.invokeAndWait(section[0]::release);
        } finally {
            scratch.removeNode();
        }
        System.out.println("mercury table OK (the 2026 greatest eastern elongation near half"
                + " lit in the evening sky, a nine-row range through the 2026 inferior"
                + " conjunction with the side changing from E to W and its appended end, the"
                + " 2019 transit in front of the Sun, the Norwegian surface, and the"
                + " Controller's Mercury group between the Sun and Venus with no chart switch,"
                + " all inside the image)");
    }

    /**
     * Chart Options, shared immediate, inside the packaged image (#443,
     * PR 1; ruled on #442): the dialog's content follows the
     * controller, so a letter on the chart keyboard - driven by its own
     * route - is shown at once; a click writes its own field into the
     * current value and saves it, never the dialog's stale value of
     * every other; Restore Defaults is asked first and, declined,
     * changes nothing, and confirmed is saved; and the content's
     * subscription is released when it is. Headless, on a scratch
     * store in the bundled runtime's preferences.
     */
    /**
     * The Controller's tabs inside the packaged image (#507): Chart and
     * Solar System over one strip, the Solar System's groups standing on
     * their tab with no outer group; building and choosing compute
     * nothing; Venus computed there, Chart chosen and the field changed
     * through the chart's own controls, Solar System chosen again and
     * the Venus result the very card it was; the tab chosen remembered,
     * a strip built again over the same store opening on it, a profile
     * that never chose opening Chart. Headless, as this acceptance runs:
     * the window itself is the display suite's and its photographer's.
     */
    private static void controllerTabsJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-controller-tabs-" + System.nanoTime());
        juranometria.ui.solar.SolarSystemSection[] section =
                new juranometria.ui.solar.SolarSystemSection[1];
        try {
            juranometria.ui.language.InterfaceText en =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            juranometria.ui.companion.CompanionStore store =
                    juranometria.ui.companion.CompanionStore.forNode(scratch);
            juranometria.ui.language.SkyLanguageStore languages =
                    juranometria.ui.language.SkyLanguageStore.forNode(scratch);
            languages.save(languages.choice(Atlas.languages()).withInterface("en"));
            juranometria.solar.SolarSystemService solar =
                    juranometria.solar.SolarSystemService.load();
            juranometria.sky.Observer oslo = new juranometria.sky.Observer(
                    59.91, 10.75, VENUS_SAMPLE_INSTANT);
            juranometria.ui.solar.BodyOnChart still = new juranometria.ui.solar.BodyOnChart() {
                @Override
                public boolean showing() {
                    return false;
                }

                @Override
                public void show(boolean wanted) {
                }

                @Override
                public void onChange(java.util.function.Consumer<Boolean> listener) {
                    listener.accept(false);
                }
            };
            ChartViewController controller = new ChartViewController(
                    Atlas.assembler()::fits);
            juranometria.ui.InspectorToggle inspector =
                    new juranometria.ui.InspectorToggle();
            inspector.bind(() -> { }, () -> true);
            juranometria.ui.companion.CompanionTabs[] tabs =
                    new juranometria.ui.companion.CompanionTabs[1];
            juranometria.ui.ChartControls[] chartControls =
                    new juranometria.ui.ChartControls[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                tabs[0] = new juranometria.ui.companion.CompanionTabs(en, store);
                AtlasChrome chrome = AtlasChrome.of(juranometria.ui.language
                        .SkyLanguageSession.begin(languages, Atlas.languages()),
                        controller, Atlas.search(), Atlas.assembler(), inspector, "0.0.0",
                        () -> { }, new juranometria.chart.SelectionMode(),
                        new juranometria.ui.ZoomLock());
                juranometria.ui.ChartComponent chart = new juranometria.ui.ChartComponent(
                        Atlas.assembler(), ENGLISH_PAGE);
                controller.onChange(chart::setViewState);
                chartControls[0] = chrome.companionControls(chart);
                tabs[0].addSection("chartcontrols", en.say("chartcontrols.title"),
                        chartControls[0].inCompanion(), false);
                section[0] = new juranometria.ui.solar.SolarSystemSection(
                        new juranometria.ui.solar.SolarTableSession(() -> oslo, solar,
                                juranometria.ui.solar.SolarTable.sun()),
                        new juranometria.ui.solar.SolarTableSession(() -> oslo, solar,
                                juranometria.ui.solar.SolarTable.venus()),
                        new juranometria.ui.solar.SolarTableSession(() -> oslo, solar,
                                juranometria.ui.solar.SolarTable.moon()),
                        still, still, null, null, null, en);
                tabs[0].addPage("solarsystem", en.say("companion.tab.solarsystem"),
                        section[0].inController(store, en));
            });
            require(tabs[0].ids().equals(java.util.List.of(
                            juranometria.ui.companion.CompanionTabs.CHART, "solarsystem"))
                            && juranometria.ui.companion.CompanionTabs.CHART.equals(tabs[0].chosen())
                            && "Chart".equals(tabs[0].getTitleAt(0))
                            && "Solar System".equals(tabs[0].getTitleAt(1))
                            && "Controller tabs".equals(tabs[0].getAccessibleContext()
                                    .getAccessibleName()),
                    "two tabs, Chart first and chosen on a profile that never chose");
            javax.swing.JComponent page = tabs[0].content("solarsystem");
            require(namedIn(page, "section.solarsystem") == null
                            && namedIn(page, "heading.solarsystem.sun") != null
                            && namedIn(page, "heading.solarsystem.venus") != null
                            && namedIn(page, "heading.solarsystem.moon") != null,
                    "the bodies' groups stand on the tab with no outer group");
            require(namedIn(page, "sunCard") == null && namedIn(page, "venusCard") == null,
                    "building the tabs computed nothing");
            javax.swing.SwingUtilities.invokeAndWait(() -> tabs[0].choose("solarsystem"));
            require("solarsystem".equals(tabs[0].chosen())
                            && namedIn(page, "venusCard") == null,
                    "choosing the tab computed nothing");
            javax.swing.SwingUtilities.invokeAndWait(() -> section[0].venus().apply());
            java.awt.Component card = namedIn(page, "venusCard");
            require(card != null, "Venus computed on its tab");
            double field = controller.state().fieldWidthDegrees();
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                tabs[0].choose(juranometria.ui.companion.CompanionTabs.CHART);
                chartControls[0].zoomIn().doClick();
            });
            require(juranometria.ui.companion.CompanionTabs.CHART.equals(tabs[0].chosen())
                            && controller.state().fieldWidthDegrees() < field,
                    "the field changed through the Chart tab's controls");
            javax.swing.SwingUtilities.invokeAndWait(() -> tabs[0].choose("solarsystem"));
            require(namedIn(page, "venusCard") == card,
                    "back on Solar System the Venus result is the very card it was");
            require(java.util.Optional.of("solarsystem").equals(
                            juranometria.ui.companion.CompanionStore.forNode(scratch).tab()),
                    "the tab chosen is remembered");
            juranometria.ui.companion.CompanionTabs[] again =
                    new juranometria.ui.companion.CompanionTabs[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                again[0] = new juranometria.ui.companion.CompanionTabs(en, store);
                again[0].addPage("solarsystem", en.say("companion.tab.solarsystem"),
                        new javax.swing.JPanel());
            });
            require("solarsystem".equals(again[0].chosen()),
                    "a strip built again over the same store opens on it");
        } finally {
            if (section[0] != null) {
                section[0].release();
            }
            scratch.removeNode();
        }
        System.out.println("controller tabs OK (Chart and Solar System; the bodies'"
                + " groups with no outer group; building and choosing compute nothing;"
                + " Venus computed, the field changed on Chart, Venus intact on return;"
                + " the tab chosen remembered, a fresh profile opening Chart)");
    }

    /**
     * The shared occurrence context inside the packaged image (#513):
     * a module offering the Moon's disc with its moment and marked
     * selectable, over the production chart; a real click on the disc
     * selects an occurrence - identity, instant, observer, J2000 place
     * - and makes it the working selection's member and lead; the
     * module drawing the same body for another instant re-resolves the
     * selection to that instant; the module withdrawing it leaves the
     * selection with the instant it was selected for; a body offered
     * without the mark still consumes the click as empty sky (C6). The
     * view report's line for an occurrence is held by its own test; the
     * packaged acceptance must not reach the view report, which the
     * rendering closure keeps outside. Headless, as this acceptance
     * runs.
     */
    private static void occurrenceJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer[] observer = {new juranometria.sky.Observer(59.913, 10.752,
                MOON_FIRST_QUARTER)};
        boolean[] selectable = {true};
        boolean[] offering = {true};
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
        juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
        juranometria.chart.WorkingSelection[] working = new juranometria.chart.WorkingSelection[1];
        juranometria.module.ChartModule module = new juranometria.module.ChartModule() {
            private Runnable withdraw;

            @Override
            public String name() {
                return "study occurrence";
            }

            @Override
            public void attach(juranometria.module.ChartServices services) {
                withdraw = services.contribute("study.occurrence", () -> {
                    if (!offering[0]) {
                        return java.util.List.of();
                    }
                    juranometria.solar.SolarSystemService.MoonObservation moon =
                            (juranometria.solar.SolarSystemService.MoonObservation)
                                    solar.observe(juranometria.solar.SolarSystemService.Body.MOON,
                                            observer[0]);
                    return java.util.List.of(new juranometria.module.OverlayContribution.Body(
                            juranometria.solarchart.SolarSystemModule.MOON, "Moon",
                            moon.astrometricJ2000(), moon.angularDiameterArcseconds(),
                            new juranometria.module.OverlayContribution.Lit(
                                    moon.illuminatedFraction(), moon.brightLimbAngleDegrees(),
                                    moon.phaseAngleDegrees()),
                            false, moon.distanceKm(), juranometria.module.InkRole.BODY,
                            juranometria.module.OverlayContribution.Moment.of(observer[0]),
                            selectable[0]));
                });
            }

            @Override
            public void detach() {
                if (withdraw != null) {
                    withdraw.run();
                }
            }
        };
        juranometria.solar.SolarSystemService.MoonObservation first =
                (juranometria.solar.SolarSystemService.MoonObservation)
                        solar.observe(juranometria.solar.SolarSystemService.Body.MOON, observer[0]);
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            chart[0].setSize(900, 700);
            chart[0].setViewState(new juranometria.chart.ChartViewState(
                    first.astrometricJ2000(), 1.0, 8.0, null, null));
            host[0] = new juranometria.ui.ChartModuleHost(chart[0], selection, request -> { });
            working[0] = host[0].workingSelection();
            juranometria.ui.SelectInteraction.install(chart[0], selection, working[0],
                    new juranometria.chart.SelectionMode());
            host[0].attach(module);
        });
        try {
            paintHeadless(chart[0]);
            juranometria.ui.ReferenceInk.BodyPlacement drawn = chart[0].renderedBodies().get(0);
            require(drawn.selectable() && drawn.moment() != null
                            && drawn.moment().instant().equals(MOON_FIRST_QUARTER),
                    "the drawn Moon carries its moment and is selectable: " + drawn);
            require(host[0].inventory().bodies().size() == 1
                            && host[0].inventory().find(
                                    juranometria.solarchart.SolarSystemModule.MOON).isPresent(),
                    "the page's inventory lists the drawn body");
            clickOn(chart[0], drawn.centre());
            require(selection.selection() instanceof juranometria.chart.Selection.Occurrence,
                    "a click on a selectable body selects an occurrence: "
                            + selection.selection());
            juranometria.chart.Selection.Occurrence chosen =
                    (juranometria.chart.Selection.Occurrence) selection.selection();
            require(chosen.identity().equals(juranometria.solarchart.SolarSystemModule.MOON)
                            && chosen.instant().equals(MOON_FIRST_QUARTER)
                            && chosen.latitudeDegrees() == 59.913
                            && chosen.position().separationDegrees(first.astrometricJ2000()) < 0.01
                            && selection.candidates().isEmpty(),
                    "the occurrence names the body, the instant, the observer and the place,"
                            + " with no candidates: " + chosen);
            require(working[0].members().equals(java.util.List.of(
                            juranometria.solarchart.SolarSystemModule.MOON))
                            && juranometria.solarchart.SolarSystemModule.MOON.equals(working[0].lead()),
                    "and the working selection holds and leads with its identity");

            // Another instant, twenty minutes on - the Moon still on the 1°
            // page, drawn elsewhere: the selection follows it to that instant.
            observer[0] = observer[0].at(MOON_FIRST_QUARTER.plus(java.time.Duration.ofMinutes(20)));
            javax.swing.SwingUtilities.invokeAndWait(() -> host[0].redraw());
            paintHeadless(chart[0]);
            juranometria.chart.Selection.Occurrence later =
                    (juranometria.chart.Selection.Occurrence) selection.selection();
            require(later.instant().equals(observer[0].instant())
                            && !later.position().equals(chosen.position()),
                    "drawn for another instant, the selection re-resolves to it: " + later);

            // Withdrawn: the selection keeps the instant it last held.
            offering[0] = false;
            javax.swing.SwingUtilities.invokeAndWait(() -> host[0].redraw());
            paintHeadless(chart[0]);
            require(selection.selection().equals(later)
                            && host[0].inventory().bodies().isEmpty(),
                    "no longer drawn, the selection keeps its instant: " + selection.selection());

            // Not selectable: the disc consumes the click as empty sky (C6).
            offering[0] = true;
            selectable[0] = false;
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                working[0].clear();
                selection.clear();
                host[0].redraw();
            });
            paintHeadless(chart[0]);
            drawn = chart[0].renderedBodies().get(0);
            clickOn(chart[0], drawn.centre());
            require(selection.selection() instanceof juranometria.chart.Selection.EmptySky
                            && working[0].members().isEmpty(),
                    "a body not marked selectable still consumes the click as empty sky: "
                            + selection.selection());
        } finally {
            javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
        }
        System.out.println("occurrence OK (a selectable body's click is an occurrence with"
                + " its instant, observer and place, member and lead; it follows the page to"
                + " another instant and keeps its instant when withdrawn; an unselectable"
                + " body still consumes the click)");
    }

    private static void paintHeadless(juranometria.ui.ChartComponent chart) throws Exception {
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                chart.getWidth(), chart.getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            java.awt.Graphics2D g = image.createGraphics();
            try {
                chart.paint(g);
            } finally {
                g.dispose();
            }
        });
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
    }

    private static void clickOn(juranometria.ui.ChartComponent chart,
                                juranometria.project.PixelPoint centre) throws Exception {
        int cx = (int) Math.round(centre.x()) + chart.pageOffsetX();
        int cy = (int) Math.round(centre.y()) + chart.pageOffsetY();
        for (int id : new int[] {java.awt.event.MouseEvent.MOUSE_PRESSED,
                java.awt.event.MouseEvent.MOUSE_RELEASED,
                java.awt.event.MouseEvent.MOUSE_CLICKED}) {
            javax.swing.SwingUtilities.invokeAndWait(() -> chart.dispatchEvent(
                    new java.awt.event.MouseEvent(chart, id, System.nanoTime() / 1_000_000,
                            0, cx, cy, 1, false, java.awt.event.MouseEvent.BUTTON1)));
        }
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
    }

    private static void chartOptionsJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-chartoptions-" + System.nanoTime());
        try {
            ChartOptionsStore store = ChartOptionsStore.forNode(scratch);
            ChartOptionsController controller = new ChartOptionsController(store);
            ChartSwitches keyboard = ChartSwitches.of(controller,
                    new ChartSwitches.Ecliptic() {
                        public boolean showing() {
                            return false;
                        }

                        public void toggle() {
                        }
                    }, new ChartSwitches.ObserverLines() {
                        public boolean meridianShowing() {
                            return false;
                        }

                        public boolean horizonShowing() {
                            return false;
                        }

                        public void showing(boolean meridian, boolean horizon) {
                        }
                    });
            boolean[] answer = {false};
            javax.swing.JComponent[] content = new javax.swing.JComponent[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> content[0] =
                    ChartOptionsDialog.content(controller, () -> { },
                            () -> answer[0],
                            juranometria.ui.language.InterfaceText.forLanguage("en")));
            require(controller.subscribers() == 1, "the content follows once");
            javax.swing.SwingUtilities.invokeAndWait(
                    () -> keyboard.toggle("chart.equatorialGrid"));
            javax.swing.JCheckBox grid = optionsBox(content[0],
                    "Equatorial coordinate grid");
            require(!grid.isSelected(), "the keyboard's change is shown at once");
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    optionsBox(content[0], "Title block").doClick());
            require(!controller.options().equatorialGrid()
                            && !controller.options().titleBlock()
                            && !store.load().equatorialGrid()
                            && !store.load().titleBlock(),
                    "a click writes its own field and is saved, never the"
                            + " stale value of the others");
            juranometria.render.ChartOptions before = controller.options();
            javax.swing.JButton restore = optionsButton(content[0], "Restore Defaults");
            javax.swing.SwingUtilities.invokeAndWait(restore::doClick);
            require(controller.options().equals(before),
                    "Restore Defaults, declined, changes nothing");
            answer[0] = true;
            javax.swing.SwingUtilities.invokeAndWait(restore::doClick);
            require(controller.options().equals(juranometria.render.ChartOptions.DEFAULTS)
                            && store.load().equals(juranometria.render.ChartOptions.DEFAULTS),
                    "Restore Defaults, confirmed, is saved at once");
            require(optionsButton(content[0], "OK") == null
                            && optionsButton(content[0], "Cancel") == null
                            && optionsButton(content[0], "Close") != null,
                    "no OK and no Cancel: Close only closes");

            // The companion's host of the same controls (#443, PR 2):
            // its groups as first introduced, agreeing with the dialog,
            // and its collapse never the chart's options.
            juranometria.ui.companion.CompanionStore companionStore =
                    juranometria.ui.companion.CompanionStore.forNode(scratch);
            javax.swing.JComponent[] companion = new javax.swing.JComponent[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> companion[0] =
                    new ChartOptionsControls(controller, () -> false,
                            juranometria.ui.language.InterfaceText.forLanguage("en"))
                            .inCompanion(companionStore,
                                    juranometria.ui.language.InterfaceText.forLanguage("en")));
            javax.swing.AbstractButton deepSky = (javax.swing.AbstractButton)
                    namedIn(companion[0], "heading.chartoptions.deepsky");
            require(deepSky != null && !deepSky.isSelected()
                            && ((javax.swing.AbstractButton) namedIn(companion[0],
                                    "heading.chartoptions.chart")).isSelected(),
                    "the companion introduces Deep sky collapsed, Chart open");
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    optionsBox(companion[0], "Equatorial coordinate grid").doClick());
            require(!optionsBox(content[0], "Equatorial coordinate grid").isSelected()
                            && !store.load().equatorialGrid(),
                    "a box in the companion is the dialog's and is saved");
            juranometria.render.ChartOptions held = controller.options();
            javax.swing.SwingUtilities.invokeAndWait(deepSky::doClick);
            require(controller.options().equals(held) && deepSky.isSelected()
                            && companionStore.collapsed("chartoptions.deepsky", true) == false,
                    "a group's collapse is the companion's, never the chart's options");
        } finally {
            scratch.removeNode();
        }
        System.out.println("chart options OK (the dialog follows the keyboard;"
                + " a click writes its own field and is saved; Restore"
                + " Defaults asked first; no OK, no Cancel; the companion holds"
                + " the same controls, Deep sky introduced collapsed, its"
                + " collapse never the chart's)");
    }

    private static javax.swing.JCheckBox optionsBox(java.awt.Component root,
                                                    String accessibleName) {
        if (root instanceof javax.swing.JCheckBox box && accessibleName.equals(
                box.getAccessibleContext().getAccessibleName())) {
            return box;
        }
        if (root instanceof java.awt.Container container) {
            for (java.awt.Component child : container.getComponents()) {
                javax.swing.JCheckBox found = optionsBox(child, accessibleName);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static javax.swing.JButton optionsButton(java.awt.Component root,
                                                     String text) {
        if (root instanceof javax.swing.JButton button && text.equals(button.getText())) {
            return button;
        }
        if (root instanceof java.awt.Container container) {
            for (java.awt.Component child : container.getComponents()) {
                javax.swing.JButton found = optionsButton(child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * The companion's foundation inside the packaged image (#434, PR 2):
     * the dialog's content and the companion's section are one class
     * over one module, so a change made in either - or by the chart
     * keyboard, which writes the module directly - is shown in both;
     * an entry refused in either is refused in the same words and
     * changes nothing; the companion's store round-trips through the
     * bundled runtime's own preferences and holds only its own keys;
     * and a remembered place on a display that has gone is not where
     * it opens. Headless, as this acceptance runs: the window itself
     * is held by the display suite and its photographer.
     */
    private static void companionJourney() throws Exception {
        juranometria.meridian.MeridianModule module =
                new juranometria.meridian.MeridianModule(
                        new juranometria.sky.Observer(59.913, 10.752,
                                java.time.Instant.parse("2026-03-20T21:33:00Z")));
        module.showing(false, false, false);
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-companion-" + System.nanoTime());
        try {
            juranometria.ui.placeandtime.PlaceStore place =
                    juranometria.ui.placeandtime.PlaceStore.forNode(scratch);
            juranometria.ui.language.InterfaceText said =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            javax.swing.JComponent[] hosts = new javax.swing.JComponent[2];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                hosts[0] = juranometria.ui.placeandtime.PlaceAndTimeDialog
                        .contentForStudy(module, place, said);
                hosts[1] = new juranometria.ui.placeandtime.PlaceAndTimePanel(
                        module, place, module.observer()::instant, said);
            });
            require(hosts[0].getClass() == hosts[1].getClass(),
                    "the dialog and the companion hold one panel class");
            require(module.subscribers() == 2, "each host follows once");
            juranometria.ui.placeandtime.PlaceAndTimePanel dialog =
                    (juranometria.ui.placeandtime.PlaceAndTimePanel) hosts[0];
            juranometria.ui.placeandtime.PlaceAndTimePanel companion =
                    (juranometria.ui.placeandtime.PlaceAndTimePanel) hosts[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                javax.swing.JTextField latitude = (javax.swing.JTextField)
                        namedIn(companion, "latitudeField");
                latitude.setText("-33.87");
                latitude.postActionEvent();
                ((javax.swing.AbstractButton) namedIn(dialog, "showZenith"))
                        .doClick();
                module.showing(true, module.horizonShowing(),
                        module.zenithShowing());
            });
            require("-33.87".equals(((javax.swing.JTextField) namedIn(dialog,
                            "latitudeField")).getText()),
                    "a place typed in the companion is shown in the dialog");
            require(((javax.swing.AbstractButton) namedIn(companion,
                            "showZenith")).isSelected(),
                    "a line ticked in the dialog is ticked in the companion");
            require(((javax.swing.AbstractButton) namedIn(dialog,
                            "showMeridian")).isSelected()
                            && ((javax.swing.AbstractButton) namedIn(companion,
                                    "showMeridian")).isSelected()
                            && module.zenithShowing(),
                    "the chart keyboard's line is shown in both, and kept");
            juranometria.sky.Observer before = module.observer();
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                for (juranometria.ui.placeandtime.PlaceAndTimePanel host
                        : new juranometria.ui.placeandtime.PlaceAndTimePanel[] {
                                dialog, companion}) {
                    javax.swing.JTextField latitude = (javax.swing.JTextField)
                            namedIn(host, "latitudeField");
                    latitude.setText("91");
                    latitude.postActionEvent();
                }
            });
            require(!dialog.refusalText().isEmpty()
                            && dialog.refusalText().equals(companion.refusalText()),
                    "a refused entry is refused in the same words in both: "
                            + dialog.refusalText());
            require(module.observer().equals(before),
                    "and reached nothing");

            juranometria.ui.companion.CompanionStore store =
                    juranometria.ui.companion.CompanionStore.forNode(scratch);
            store.saveBounds(new java.awt.Rectangle(-40000, 40, 360, 330));
            store.saveCollapsed("placeandtime", true);
            scratch.flush();
            juranometria.ui.companion.CompanionStore again =
                    juranometria.ui.companion.CompanionStore.forNode(scratch);
            require(again.collapsed("placeandtime") && again.bounds().isPresent(),
                    "the companion's own state round-trips");
            for (String key : scratch.keys()) {
                require(!key.equals("companion.visible"),
                        "whether it was open is not remembered (ruled on #455)");
            }
            java.awt.Rectangle placed = juranometria.ui.companion
                    .CompanionPlacement.place(again.bounds(),
                            java.util.List.of(new java.awt.Rectangle(0, 25, 1440, 875)),
                            new java.awt.Rectangle(100, 60, 900, 760),
                            new java.awt.Dimension(360, 330),
                            new java.awt.Dimension(342, 120));
            require(new java.awt.Rectangle(0, 25, 1440, 875).contains(placed),
                    "a remembered place on a display that has gone is not"
                            + " where it opens: " + placed);
            for (String key : scratch.keys()) {
                require(key.startsWith("companion.") || key.startsWith("place."),
                        "only the companion's and the place's keys: " + key);
            }
        } finally {
            scratch.removeNode();
        }
        System.out.println("companion OK (one panel in both hosts; a change in"
                + " either, or by the keyboard, shown in both; a refusal in the"
                + " same words, reaching nothing; its own state round-trips;"
                + " a lost display recovered)");
    }

    /**
     * The chart's controls in both hosts inside the packaged image
     * (Sprint 41, issue #450, ruled on #449): the bar the application
     * composes and the companion's section, over the same authorities
     * and the same actions, with the packaged catalogue and index. A
     * change through either is shown by both in the same words; search
     * text stays local while its effect is shared; Home clears the
     * target and every field; Emphasis is one menu reading one chart;
     * and every control, Emphasis included, is reachable by keyboard
     * in both.
     */
    private static void chartControlsJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-chart-controls-" + System.nanoTime());
        try {
            juranometria.ui.language.SkyLanguageStore languages =
                    juranometria.ui.language.SkyLanguageStore.forNode(scratch);
            languages.save(languages.choice(Atlas.languages()).withInterface("en"));
            ChartViewController controller = new ChartViewController(
                    Atlas.assembler()::fits);
            juranometria.ui.InspectorToggle inspector =
                    new juranometria.ui.InspectorToggle();
            boolean[] showing = new boolean[1];
            inspector.bind(() -> inspector.report(showing[0] = !showing[0]),
                    () -> true);
            juranometria.chart.SelectionMode mode = new juranometria.chart.SelectionMode();
            juranometria.ui.ZoomLock lock = new juranometria.ui.ZoomLock();
            AtlasChrome[] chrome = new AtlasChrome[1];
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.ui.ChartControls[] section = new juranometria.ui.ChartControls[1];
            javax.swing.JComponent[] rows = new javax.swing.JComponent[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chrome[0] = AtlasChrome.of(juranometria.ui.language.SkyLanguageSession
                        .begin(languages, Atlas.languages()), controller,
                        Atlas.search(), Atlas.assembler(), inspector, "0.0.0",
                        () -> { }, mode, lock);
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(),
                        ENGLISH_PAGE);
                controller.onChange(chart[0]::setViewState);
                chrome[0].toolbar().attachEmphasis(chart[0]);
                section[0] = chrome[0].companionControls(chart[0]);
                rows[0] = section[0].inCompanion();
            });
            juranometria.ui.AtlasToolbar bar = chrome[0].toolbar();
            require(bar.controls().getClass() == section[0].getClass()
                            && bar.controls().actions() == section[0].actions(),
                    "one controls class in both hosts, over one set of actions");
            require(section[0].actions().fields().size() == 2,
                    "Home knows one field per host");

            // Navigation through the companion, shown by the bar.
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    section[0].zoomIn().doClick());
            require(controller.state().fieldWidthDegrees() < 8.0
                            && bar.controls().readout().getText().equals(
                                    section[0].readout().getText()),
                    "a step taken in the companion is the bar's readout too: "
                            + bar.controls().readout().getText());
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                while (controller.canZoomIn()) {
                    bar.controls().zoomIn().doClick();
                }
            });
            require(!section[0].zoomIn().isEnabled()
                            && bar.controls().zoomIn().getToolTipText().equals(
                                    section[0].zoomIn().getToolTipText())
                            && bar.controls().zoomIn().getAccessibleContext()
                                    .getAccessibleDescription().equals(
                                            section[0].zoomIn().getAccessibleContext()
                                                    .getAccessibleDescription()),
                    "the end of the ladder disables both steps and says so in"
                            + " the same words");

            // Every switch, from each host, shown by the other.
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                section[0].zoomLock().doClick();
                bar.accumulateButton().doClick();
                section[0].inspector().doClick();
            });
            require(lock.locked() && bar.zoomLockButton().isSelected(),
                    "the lock set in the companion is shown on the bar");
            require(mode.accumulate() && section[0].accumulate().isSelected(),
                    "Accumulate set on the bar is shown in the companion");
            require(inspector.isShowing() && bar.controls().inspector().isSelected()
                            && bar.controls().inspector().getToolTipText().equals(
                                    section[0].inspector().getToolTipText()),
                    "the Inspector asked for in the companion is shown on the bar,"
                            + " in the same words");

            // Emphasis: one menu, reading one chart, from either host.
            javax.swing.JPopupMenu[] menus = new javax.swing.JPopupMenu[2];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                menus[0] = section[0].actions().emphasisMenu(
                        juranometria.ui.language.InterfaceText.forLanguage("en"));
                menuItem(menus[0], "Equatorial grid").doClick();
                menus[1] = bar.controls().actions().emphasisMenu(
                        juranometria.ui.language.InterfaceText.forLanguage("en"));
            });
            require(chart[0].emphasizedSet().contains(
                            juranometria.render.ChartStructure.EQUATORIAL_GRID)
                            && menuItem(menus[1], "Equatorial grid").isSelected(),
                    "an emphasis raised from one host is read by the other's menu");
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    menuItem(menus[1], "Normal").doClick());
            require(chart[0].emphasizedSet().isEmpty(), "and Normal settles it");

            // Search: text local, effect shared; Home clears everything.
            juranometria.ui.SearchField barField = chrome[0].searchField();
            juranometria.ui.SearchField companionField = section[0].search();
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                barField.setText("M 3");
                companionField.setText("NGC 221");
                companionField.postActionEvent();
            });
            require("M 3".equals(barField.getText())
                            && "NGC 221".equals(companionField.getText()),
                    "a search in the companion leaves the bar's unfinished text");
            require(controller.state().targetLabel() != null,
                    "while the chart it moved is shared: "
                            + controller.state().targetLabel());
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    bar.controls().home().doClick());
            require(controller.state().targetLabel() == null
                            || !controller.state().targetLabel().contains("NGC 221"),
                    "Home from the bar clears the shared target");
            require(barField.getText().isEmpty() && companionField.getText().isEmpty(),
                    "and every field");

            // Keyboard: every control in both hosts, Emphasis included.
            int unreachable = 0;
            for (java.awt.Component host : new java.awt.Component[] {bar, rows[0]}) {
                for (java.awt.Component control : allOf(host)) {
                    if (control instanceof javax.swing.AbstractButton
                            && !control.isFocusable()) {
                        unreachable++;
                    }
                }
            }
            require(unreachable == 0 && bar.controls().emphasis().isFocusable()
                            && section[0].emphasis().isFocusable(),
                    "every button in both hosts is reachable by keyboard, Emphasis"
                            + " included (ruled on #449)");
        } finally {
            scratch.removeNode();
        }
        System.out.println("chart controls OK (one controls class in both hosts;"
                + " a step, a switch or an emphasis through either shown by the"
                + " other in the same words; search text local, its effect"
                + " shared; Home clears the target and every field; every"
                + " control keyboard-reachable, Emphasis included)");
    }

    /**
     * The clean chart inside the packaged image (Sprint 41, issue
     * #450, ruled on #449): the chart window without its toolbar.
     * View carries a checked Chart Toolbar item with the keystroke the
     * registry names and an explanation that says where the controls
     * remain; hiding the bar in the window's own layout gives the
     * chart the bar's height and nothing else; the companion's
     * controls still reach the chart while it is hidden; the choice
     * round-trips the bundled runtime's preference backend; and the
     * window's placement arithmetic opens a window remembered on a
     * display that has gone as it always has, keeps nothing from
     * native full screen, and keeps the ordinary bounds apart from
     * the maximised flag.
     */
    private static void cleanChartJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-clean-chart-" + System.nanoTime());
        try {
            juranometria.ui.language.SkyLanguageStore languages =
                    juranometria.ui.language.SkyLanguageStore.forNode(scratch);
            languages.save(languages.choice(Atlas.languages()).withInterface("en"));
            java.util.Set<String> languageKeys = java.util.Set.of(scratch.keys());
            juranometria.ui.language.InterfaceText said =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            ChartViewController controller = new ChartViewController(
                    Atlas.assembler()::fits);
            juranometria.ui.InspectorToggle inspector =
                    new juranometria.ui.InspectorToggle();
            inspector.bind(() -> { }, () -> true);
            juranometria.ui.ZoomLock lock = new juranometria.ui.ZoomLock();
            AtlasChrome[] chrome = new AtlasChrome[1];
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.ui.ChartControls[] section = new juranometria.ui.ChartControls[1];
            javax.swing.JPanel[] window = new javax.swing.JPanel[1];
            javax.swing.JMenuBar[] menu = new javax.swing.JMenuBar[1];
            boolean[] toggled = new boolean[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chrome[0] = AtlasChrome.of(juranometria.ui.language.SkyLanguageSession
                        .begin(languages, Atlas.languages()), controller,
                        Atlas.search(), Atlas.assembler(), inspector, "0.0.0",
                        () -> { }, new juranometria.chart.SelectionMode(), lock);
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(),
                        ENGLISH_PAGE);
                controller.onChange(chart[0]::setViewState);
                chrome[0].toolbar().attachEmphasis(chart[0]);
                section[0] = chrome[0].companionControls(chart[0]);
                section[0].inCompanion();
                // The window's own layout: the bar north, the chart centre.
                window[0] = new javax.swing.JPanel(new java.awt.BorderLayout());
                window[0].add(chrome[0].toolbar(), java.awt.BorderLayout.NORTH);
                window[0].add(chart[0], java.awt.BorderLayout.CENTER);
                window[0].setSize(900, 700 + chrome[0].toolbar().getPreferredSize().height);
                window[0].doLayout();
                menu[0] = chrome[0].menuBar(controller, () -> { }, () -> { },
                        () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                        () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                        () -> { }, () -> toggled[0] = true);
            });

            // View carries the item, with the registry's keystroke.
            javax.swing.JCheckBoxMenuItem item = AppMenuBar.toolbarItem(menu[0]);
            require(item != null && item.getAccelerator().equals(
                            juranometria.ui.Shortcuts.of(
                                    juranometria.ui.Shortcuts.TOOLBAR).stroke()),
                    "View's Chart Toolbar item answers the keystroke the registry names: "
                            + juranometria.ui.Shortcuts.text(juranometria.ui.Shortcuts.TOOLBAR));
            require(item.getAccessibleContext().getAccessibleDescription()
                            .contains(said.say("companion.title")),
                    "and its explanation says where the controls remain");
            javax.swing.SwingUtilities.invokeAndWait(item::doClick);
            require(toggled[0], "the item asks the window to toggle the bar");

            // Hidden in the window's own layout: the bar's height, nothing else.
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                lock.lock(true);
                chart[0].toggleEmphasis(juranometria.render.ChartStructure.EQUATORIAL_GRID);
                chrome[0].searchField().setText("M 31");
            });
            juranometria.chart.ChartViewState before = controller.state();
            java.awt.Rectangle shown = chart[0].getBounds();
            int barHeight = chrome[0].toolbar().getHeight();
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chrome[0].toolbar().setVisible(false);
                window[0].doLayout();
            });
            java.awt.Rectangle hidden = chart[0].getBounds();
            require(hidden.y == 0 && hidden.height == shown.height + barHeight
                            && hidden.width == shown.width,
                    "hidden, the chart gains the bar's " + barHeight + " px and nothing"
                            + " else: " + shown + " -> " + hidden);
            require(controller.state().equals(before) && lock.locked()
                            && chart[0].emphasizedSet().contains(
                                    juranometria.render.ChartStructure.EQUATORIAL_GRID)
                            && "M 31".equals(chrome[0].searchField().getText()),
                    "and the centre, field, magnitude, target, lock, emphasis and"
                            + " search text are untouched");

            // The companion's controls reach the chart while the bar is hidden.
            javax.swing.SwingUtilities.invokeAndWait(() -> section[0].zoomIn().doClick());
            require(controller.state().fieldWidthDegrees() < before.fieldWidthDegrees()
                            && chrome[0].toolbar().controls().readout().getText().equals(
                                    section[0].readout().getText()),
                    "a step in the companion reaches the chart with the bar hidden, and"
                            + " the hidden bar follows: "
                            + section[0].readout().getText());
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chrome[0].toolbar().setVisible(true);
                window[0].doLayout();
            });
            require(chart[0].getBounds().equals(shown), "shown again, the chart as before");

            // The choice, and the window, round-trip the bundled runtime's backend.
            juranometria.ui.ChartChromeStore chrome_ =
                    juranometria.ui.ChartChromeStore.forNode(scratch);
            require(chrome_.toolbarShownOrDefault(), "a fresh profile shows the bar");
            chrome_.saveToolbarShown(false);
            juranometria.ui.ChartWindowStore windows =
                    juranometria.ui.ChartWindowStore.forNode(scratch);
            windows.saveBounds(new java.awt.Rectangle(306, 75, 900, 785));
            windows.saveMaximized(true);
            scratch.flush();
            require(!juranometria.ui.ChartChromeStore.forNode(scratch).toolbarShownOrDefault()
                            && juranometria.ui.ChartWindowStore.forNode(scratch).maximized()
                            && juranometria.ui.ChartWindowStore.forNode(scratch).bounds()
                                    .equals(java.util.Optional.of(
                                            new java.awt.Rectangle(306, 75, 900, 785))),
                    "the bar's visibility, the ordinary bounds and the maximised flag"
                            + " round-trip, kept apart");
            for (String key : scratch.keys()) {
                require(key.equals("chartToolbarShown") || key.startsWith("window.")
                                || languageKeys.contains(key),
                        "only the chrome's, the window's and the language's keys: " + key);
            }

            // Placement: a display that has gone, and what is never remembered.
            java.awt.Rectangle laptop = new java.awt.Rectangle(0, 33, 1512, 868);
            require(juranometria.ui.ChartWindowPlacement.opening(
                            java.util.Optional.of(new java.awt.Rectangle(1700, -300, 1800, 1200)),
                            java.util.List.of(laptop), new java.awt.Dimension(640, 480))
                            .isEmpty(),
                    "a window remembered on a monitor that has gone opens as it always has");
            require(juranometria.ui.ChartWindowPlacement.opening(
                            java.util.Optional.of(new java.awt.Rectangle(306, 75, 900, 785)),
                            java.util.List.of(laptop), new java.awt.Dimension(640, 480))
                            .equals(java.util.Optional.of(new java.awt.Rectangle(306, 75, 900, 785))),
                    "and one on a screen that exists opens where it was");
            java.awt.Rectangle screen = new java.awt.Rectangle(0, 0, 1512, 982);
            java.awt.Insets bars = new java.awt.Insets(33, 0, 81, 0);
            require(juranometria.ui.ChartWindowPlacement.ordinary(
                            new java.awt.Rectangle(306, 75, 900, 785), true, screen, bars)
                            && !juranometria.ui.ChartWindowPlacement.ordinary(
                                    new java.awt.Rectangle(0, 33, 1512, 868), false, screen, bars)
                            && !juranometria.ui.ChartWindowPlacement.ordinary(
                                    new java.awt.Rectangle(0, 33, 1512, 949), true, screen, bars),
                    "ordinary bounds are remembered; a maximised window's are the flag's;"
                            + " native full screen's are not remembered (measured on #449)");
        } finally {
            scratch.removeNode();
        }
        System.out.println("clean chart OK (View's Chart Toolbar item with the registry's"
                + " keystroke; hidden, the chart gains the bar's height and nothing else;"
                + " the companion's controls reach the chart meanwhile; the choice, the"
                + " ordinary bounds and the maximised flag round-trip; a gone display"
                + " recovered; full screen never remembered)");
    }

    /**
     * The Sun and Moon tables in the Controller, inside the packaged
     * image (Sprint 42, issue #458, ruled on #457): one session per
     * body followed by two hosts - the dialog's content and the
     * Controller's group - over the packaged pack; a draft applied in
     * either shown by both, the other host's unfinished text untouched;
     * building the Controller's groups computes nothing; each body's
     * Show on chart box, the View item and the chart follow one switch
     * the module notifies; opening a table toggles nothing and toggling
     * computes nothing; the Sun's computation is not the Moon's; the
     * saved visibility keys survive the menu move; View > Solar System
     * holds its five entries in the ruled order.
     */
    /**
     * Centre on chart in the packaged image (issue #483): one action for
     * the Sun and the Moon from the Controller's group and the dialog,
     * over the real chart controller and the Solar System module - the
     * typed query computed first, the layer switched on through the
     * module, the chart centred on the table's J2000 place at the normal
     * minimum field, the chart window brought forward - and Jupiter's
     * seam with no button.
     */
    private static void centreOnChartJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-centre-" + System.nanoTime());
        try {
            juranometria.ui.language.InterfaceText en =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            juranometria.ui.language.InterfaceText nb =
                    juranometria.ui.language.InterfaceText.forLanguage("nb-NO");
            juranometria.sky.Observer[] at = {new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("2026-06-21T10:00:00Z"))};
            juranometria.solar.SolarSystemService solar =
                    juranometria.solar.SolarSystemService.load();
            juranometria.ui.solar.SolarTableSession sun =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.sun());
            juranometria.ui.solar.SolarTableSession moon =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.moon());
            juranometria.solarchart.SolarSystemModule module =
                    new juranometria.solarchart.SolarSystemModule(() -> at[0],
                            () -> solar, () -> true);
            juranometria.ui.solar.BodyOnChart sunLayer =
                    juranometria.ui.solar.SunChartSession.switchOf(module,
                            juranometria.ui.solar.SunChartStore.forNode(scratch));
            juranometria.ui.solar.BodyOnChart moonLayer =
                    juranometria.ui.solar.MoonChartSession.switchOf(module,
                            juranometria.ui.solar.MoonChartStore.forNode(scratch));
            ChartViewController navigation = new ChartViewController();
            int[] forward = {0};
            juranometria.ui.solar.CentreOnChart action =
                    new juranometria.ui.solar.CentreOnChart(
                            new juranometria.ui.solar.CentreOnChart.Chart() {
                                @Override
                                public void centre(juranometria.chart.SkyPosition j2000,
                                                   double fieldWidthDegrees) {
                                    navigation.recenter(j2000, fieldWidthDegrees);
                                }

                                @Override
                                public void bringForward() {
                                    forward[0]++;
                                }

                                @Override
                                public double normalMinimumFieldDegrees() {
                                    return juranometria.chart.ChartViewState
                                            .normalMinimumFieldDegrees();
                                }
                            });
            juranometria.ui.solar.SolarSystemSection[] section =
                    new juranometria.ui.solar.SolarSystemSection[1];
            juranometria.ui.solar.SolarTableDialog.Content[] moonDialog =
                    new juranometria.ui.solar.SolarTableDialog.Content[1];
            juranometria.ui.solar.SolarTableDialog.Content[] sunDialog =
                    new juranometria.ui.solar.SolarTableDialog.Content[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                section[0] = new juranometria.ui.solar.SolarSystemSection(sun, moon,
                        sunLayer, moonLayer, null, action, en);
                section[0].inController(
                        juranometria.ui.companion.CompanionStore.forNode(scratch), en);
                moonDialog[0] = juranometria.ui.solar.SolarTableDialog.content(moon, nb,
                        action, moonLayer);
                sunDialog[0] = juranometria.ui.solar.SolarTableDialog.content(sun, en,
                        action, sunLayer);
            });
            require(!module.moonShowing() && !module.sunShowing(), "both layers start off");

            // The Moon from the dialog, its layer off, a chosen range not yet applied.
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                juranometria.ui.solar.SolarTableControls d = moonDialog[0].controls();
                d.rangeView.setSelected(true);
                d.span.setSelectedIndex(0);
                d.step.setSelectedIndex(0);
                d.centreOnChart.doClick();
            });
            juranometria.solar.SolarSystemService.MoonObservation first =
                    (juranometria.solar.SolarSystemService.MoonObservation)
                            moon.result().rows().get(0).observation();
            require(module.moonShowing(), "Centre on chart turned the Moon's layer on");
            require(navigation.state().centre().equals(first.astrometricJ2000())
                            && navigation.state().fieldWidthDegrees() == 1.0
                            && at[0].instant().equals(first.instant()),
                    "the chart is on the range's first Moon, the chart time's, at 1°: "
                            + navigation.state());
            require(section[0].moon().model.getRowCount() == moon.result().rows().size(),
                    "and the Controller's group shows what the dialog computed");

            // The Moon again from the Controller, its layer already on, after the
            // chart was taken elsewhere.
            navigation.recenter(new juranometria.chart.SkyPosition(83.8, -5.4), 24.0);
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                section[0].moon().instantView.setSelected(true);
                section[0].moon().centreOnChart.doClick();
            });
            juranometria.solar.SolarSystemService.MoonObservation now =
                    (juranometria.solar.SolarSystemService.MoonObservation)
                            moon.result().rows().get(0).observation();
            require(module.moonShowing()
                            && navigation.state().centre().equals(now.astrometricJ2000())
                            && navigation.state().fieldWidthDegrees() == 1.0,
                    "found again from the Controller, the layer still on");

            // The Sun from both hosts.
            navigation.recenter(new juranometria.chart.SkyPosition(37.95, 89.26), 36.0);
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    section[0].sun().centreOnChart.doClick());
            juranometria.solar.SolarSystemService.SunObservation sunNow =
                    (juranometria.solar.SolarSystemService.SunObservation)
                            sun.result().rows().get(0).observation();
            require(module.sunShowing()
                            && navigation.state().centre().equals(sunNow.astrometricJ2000())
                            && navigation.state().fieldWidthDegrees() == 1.0,
                    "the Sun from the Controller, its layer turned on");
            navigation.recenter(new juranometria.chart.SkyPosition(279.2, 38.8), 12.0);
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    sunDialog[0].controls().centreOnChart.doClick());
            require(navigation.state().centre().equals(sunNow.astrometricJ2000())
                            && navigation.state().fieldWidthDegrees() == 1.0,
                    "and from the dialog");
            require(action.presses(juranometria.ui.solar.CentreOnChart.Body.MOON) == 2
                            && action.presses(juranometria.ui.solar.CentreOnChart.Body.SUN) == 2
                            && forward[0] == 4,
                    "one action, both hosts, the chart window brought forward each time");
            require("Sentrer på kartet".equals(moonDialog[0].controls().centreOnChart.getText())
                            && "Centre on chart".equals(
                                    section[0].sun().centreOnChart.getText()),
                    "in both languages");
            section[0].release();
            moonDialog[0].controls().release();
            sunDialog[0].controls().release();
            require(moon.subscribers() == 0 && sun.subscribers() == 0,
                    "every host let go of its session");
        } finally {
            scratch.removeNode();
        }
        System.out.println("centre on chart OK (the Sun and the Moon from the Controller and"
                + " the dialog through one action; the typed query computed first; a layer"
                + " that was off turned on, one that was on left on; the chart on the table's"
                + " J2000 place at 1°, brought forward; English and Norwegian)");
    }

    /**
     * Jupiter and the four Galilean moons in the packaged image (issue
     * #474): the Controller's Jupiter group and the Jupiter dialog over
     * one session, building and opening computing nothing; an instant
     * applied from the Controller shown by both; the named triple
     * transit of 2026-12-11 22:45 UTC reading as ruled, in English and
     * Norwegian; a range grouped by instant with the dialog's unfinished
     * text untouched; Jupiter answering before 2000 while the moons
     * refuse; and View > Solar System ending in Jupiter....
     */
    private static void jupiterTableJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-jupiter-" + System.nanoTime());
        try {
            juranometria.ui.language.InterfaceText en =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            juranometria.ui.language.InterfaceText nb =
                    juranometria.ui.language.InterfaceText.forLanguage("nb-NO");
            juranometria.sky.Observer[] at = {new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("2026-12-11T22:45:00Z"))};
            juranometria.solar.JovianSystemService jovian =
                    juranometria.solar.JovianSystemService.load();
            juranometria.ui.solar.JovianTableSession jupiter =
                    new juranometria.ui.solar.JovianTableSession(() -> at[0], () -> jovian);
            juranometria.solar.SolarSystemService solar =
                    juranometria.solar.SolarSystemService.load();
            juranometria.ui.solar.SolarTableSession sun =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.sun());
            juranometria.ui.solar.SolarTableSession moon =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.moon());
            juranometria.solarchart.SolarSystemModule module =
                    new juranometria.solarchart.SolarSystemModule(() -> at[0],
                            () -> solar, () -> true);
            juranometria.ui.solar.SolarSystemSection[] section =
                    new juranometria.ui.solar.SolarSystemSection[1];
            juranometria.ui.solar.JovianTableDialog.Content[] dialog =
                    new juranometria.ui.solar.JovianTableDialog.Content[1];
            juranometria.ui.solar.JovianTableDialog.Content[] norsk =
                    new juranometria.ui.solar.JovianTableDialog.Content[1];
            javax.swing.JMenuBar[] bar = new javax.swing.JMenuBar[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                section[0] = new juranometria.ui.solar.SolarSystemSection(sun, moon,
                        juranometria.ui.solar.SunChartSession.switchOf(module,
                                juranometria.ui.solar.SunChartStore.forNode(scratch)),
                        juranometria.ui.solar.MoonChartSession.switchOf(module,
                                juranometria.ui.solar.MoonChartStore.forNode(scratch)),
                        jupiter, en);
                section[0].inController(
                        juranometria.ui.companion.CompanionStore.forNode(scratch), en);
                dialog[0] = juranometria.ui.solar.JovianTableDialog.content(jupiter, en);
                norsk[0] = juranometria.ui.solar.JovianTableDialog.content(jupiter, nb);
            });
            require(jupiter.computations() == 0,
                    "building the Jupiter group and opening the dialog compute nothing");

            javax.swing.SwingUtilities.invokeAndWait(() -> section[0].jupiter().compute.doClick());
            juranometria.ui.solar.JovianTableControls group = section[0].jupiter();
            juranometria.ui.solar.JovianTableControls shown = dialog[0].controls();
            require(jupiter.computations() == 1 && group.shown() == shown.shown()
                            && shown.model.getRowCount() == 4,
                    "one Compute in the Controller is the dialog's result too");
            java.util.List<String> states = new java.util.ArrayList<>();
            java.util.List<String> tilstand = new java.util.ArrayList<>();
            for (int row = 0; row < 4; row++) {
                states.add((String) shown.model.getValueAt(row, 6));
                tilstand.add((String) norsk[0].controls().model.getValueAt(row, 6));
            }
            require(states.equals(java.util.List.of("in front of Jupiter", "in front of Jupiter",
                            "clear of Jupiter", "in front of Jupiter")),
                    "the triple transit at 22:45 UTC reads Io, Europa and Callisto in front,"
                            + " Ganymede clear: " + states);
            require(tilstand.equals(java.util.List.of("foran Jupiter", "foran Jupiter",
                            "klar av Jupiter", "foran Jupiter"))
                            && "Ganymedes".equals(norsk[0].controls().model.getValueAt(2, 0)),
                    "and in Norwegian: " + tilstand);
            require(shown.cardTitle.getText().equals("Jupiter · 2026-12-11 22:45:00 UTC"),
                    "the Jupiter card names its instant: " + shown.cardTitle.getText());

            // A range applied in the dialog, with another span chosen in the Controller.
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                group.span.setSelectedIndex(3);
                shown.rangeView.setSelected(true);
                shown.span.setSelectedIndex(0);
                shown.step.setSelectedIndex(0);
                shown.apply();
            });
            require(group.model.getRowCount() == 25 * 7 && group.model.moonRows() == 100
                            && group.model.groups() == 25
                            && group.span.getSelectedIndex() == 3,
                    "a range from the dialog is the Controller's, grouped by instant,"
                            + " its own draft untouched");
            for (int g = 0; g < 2; g++) {
                juranometria.ui.solar.JovianTableSession.Entry entry =
                        jupiter.result().entries().get(g);
                java.util.List<String> values = juranometria.ui.solar.JovianMoonsModel
                        .jupiterValues(entry.jupiter(), group.words());
                String position = (String) group.model.getValueAt(g * 7 + 1, 0);
                require(position.contains(values.get(0)) && position.contains(values.get(1)),
                        "each instant of the range carries Jupiter's position: " + position);
            }

            // Before 2000 Jupiter answers and the moons refuse, naming their years.
            at[0] = new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("1950-06-01T00:00:00Z"));
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                group.instantView.setSelected(true);
                group.apply();
            });
            require(group.cardTitle.getText().startsWith("Jupiter · 1950-06-01")
                            && group.model.getRowCount() == 0
                            && group.status().contains("2000-01-01"),
                    "Jupiter answers in 1950, the moons refuse: " + group.status());

            // View > Solar System, ending in Jupiter....
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                bar[0] = AppMenuBar.create(new ChartViewController(), () -> { },
                        () -> { }, () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                        () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                        () -> { }, () -> { }, en);
                AppMenuBar.addJupiterTable(bar[0], en, () -> { });
            });
            javax.swing.JMenu solarMenu = AppMenuBar.solarSystemMenu(bar[0]);
            javax.swing.JMenuItem last = solarMenu.getItem(solarMenu.getItemCount() - 1);
            require(last != null && en.say("menu.jupiter.label").equals(last.getText())
                            && en.say("menu.moon.label").equals(
                                    solarMenu.getItem(solarMenu.getItemCount() - 2).getText()),
                    "View > Solar System ends Moon..., Jupiter...");
            section[0].release();
        } finally {
            scratch.removeNode();
        }
        System.out.println("jupiter table OK (one session in two hosts, building and opening"
                + " compute nothing; the 2026-12-11 22:45 UTC triple transit reads Io, Europa"
                + " and Callisto in front and Ganymede clear in English and Norwegian; a range"
                + " grouped by instant, each group Jupiter's position and its four moons,"
                + " unfinished text untouched; Jupiter before 2000 with the"
                + " moons refused; View > Solar System ends in Jupiter...)");
    }

    /**
     * The Mars table (#603), inside the packaged image: one session in the
     * Controller's Mars group and the dialog; building, expanding and
     * opening compute nothing; at the study's "today" (2026-10-25 12:00 UTC,
     * Oslo) Phobos and Deimos read clear of Mars and Mars gibbous, in English
     * and Norwegian; Phobos behind Mars in its shadow where Horizons codes it
     * U from Oslo (2005-02-27); the moons refused from the TDB boundary, Mars
     * still shown; a range across the boundary keeps Mars at every instant
     * and says where the moons are not computed; View > Solar System has
     * Mars... between Moon... and Jupiter....
     */
    private static void marsTableJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-mars-" + System.nanoTime());
        try {
            juranometria.ui.language.InterfaceText en =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            juranometria.ui.language.InterfaceText nb =
                    juranometria.ui.language.InterfaceText.forLanguage("nb-NO");
            juranometria.sky.Observer[] at = {new juranometria.sky.Observer(59.91, 10.75,
                    MARS_SAMPLE_INSTANT)};
            juranometria.solar.MarsService marsService = juranometria.solar.MarsService.load();
            int[] loads = {0};
            juranometria.ui.solar.MarsTableSession mars =
                    new juranometria.ui.solar.MarsTableSession(() -> at[0], () -> {
                        loads[0]++;
                        return marsService;
                    });
            juranometria.solar.SolarSystemService solar =
                    juranometria.solar.SolarSystemService.load();
            juranometria.ui.solar.SolarTableSession sun =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.sun());
            juranometria.ui.solar.SolarTableSession moon =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.moon());
            juranometria.solarchart.SolarSystemModule module =
                    new juranometria.solarchart.SolarSystemModule(() -> at[0],
                            () -> solar, () -> true);
            juranometria.ui.solar.SolarSystemSection[] section =
                    new juranometria.ui.solar.SolarSystemSection[1];
            juranometria.ui.solar.MarsTableDialog.Content[] norsk =
                    new juranometria.ui.solar.MarsTableDialog.Content[1];
            javax.swing.JMenuBar[] bar = new javax.swing.JMenuBar[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                section[0] = new juranometria.ui.solar.SolarSystemSection(sun, moon,
                        juranometria.ui.solar.SunChartSession.switchOf(module,
                                juranometria.ui.solar.SunChartStore.forNode(scratch)),
                        juranometria.ui.solar.MoonChartSession.switchOf(module,
                                juranometria.ui.solar.MoonChartStore.forNode(scratch)),
                        null, en);
                section[0].withMars(mars, en);
                section[0].inController(
                        juranometria.ui.companion.CompanionStore.forNode(scratch), en);
            });
            require(mars.computations() == 0 && loads[0] == 0,
                    "building the Mars group computes nothing and reads no pack");
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    norsk[0] = juranometria.ui.solar.MarsTableDialog.content(mars, nb));
            require(mars.computations() == 0, "opening the Mars dialog computes nothing");

            juranometria.ui.solar.MarsTableControls group = section[0].mars();
            juranometria.ui.solar.MarsTableControls dialog = norsk[0].controls();
            javax.swing.SwingUtilities.invokeAndWait(group::apply);
            require(mars.computations() == 1 && group.shown() == dialog.shown()
                            && group.model.getRowCount() == 2,
                    "one computation in the Controller is the dialog's result too");
            require("clear of Mars".equals(group.model.getValueAt(0, 6))
                            && "clear of Mars".equals(group.model.getValueAt(1, 6))
                            && "klar av Mars".equals(dialog.model.getValueAt(0, 6))
                            && "Avstand fra Mars".equals(dialog.model.getColumnName(4)),
                    "on 2026-10-25 Phobos and Deimos are clear of Mars, in both languages");
            require("gibbous".equals(group.cardValue("phase"))
                            && "mer enn halvt belyst".equals(dialog.cardValue("phase")),
                    "Mars is gibbous: " + group.cardValue("phase"));
            require(group.cardTitle.getText().equals("Mars · 2026-10-25 12:00:00 UTC"),
                    "the Mars card names its instant: " + group.cardTitle.getText());

            at[0] = new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("2005-02-27T00:00:00Z"));
            javax.swing.SwingUtilities.invokeAndWait(group::apply);
            require("behind Mars, in its shadow".equals(group.model.getValueAt(0, 6))
                            && "bak Mars, i skyggen".equals(dialog.model.getValueAt(0, 6)),
                    "Phobos behind Mars in its shadow where Horizons codes U: "
                            + group.model.getValueAt(0, 6));

            at[0] = new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("2049-12-31T23:59:30Z"));
            javax.swing.SwingUtilities.invokeAndWait(group::apply);
            // The status as spoken, unwrapped: the Controller's narrow layout
            // wraps the shown text where the platform's fonts break it.
            String refusal = group.status.getAccessibleContext().getAccessibleName();
            require(group.cardTitle.getText().startsWith("Mars · 2049-12-31")
                            && group.model.getRowCount() == 0
                            && refusal.contains("end of 2049"),
                    "Mars answers past the TDB boundary, the moons refuse: " + refusal);

            at[0] = new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("2049-12-10T00:00:00Z"));
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                group.rangeView.setSelected(true);
                group.span.setSelectedIndex(2);
                group.step.setSelectedIndex(3);
                group.apply();
            });
            String partly = group.status.getAccessibleContext().getAccessibleName();
            require(mars.result().outcome()
                            == juranometria.ui.solar.MarsTableSession.Outcome.ROWS_MOONS_IN_PART
                            && group.model.groups() == mars.result().entries().size()
                            && partly.contains("Phobos and Deimos are not shown"),
                    "a range across the boundary keeps Mars at every instant: " + partly);

            javax.swing.SwingUtilities.invokeAndWait(() -> {
                bar[0] = AppMenuBar.create(new ChartViewController(), () -> { },
                        () -> { }, () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                        () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                        () -> { }, () -> { }, en);
                AppMenuBar.addJupiterTable(bar[0], en, () -> { });
                AppMenuBar.addMarsTable(bar[0], en, () -> { });
            });
            javax.swing.JMenu solarMenu = AppMenuBar.solarSystemMenu(bar[0]);
            int moonAt = -1;
            int marsAt = -1;
            int jupiterAt = -1;
            for (int i = 0; i < solarMenu.getItemCount(); i++) {
                javax.swing.JMenuItem item = solarMenu.getItem(i);
                String name = item == null ? null : item.getName();
                if (AppMenuBar.MOON_ITEM.equals(name)) {
                    moonAt = i;
                }
                if ("marsTableItem".equals(name)) {
                    marsAt = i;
                }
                if ("jupiterTableItem".equals(name)) {
                    jupiterAt = i;
                }
            }
            require(moonAt >= 0 && marsAt == moonAt + 1 && jupiterAt == marsAt + 1,
                    "View > Solar System has Mars... between Moon... and Jupiter...");
            section[0].release();
            norsk[0].controls().release();
        } finally {
            scratch.removeNode();
        }
        System.out.println("mars table OK (one session in two hosts, building computes nothing"
                + " and reads no pack; on 2026-10-25 12:00 UTC at Oslo Phobos and Deimos clear of"
                + " Mars, Mars gibbous, in English and Norwegian; Phobos behind Mars in its shadow"
                + " on 2005-02-27; the moons refused from the TDB boundary with Mars still shown;"
                + " a range across it keeps Mars at every instant; View > Solar System has Mars..."
                + " between Moon... and Jupiter...)");
    }

    /**
     * The Uranus table (#635), inside the packaged image: one session in
     * the Controller's Uranus group and the dialog; building, expanding and
     * opening compute nothing; at the study's "today" (2026-10-27 12:00 UTC,
     * Oslo) all five moons read clear of Uranus, in English and Norwegian,
     * with the phase angle and no phase word; Miranda behind Uranus in its
     * shadow where Horizons codes it U from Oslo (2005-03-19); before 2000
     * Uranus shown and the moons refused; a range across 2000-01-01 keeps
     * Uranus at every instant; View > Solar System has Uranus... directly
     * after Saturn..., lettered N in English and U in Norwegian.
     */
    private static void uranusTableJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-uranus-" + System.nanoTime());
        try {
            juranometria.ui.language.InterfaceText en =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            juranometria.ui.language.InterfaceText nb =
                    juranometria.ui.language.InterfaceText.forLanguage("nb-NO");
            juranometria.sky.Observer[] at = {new juranometria.sky.Observer(59.91, 10.75,
                    URANUS_SAMPLE_INSTANT)};
            juranometria.solar.UranusService uranusService = juranometria.solar.UranusService.load();
            int[] loads = {0};
            juranometria.ui.solar.UranusTableSession uranus =
                    new juranometria.ui.solar.UranusTableSession(() -> at[0], () -> {
                        loads[0]++;
                        return uranusService;
                    });
            juranometria.solar.SolarSystemService solar =
                    juranometria.solar.SolarSystemService.load();
            juranometria.ui.solar.SolarTableSession sun =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.sun());
            juranometria.ui.solar.SolarTableSession moon =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.moon());
            juranometria.solarchart.SolarSystemModule module =
                    new juranometria.solarchart.SolarSystemModule(() -> at[0],
                            () -> solar, () -> true);
            juranometria.ui.solar.SolarSystemSection[] section =
                    new juranometria.ui.solar.SolarSystemSection[1];
            juranometria.ui.solar.UranusTableDialog.Content[] norsk =
                    new juranometria.ui.solar.UranusTableDialog.Content[1];
            javax.swing.JMenuBar[] bar = new javax.swing.JMenuBar[2];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                section[0] = new juranometria.ui.solar.SolarSystemSection(sun, moon,
                        juranometria.ui.solar.SunChartSession.switchOf(module,
                                juranometria.ui.solar.SunChartStore.forNode(scratch)),
                        juranometria.ui.solar.MoonChartSession.switchOf(module,
                                juranometria.ui.solar.MoonChartStore.forNode(scratch)),
                        null, en);
                section[0].withUranus(uranus, en);
                section[0].inController(
                        juranometria.ui.companion.CompanionStore.forNode(scratch), en);
            });
            require(uranus.computations() == 0 && loads[0] == 0,
                    "building the Uranus group computes nothing and reads no pack");
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    norsk[0] = juranometria.ui.solar.UranusTableDialog.content(uranus, nb));
            require(uranus.computations() == 0, "opening the Uranus dialog computes nothing");

            juranometria.ui.solar.UranusTableControls group = section[0].uranus();
            juranometria.ui.solar.UranusTableControls dialog = norsk[0].controls();
            javax.swing.SwingUtilities.invokeAndWait(group::apply);
            require(uranus.computations() == 1 && group.shown() == dialog.shown()
                            && group.model.getRowCount() == 5,
                    "one computation in the Controller is the dialog's result too");
            boolean allClear = true;
            for (int row = 0; row < 5; row++) {
                allClear &= "clear of Uranus".equals(group.model.getValueAt(row, 6))
                        && "klar av Uranus".equals(dialog.model.getValueAt(row, 6));
            }
            require(allClear && "Avstand fra Uranus".equals(dialog.model.getColumnName(4))
                            && "Miranda".equals(group.model.getValueAt(0, 0))
                            && "Oberon".equals(dialog.model.getValueAt(4, 0)),
                    "on 2026-10-27 all five moons are clear of Uranus, in both languages");
            require(group.cardValue("phaseangle").endsWith("°")
                            && dialog.cardValue("phaseangle").contains(","),
                    "the phase angle, no phase word: " + group.cardValue("phaseangle"));
            require(group.cardTitle.getText().equals("Uranus · 2026-10-27 12:00:00 UTC"),
                    "the Uranus card names its instant: " + group.cardTitle.getText());

            at[0] = new juranometria.sky.Observer(59.91, 10.75, MIRANDA_ECLIPSE_INSTANT);
            javax.swing.SwingUtilities.invokeAndWait(group::apply);
            require("behind Uranus, in its shadow".equals(group.model.getValueAt(0, 6))
                            && "bak Uranus, i skyggen".equals(dialog.model.getValueAt(0, 6)),
                    "Miranda behind Uranus in its shadow where Horizons codes U: "
                            + group.model.getValueAt(0, 6));

            at[0] = new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("1999-12-31T23:59:59Z"));
            javax.swing.SwingUtilities.invokeAndWait(group::apply);
            // The status as spoken, unwrapped: the Controller's narrow layout
            // wraps the shown text where the platform's fonts break it.
            String refusal = group.status.getAccessibleContext().getAccessibleName();
            require(group.cardTitle.getText().startsWith("Uranus · 1999-12-31")
                            && group.model.getRowCount() == 0
                            && refusal.contains("2000-01-01") && refusal.contains("only Uranus"),
                    "Uranus answers before 2000, the moons refuse: " + refusal);

            at[0] = new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("1999-12-10T00:00:00Z"));
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                group.rangeView.setSelected(true);
                group.span.setSelectedIndex(2);
                group.step.setSelectedIndex(3);
                group.apply();
            });
            String partly = group.status.getAccessibleContext().getAccessibleName();
            require(uranus.result().outcome()
                            == juranometria.ui.solar.UranusTableSession.Outcome.ROWS_MOONS_IN_PART
                            && group.model.groups() == uranus.result().entries().size()
                            && partly.contains("the moons are not shown"),
                    "a range across 2000-01-01 keeps Uranus at every instant: " + partly);

            juranometria.ui.language.InterfaceText[] languages = {en, nb};
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                for (int l = 0; l < 2; l++) {
                    bar[l] = AppMenuBar.create(new ChartViewController(), () -> { },
                            () -> { }, () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                            () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                            () -> { }, () -> { }, languages[l]);
                    AppMenuBar.addJupiterTable(bar[l], languages[l], () -> { });
                    AppMenuBar.addSaturnTable(bar[l], languages[l], () -> { });
                    AppMenuBar.addUranusTable(bar[l], languages[l], () -> { });
                }
            });
            int[] letters = {java.awt.event.KeyEvent.VK_N, java.awt.event.KeyEvent.VK_U};
            for (int l = 0; l < 2; l++) {
                javax.swing.JMenu solarMenu = AppMenuBar.solarSystemMenu(bar[l]);
                int saturnAt = -1;
                int uranusAt = -1;
                java.util.Set<Integer> claimed = new java.util.HashSet<>();
                boolean unique = true;
                for (int i = 0; i < solarMenu.getItemCount(); i++) {
                    javax.swing.JMenuItem item = solarMenu.getItem(i);
                    String name = item == null ? null : item.getName();
                    if (item != null && item.getMnemonic() != 0) {
                        unique &= claimed.add(item.getMnemonic());
                    }
                    if ("saturnTableItem".equals(name)) {
                        saturnAt = i;
                    }
                    if ("uranusTableItem".equals(name)) {
                        uranusAt = i;
                        unique &= item.getMnemonic() == letters[l];
                    }
                }
                require(saturnAt >= 0 && uranusAt == saturnAt + 1 && unique,
                        "View > Solar System has Uranus... directly after Saturn..., its own letter");
            }
            section[0].release();
            norsk[0].controls().release();
        } finally {
            scratch.removeNode();
        }
        System.out.println("uranus table OK (one session in two hosts, building computes nothing"
                + " and reads no pack; on 2026-10-27 12:00 UTC at Oslo all five moons clear of"
                + " Uranus, the phase angle and no phase word, in English and Norwegian; Miranda"
                + " behind Uranus in its shadow on 2005-03-19; before 2000 Uranus shown and the"
                + " moons refused; a range across 2000-01-01 keeps Uranus at every instant;"
                + " View > Solar System has Uranus... after Saturn..., lettered N and U)");
    }

    /**
     * The Neptune table (#656), inside the packaged image: one session in
     * the Controller's Neptune group and the dialog; building, expanding and
     * opening compute nothing; at the study's "today" (2026-10-29 12:00 UTC,
     * Oslo) Triton and Nereid read clear of Neptune, in English and
     * Norwegian, with the phase angle and no phase word; Triton behind
     * Neptune in its shadow where Horizons codes it U from Oslo
     * (2044-09-26); before 2000 Neptune shown and the moons refused; a range
     * across 2000-01-01 keeps Neptune at every instant; View > Solar System
     * has Neptune... directly after Uranus..., with no letter (Mars's ruling
     * on #603: every letter of its name is already claimed).
     */
    private static void neptuneTableJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-neptune-" + System.nanoTime());
        try {
            juranometria.ui.language.InterfaceText en =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            juranometria.ui.language.InterfaceText nb =
                    juranometria.ui.language.InterfaceText.forLanguage("nb-NO");
            juranometria.sky.Observer[] at = {new juranometria.sky.Observer(59.91, 10.75,
                    NEPTUNE_SAMPLE_INSTANT)};
            juranometria.solar.NeptuneService neptuneService = juranometria.solar.NeptuneService.load();
            int[] loads = {0};
            juranometria.ui.solar.NeptuneTableSession neptune =
                    new juranometria.ui.solar.NeptuneTableSession(() -> at[0], () -> {
                        loads[0]++;
                        return neptuneService;
                    });
            juranometria.solar.SolarSystemService solar =
                    juranometria.solar.SolarSystemService.load();
            juranometria.ui.solar.SolarTableSession sun =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.sun());
            juranometria.ui.solar.SolarTableSession moon =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.moon());
            juranometria.solarchart.SolarSystemModule module =
                    new juranometria.solarchart.SolarSystemModule(() -> at[0],
                            () -> solar, () -> true);
            juranometria.ui.solar.SolarSystemSection[] section =
                    new juranometria.ui.solar.SolarSystemSection[1];
            juranometria.ui.solar.NeptuneTableDialog.Content[] norsk =
                    new juranometria.ui.solar.NeptuneTableDialog.Content[1];
            javax.swing.JMenuBar[] bar = new javax.swing.JMenuBar[2];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                section[0] = new juranometria.ui.solar.SolarSystemSection(sun, moon,
                        juranometria.ui.solar.SunChartSession.switchOf(module,
                                juranometria.ui.solar.SunChartStore.forNode(scratch)),
                        juranometria.ui.solar.MoonChartSession.switchOf(module,
                                juranometria.ui.solar.MoonChartStore.forNode(scratch)),
                        null, en);
                section[0].withNeptune(neptune, en);
                section[0].inController(
                        juranometria.ui.companion.CompanionStore.forNode(scratch), en);
            });
            require(neptune.computations() == 0 && loads[0] == 0,
                    "building the Neptune group computes nothing and reads no pack");
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    norsk[0] = juranometria.ui.solar.NeptuneTableDialog.content(neptune, nb));
            require(neptune.computations() == 0, "opening the Neptune dialog computes nothing");

            juranometria.ui.solar.NeptuneTableControls group = section[0].neptune();
            juranometria.ui.solar.NeptuneTableControls dialog = norsk[0].controls();
            javax.swing.SwingUtilities.invokeAndWait(group::apply);
            require(neptune.computations() == 1 && group.shown() == dialog.shown()
                            && group.model.getRowCount() == 2,
                    "one computation in the Controller is the dialog's result too");
            boolean allClear = true;
            for (int row = 0; row < 2; row++) {
                allClear &= "clear of Neptune".equals(group.model.getValueAt(row, 6))
                        && "klar av Neptun".equals(dialog.model.getValueAt(row, 6));
            }
            require(allClear && "Avstand fra Neptun".equals(dialog.model.getColumnName(4))
                            && "Triton".equals(group.model.getValueAt(0, 0))
                            && "Nereid".equals(dialog.model.getValueAt(1, 0)),
                    "on 2026-10-29 Triton and Nereid are clear of Neptune, in both languages");
            require(group.cardValue("phaseangle").endsWith("°")
                            && dialog.cardValue("phaseangle").contains(","),
                    "the phase angle, no phase word: " + group.cardValue("phaseangle"));
            require(group.cardTitle.getText().equals("Neptune · 2026-10-29 12:00:00 UTC"),
                    "the Neptune card names its instant: " + group.cardTitle.getText());

            at[0] = new juranometria.sky.Observer(59.91, 10.75, TRITON_ECLIPSE_INSTANT);
            javax.swing.SwingUtilities.invokeAndWait(group::apply);
            require("behind Neptune, in its shadow".equals(group.model.getValueAt(0, 6))
                            && "bak Neptun, i skyggen".equals(dialog.model.getValueAt(0, 6)),
                    "Triton behind Neptune in its shadow where Horizons codes U: "
                            + group.model.getValueAt(0, 6));

            at[0] = new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("1999-12-31T23:59:59Z"));
            javax.swing.SwingUtilities.invokeAndWait(group::apply);
            // The status as spoken, unwrapped: the Controller's narrow layout
            // wraps the shown text where the platform's fonts break it.
            String refusal = group.status.getAccessibleContext().getAccessibleName();
            require(group.cardTitle.getText().startsWith("Neptune · 1999-12-31")
                            && group.model.getRowCount() == 0
                            && refusal.contains("2000-01-01") && refusal.contains("only Neptune"),
                    "Neptune answers before 2000, the moons refuse: " + refusal);

            at[0] = new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("1999-12-10T00:00:00Z"));
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                group.rangeView.setSelected(true);
                group.span.setSelectedIndex(2);
                group.step.setSelectedIndex(3);
                group.apply();
            });
            String partly = group.status.getAccessibleContext().getAccessibleName();
            require(neptune.result().outcome()
                            == juranometria.ui.solar.NeptuneTableSession.Outcome.ROWS_MOONS_IN_PART
                            && group.model.groups() == neptune.result().entries().size()
                            && partly.contains("the moons are not shown"),
                    "a range across 2000-01-01 keeps Neptune at every instant: " + partly);

            juranometria.ui.language.InterfaceText[] languages = {en, nb};
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                for (int l = 0; l < 2; l++) {
                    bar[l] = AppMenuBar.create(new ChartViewController(), () -> { },
                            () -> { }, () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                            () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                            () -> { }, () -> { }, languages[l]);
                    AppMenuBar.addJupiterTable(bar[l], languages[l], () -> { });
                    AppMenuBar.addSaturnTable(bar[l], languages[l], () -> { });
                    AppMenuBar.addUranusTable(bar[l], languages[l], () -> { });
                    AppMenuBar.addNeptuneTable(bar[l], languages[l], () -> { });
                }
            });
            for (int l = 0; l < 2; l++) {
                javax.swing.JMenu solarMenu = AppMenuBar.solarSystemMenu(bar[l]);
                int uranusAt = -1;
                int neptuneAt = -1;
                java.util.Set<Integer> claimed = new java.util.HashSet<>();
                boolean unique = true;
                for (int i = 0; i < solarMenu.getItemCount(); i++) {
                    javax.swing.JMenuItem item = solarMenu.getItem(i);
                    String name = item == null ? null : item.getName();
                    if (item != null && item.getMnemonic() != 0) {
                        unique &= claimed.add(item.getMnemonic());
                    }
                    if ("uranusTableItem".equals(name)) {
                        uranusAt = i;
                    }
                    if ("neptuneTableItem".equals(name)) {
                        neptuneAt = i;
                        unique &= item.getMnemonic() == 0;
                    }
                }
                require(uranusAt >= 0 && neptuneAt == uranusAt + 1 && unique,
                        "View > Solar System has Neptune... directly after Uranus..., with no letter");
            }
            section[0].release();
            norsk[0].controls().release();
        } finally {
            scratch.removeNode();
        }
        System.out.println("neptune table OK (one session in two hosts, building computes nothing"
                + " and reads no pack; on 2026-10-29 12:00 UTC at Oslo Triton and Nereid clear of"
                + " Neptune, the phase angle and no phase word, in English and Norwegian; Triton"
                + " behind Neptune in its shadow on 2044-09-26; before 2000 Neptune shown and the"
                + " moons refused; a range across 2000-01-01 keeps Neptune at every instant;"
                + " View > Solar System has Neptune... after Uranus..., with no letter)");
    }


    /**
     * The Saturn table (#576), inside the packaged image: one session in
     * the Controller's Saturn group and the dialog; building, expanding and
     * opening compute nothing; at the card's instant (2026-10-05 00:00 UTC,
     * Oslo) the rings read open to their south face and Tethys behind Saturn
     * in its shadow, in English and Norwegian; a range is grouped by instant,
     * each group Saturn's three summary lines and its seven moons; Saturn
     * answers in 1950 with the moons refused; View > Solar System has
     * Saturn... directly after Jupiter....
     */
    private static void saturnTableJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-saturn-" + System.nanoTime());
        try {
            juranometria.ui.language.InterfaceText en =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            juranometria.ui.language.InterfaceText nb =
                    juranometria.ui.language.InterfaceText.forLanguage("nb-NO");
            juranometria.sky.Observer[] at = {new juranometria.sky.Observer(59.91, 10.75,
                    SATURN_CARD_INSTANT)};
            juranometria.solar.SaturnSystemService saturnService =
                    juranometria.solar.SaturnSystemService.load();
            int[] loads = {0};
            juranometria.ui.solar.SaturnTableSession saturn =
                    new juranometria.ui.solar.SaturnTableSession(() -> at[0], () -> {
                        loads[0]++;
                        return saturnService;
                    });
            juranometria.solar.SolarSystemService solar =
                    juranometria.solar.SolarSystemService.load();
            juranometria.ui.solar.SolarTableSession sun =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.sun());
            juranometria.ui.solar.SolarTableSession moon =
                    new juranometria.ui.solar.SolarTableSession(() -> at[0], solar,
                            juranometria.ui.solar.SolarTable.moon());
            juranometria.solarchart.SolarSystemModule module =
                    new juranometria.solarchart.SolarSystemModule(() -> at[0],
                            () -> solar, () -> true);
            juranometria.ui.solar.SolarSystemSection[] section =
                    new juranometria.ui.solar.SolarSystemSection[1];
            juranometria.ui.solar.SaturnTableDialog.Content[] norsk =
                    new juranometria.ui.solar.SaturnTableDialog.Content[1];
            javax.swing.JMenuBar[] bar = new javax.swing.JMenuBar[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                section[0] = new juranometria.ui.solar.SolarSystemSection(sun, moon,
                        juranometria.ui.solar.SunChartSession.switchOf(module,
                                juranometria.ui.solar.SunChartStore.forNode(scratch)),
                        juranometria.ui.solar.MoonChartSession.switchOf(module,
                                juranometria.ui.solar.MoonChartStore.forNode(scratch)),
                        null, en);
                section[0].withSaturn(saturn, en);
                section[0].inController(
                        juranometria.ui.companion.CompanionStore.forNode(scratch), en);
            });
            require(saturn.computations() == 0 && loads[0] == 0,
                    "building the Saturn group computes nothing and reads no pack");
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    norsk[0] = juranometria.ui.solar.SaturnTableDialog.content(saturn, nb));
            require(saturn.computations() == 0, "opening the Saturn dialog computes nothing");

            juranometria.ui.solar.SaturnTableControls group = section[0].saturn();
            juranometria.ui.solar.SaturnTableControls dialog = norsk[0].controls();
            javax.swing.SwingUtilities.invokeAndWait(group::apply);
            require(saturn.computations() == 1 && group.shown() == dialog.shown()
                            && group.model.getRowCount() == 7,
                    "one computation in the Controller is the dialog's result too");
            java.util.List<String> states = new java.util.ArrayList<>();
            java.util.List<String> tilstand = new java.util.ArrayList<>();
            for (int row = 0; row < 7; row++) {
                states.add((String) group.model.getValueAt(row, 6));
                tilstand.add((String) dialog.model.getValueAt(row, 6));
            }
            require("behind Saturn, in its shadow".equals(states.get(2))
                            && states.stream().filter("clear of Saturn"::equals).count() == 6,
                    "on 2026-10-05 Tethys is behind Saturn in its shadow, six moons clear: " + states);
            require("bak Saturn, i skyggen".equals(tilstand.get(2))
                            && "Avstand fra Saturn".equals(dialog.model.getColumnName(4)),
                    "and in Norwegian: " + tilstand);
            require(group.cardValue("ringOpening").endsWith("° (south face)")
                            && dialog.cardValue("ringOpening").endsWith("° (sørsiden)"),
                    "the rings open to their south face: " + group.cardValue("ringOpening"));
            require(group.cardTitle.getText().equals("Saturn · 2026-10-05 00:00:00 UTC"),
                    "the Saturn card names its instant: " + group.cardTitle.getText());

            javax.swing.SwingUtilities.invokeAndWait(() -> {
                group.rangeView.setSelected(true);
                group.span.setSelectedIndex(0);
                group.step.setSelectedIndex(0);
                group.apply();
            });
            require(group.model.groups() == 25 && group.model.moonRows() == 175
                            && group.model.getRowCount() == 25 * 11,
                    "a range grouped by instant: a heading, Saturn's three lines and seven moons each");
            juranometria.ui.solar.SaturnTableSession.Entry first = saturn.result().entries().get(0);
            java.util.List<String> values = juranometria.ui.solar.SaturnMoonsModel
                    .saturnValues(first.saturn(), group.words());
            String rings = (String) group.model.getValueAt(3, 0);
            require(rings.contains(values.get(8)) && rings.contains(values.get(10)),
                    "each instant of the range carries Saturn's rings: " + rings);

            at[0] = new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("1950-06-01T00:00:00Z"));
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                group.instantView.setSelected(true);
                group.apply();
            });
            require(group.cardTitle.getText().startsWith("Saturn · 1950-06-01")
                            && group.model.getRowCount() == 0
                            && group.status().contains("2000-01-01"),
                    "Saturn answers in 1950, the moons refuse: " + group.status());

            javax.swing.SwingUtilities.invokeAndWait(() -> {
                bar[0] = AppMenuBar.create(new ChartViewController(), () -> { },
                        () -> { }, () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                        () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                        () -> { }, () -> { }, en);
                AppMenuBar.addJupiterTable(bar[0], en, () -> { });
                AppMenuBar.addSaturnTable(bar[0], en, () -> { });
            });
            javax.swing.JMenu solarMenu = AppMenuBar.solarSystemMenu(bar[0]);
            int jupiterAt = -1;
            int saturnAt = -1;
            for (int i = 0; i < solarMenu.getItemCount(); i++) {
                javax.swing.JMenuItem item = solarMenu.getItem(i);
                if (item != null && "jupiterTableItem".equals(item.getName())) {
                    jupiterAt = i;
                }
                if (item != null && "saturnTableItem".equals(item.getName())) {
                    saturnAt = i;
                }
            }
            require(jupiterAt >= 0 && saturnAt == jupiterAt + 1,
                    "View > Solar System has Saturn... directly after Jupiter...");
            section[0].release();
            norsk[0].controls().release();
        } finally {
            scratch.removeNode();
        }
        System.out.println("saturn table OK (one session in two hosts, building computes nothing"
                + " and reads no pack; on 2026-10-05 00:00 UTC at Oslo the rings open to the"
                + " south face and Tethys is behind Saturn in its shadow, six moons clear, in"
                + " English and Norwegian; a range grouped by instant, each group Saturn's"
                + " position, figure and rings and its seven moons; Saturn before 2000 with the"
                + " moons refused; View > Solar System has Saturn... after Jupiter...)");
    }

    private static void solarSystemControlsJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-solar-controls-" + System.nanoTime());
        try {
            juranometria.ui.language.InterfaceText said =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                    java.time.Instant.parse("2026-06-21T10:00:00Z"));
            juranometria.solar.SolarSystemService solar =
                    juranometria.solar.SolarSystemService.load();
            juranometria.ui.solar.SolarTableSession sun =
                    new juranometria.ui.solar.SolarTableSession(() -> oslo, solar,
                            juranometria.ui.solar.SolarTable.sun());
            juranometria.ui.solar.SolarTableSession moon =
                    new juranometria.ui.solar.SolarTableSession(() -> oslo, solar,
                            juranometria.ui.solar.SolarTable.moon());
            juranometria.solarchart.SolarSystemModule module =
                    new juranometria.solarchart.SolarSystemModule(() -> oslo,
                            () -> solar, () -> true);
            juranometria.ui.solar.SunChartStore sunStore =
                    juranometria.ui.solar.SunChartStore.forNode(scratch);
            juranometria.ui.solar.MoonChartStore moonStore =
                    juranometria.ui.solar.MoonChartStore.forNode(scratch);
            juranometria.ui.solar.SolarSystemSection[] section =
                    new juranometria.ui.solar.SolarSystemSection[1];
            javax.swing.JComponent[] groups = new javax.swing.JComponent[1];
            juranometria.ui.solar.SolarTableDialog.Content[] dialog =
                    new juranometria.ui.solar.SolarTableDialog.Content[1];
            javax.swing.JMenuBar[] bar = new javax.swing.JMenuBar[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                section[0] = new juranometria.ui.solar.SolarSystemSection(sun, moon,
                        juranometria.ui.solar.SunChartSession.switchOf(module, sunStore),
                        juranometria.ui.solar.MoonChartSession.switchOf(module, moonStore),
                        said);
                groups[0] = section[0].inController(
                        juranometria.ui.companion.CompanionStore.forNode(scratch), said);
                bar[0] = AppMenuBar.create(new ChartViewController(), () -> { },
                        () -> { }, () -> { }, () -> { }, () -> { }, () -> { }, () -> { },
                        () -> { }, () -> { }, () -> { },
                        juranometria.ui.solar.SunChartSession.toggle(module, sunStore),
                        juranometria.ui.solar.MoonChartSession.toggle(module, moonStore),
                        () -> { }, () -> { }, said);
                juranometria.ui.solar.SunChartSession.restore(module, sunStore,
                        AppMenuBar.sunChartItem(bar[0]));
                juranometria.ui.solar.MoonChartSession.restore(module, moonStore,
                        AppMenuBar.moonChartItem(bar[0]));
            });
            require(sun.computations() == 0 && moon.computations() == 0,
                    "building the Controller's groups computes nothing");

            // The dialog opens on the Sun's session: its Update is shown by both.
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    dialog[0] = juranometria.ui.solar.SolarTableDialog.content(sun, said));
            require(sun.computations() == 1 && moon.computations() == 0,
                    "the dialog computes on opening (ruled on #400), the Sun only");
            require(section[0].sun().model.getRowCount() == 1
                            && section[0].sun().status().equals(dialog[0].status()),
                    "and the Controller's group shows that result: "
                            + section[0].sun().status());

            // A range applied from the Controller, with another span chosen in the dialog.
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                dialog[0].span.setSelectedIndex(3);
                section[0].sun().rangeView.setSelected(true);
                section[0].sun().apply();
            });
            require(dialog[0].model.getRowCount() == 8
                            && dialog[0].status().equals(section[0].sun().status()),
                    "a range applied in the Controller is the dialog's table too: "
                            + dialog[0].status());
            require(dialog[0].span.getSelectedIndex() == 3,
                    "while the dialog's own draft is untouched");
            require(moon.computations() == 0, "the Sun's range computed nothing for the Moon");

            // One switch per body: the box, the View item and the chart agree.
            javax.swing.AbstractButton sunBox = (javax.swing.AbstractButton)
                    namedIn(groups[0], "sunOnChart");
            javax.swing.JCheckBoxMenuItem sunItem = AppMenuBar.sunChartItem(bar[0]);
            require(!sunBox.isSelected() && !sunItem.isSelected() && !module.sunShowing(),
                    "hidden by default, everywhere");
            javax.swing.SwingUtilities.invokeAndWait(sunItem::doClick);
            require(module.sunShowing() && sunBox.isSelected(),
                    "the View item's choice is the box's and the chart's");
            javax.swing.SwingUtilities.invokeAndWait(sunBox::doClick);
            require(!module.sunShowing() && !sunItem.isSelected(),
                    "and the box's choice is the View item's and the chart's");
            require(sun.computations() == 2 && moon.computations() == 0,
                    "toggling computed no table");
            require(!module.moonShowing(), "and the Moon's switch is its own");
            require(sunStore.shownOrDefault() == false
                            && java.util.Arrays.asList(scratch.keys()).contains("sunOnChartShown"),
                    "the saved visibility key is the one it always was");

            // View > Solar System, in the ruled order.
            javax.swing.JMenu solarMenu = AppMenuBar.solarSystemMenu(bar[0]);
            require(solarMenu != null, "View holds a Solar System submenu");
            java.util.List<String> order = new java.util.ArrayList<>();
            for (int i = 0; i < solarMenu.getItemCount(); i++) {
                javax.swing.JMenuItem item = solarMenu.getItem(i);
                order.add(item == null ? "—" : item.getText());
            }
            require(order.equals(java.util.List.of(said.say("menu.sunchart.label"),
                            said.say("menu.moonchart.label"), "—", said.say("menu.sun.label"),
                            said.say("menu.moon.label"))),
                    "Sun on the chart, Moon on the chart, a separator, Sun..., Moon...: "
                            + order);
        } finally {
            scratch.removeNode();
        }
        System.out.println("solar system controls OK (one session per body in two hosts;"
                + " a draft applied in either shown by both, unfinished text untouched;"
                + " the Controller's groups compute nothing; one switch per body for the"
                + " box, the View item and the chart; toggling computes no table; the"
                + " keys survive; View > Solar System in the ruled order)");
    }

    private static javax.swing.JMenuItem menuItem(javax.swing.JPopupMenu menu,
                                                  String text) {
        for (java.awt.Component component : menu.getComponents()) {
            if (component instanceof javax.swing.JMenuItem item
                    && text.equals(item.getText())) {
                return item;
            }
        }
        throw new IllegalStateException("no menu item " + text);
    }

    private static java.util.List<java.awt.Component> allOf(java.awt.Component root) {
        java.util.List<java.awt.Component> found = new java.util.ArrayList<>();
        found.add(root);
        if (root instanceof java.awt.Container container) {
            for (java.awt.Component child : container.getComponents()) {
                found.addAll(allOf(child));
            }
        }
        return found;
    }

    private static java.awt.Component namedIn(java.awt.Component root,
                                              String name) {
        if (name.equals(root.getName())) {
            return root;
        }
        if (root instanceof java.awt.Container container) {
            for (java.awt.Component child : container.getComponents()) {
                java.awt.Component found = namedIn(child, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * The zoom lock inside the packaged image (Sprint 38, issue #428):
     * the production chart with its wheel handler and the toolbar the
     * application builds. Locked, a wheel notch and a trackpad's fine
     * rotations leave the field and the centre where they are; the
     * toolbar's Zoom In still zooms; unlocked, the wheel zooms again;
     * and the choice round-trips through the bundled runtime's own
     * preference backend on a scratch node.
     */
    private static void zoomLockJourney() throws Exception {
        ChartViewController controller = new ChartViewController();
        juranometria.ui.ZoomLock lock = new juranometria.ui.ZoomLock();
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        juranometria.ui.AtlasToolbar[] bar = new juranometria.ui.AtlasToolbar[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            juranometria.ui.ZoomInteraction.install(chart[0], controller, lock);
            controller.onChange(chart[0]::setViewState);
            chart[0].setSize(900, 700);
            juranometria.ui.language.InterfaceText said =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            bar[0] = new juranometria.ui.AtlasToolbar(controller,
                    new juranometria.ui.SearchField(Atlas.search(), Atlas.assembler(),
                            controller, said),
                    null, null, null, null, lock, said);
        });
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        javax.swing.JToggleButton toggle = bar[0].zoomLockButton();
        require(toggle != null && !toggle.isSelected(),
                "the packaged toolbar carries the zoom lock, unlocked");
        javax.swing.SwingUtilities.invokeAndWait(toggle::doClick);
        require(lock.locked(), "pressing it locks");
        juranometria.chart.ChartViewState before = controller.state();
        for (double rotation : new double[] {-1.0, 1.0, -0.4, -0.4, -0.4}) {
            wheel(chart[0], rotation);
        }
        require(controller.state().equals(before),
                "locked, the wheel and the trackpad leave the field and centre: "
                        + controller.state());
        javax.swing.SwingUtilities.invokeAndWait(() ->
                ((javax.swing.JButton) bar[0].getComponent(0)).doClick());
        require(controller.state().fieldWidthDegrees() < before.fieldWidthDegrees(),
                "locked, the toolbar's Zoom In still zooms");
        javax.swing.SwingUtilities.invokeAndWait(toggle::doClick);
        double field = controller.state().fieldWidthDegrees();
        wheel(chart[0], 1.0);
        require(controller.state().fieldWidthDegrees() > field,
                "unlocked, the wheel zooms again");
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-zoomlock-" + System.nanoTime());
        try {
            juranometria.ui.ZoomLockStore store =
                    juranometria.ui.ZoomLockStore.forNode(scratch);
            require(!store.lockedOrDefault(), "a fresh profile is unlocked");
            store.save(true);
            scratch.flush();
            require(juranometria.ui.ZoomLockStore.forNode(scratch).lockedOrDefault(),
                    "a restart reads the lock back");
        } finally {
            scratch.removeNode();
        }
        System.out.println("zoom lock OK (locked, the wheel and trackpad leave the"
                + " field and centre; the toolbar still zooms; unlocked, the wheel"
                + " zooms; the choice round-trips through the runtime's preferences)");
    }

    /**
     * Pointer navigation in the packaged image (#691, ruled on #690): the
     * Controller's section chooses the session's mode; a horizontal-only
     * drag keeps the grabbed sky on the press row, a locked drag moves
     * nothing, and a Shift-held free drag keeps to its first axis - each
     * through the production drag and real mouse events.
     */
    private static void pointerNavigationJourney() throws Exception {
        ChartViewController controller = new ChartViewController();
        juranometria.ui.PointerDrag drag = new juranometria.ui.PointerDrag();
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        juranometria.ui.PointerNavigationPanel[] panel =
                new juranometria.ui.PointerNavigationPanel[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            juranometria.ui.PanInteraction.install(chart[0], controller, drag);
            controller.onChange(chart[0]::setViewState);
            chart[0].setSize(900, 700);
            panel[0] = new juranometria.ui.PointerNavigationPanel(drag,
                    juranometria.ui.language.InterfaceText.forLanguage("en"));
        });
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        require(drag.mode() == juranometria.ui.PointerDrag.Mode.FREE, "the session starts free");
        javax.swing.JRadioButton horizontal = (javax.swing.JRadioButton) named(panel[0],
                juranometria.ui.PointerNavigationPanel.NAME_PREFIX + "horizontal");
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            horizontal.setSelected(true);
            for (var listener : horizontal.getActionListeners()) {
                listener.actionPerformed(new java.awt.event.ActionEvent(horizontal,
                        java.awt.event.ActionEvent.ACTION_PERFORMED, ""));
            }
        });
        require(drag.mode() == juranometria.ui.PointerDrag.Mode.HORIZONTAL,
                "the Controller's choice sets the mode");
        juranometria.chart.SkyPosition grabbed = skyAtPixel(chart[0], controller, 450, 350);
        pointer(chart[0], java.awt.event.MouseEvent.MOUSE_PRESSED, 450, 350, false);
        pointer(chart[0], java.awt.event.MouseEvent.MOUSE_DRAGGED, 530, 372, false);
        pointer(chart[0], java.awt.event.MouseEvent.MOUSE_DRAGGED, 600, 400, false);
        pointer(chart[0], java.awt.event.MouseEvent.MOUSE_RELEASED, 600, 400, false);
        juranometria.project.PixelPoint at = pixelOfSky(chart[0], grabbed);
        require(Math.hypot(at.x() - 600, at.y() - 350) < 1e-3,
                "horizontal only: the grabbed sky stands on the press row, at " + at);
        require(chart[0].getAccessibleContext().getAccessibleDescription()
                        .endsWith("Dragging keeps to horizontal movement on the screen."),
                "the page says the constraint");
        javax.swing.SwingUtilities.invokeAndWait(() ->
                drag.choose(juranometria.ui.PointerDrag.Mode.LOCKED));
        juranometria.chart.ChartViewState before = controller.state();
        pointer(chart[0], java.awt.event.MouseEvent.MOUSE_PRESSED, 450, 350, false);
        pointer(chart[0], java.awt.event.MouseEvent.MOUSE_DRAGGED, 560, 430, false);
        pointer(chart[0], java.awt.event.MouseEvent.MOUSE_RELEASED, 560, 430, false);
        require(controller.state().equals(before), "locked: the chart did not move");
        javax.swing.SwingUtilities.invokeAndWait(() ->
                drag.choose(juranometria.ui.PointerDrag.Mode.FREE));
        juranometria.chart.SkyPosition held = skyAtPixel(chart[0], controller, 450, 350);
        pointer(chart[0], java.awt.event.MouseEvent.MOUSE_PRESSED, 450, 350, true);
        pointer(chart[0], java.awt.event.MouseEvent.MOUSE_DRAGGED, 452, 343, true);
        pointer(chart[0], java.awt.event.MouseEvent.MOUSE_DRAGGED, 520, 230, false);
        pointer(chart[0], java.awt.event.MouseEvent.MOUSE_RELEASED, 520, 230, false);
        juranometria.project.PixelPoint kept = pixelOfSky(chart[0], held);
        require(Math.hypot(kept.x() - 450, kept.y() - 230) < 1e-3,
                "Shift held at the press: the drag keeps to its first axis, at " + kept);
        require(drag.mode() == juranometria.ui.PointerDrag.Mode.FREE, "no mode left behind");
        System.out.println("pointer navigation OK (the Controller's choice sets the session's"
                + " mode; horizontal only keeps the grabbed sky on the press row and the page"
                + " says so; locked moves nothing; a Shift-held free drag keeps to its first"
                + " axis and leaves no mode behind)");
    }

    /**
     * Keep meridian fixed and Clock mode in the packaged image (#770,
     * ruled on #764): the chart box's Centre on zenith uses a saved chart
     * time and reads no clock; the Controller's switch slides the page
     * onto the drawn meridian and an hour of chart time leaves the zenith
     * where it was while a star moves; a sideways drag moves nothing and
     * a slanted one moves along the meridian; the wheel keeps the centre
     * through the change of projection at 42 degrees; Clock mode reads at
     * once and at each firing, holds drag and wheel, leaves a click its
     * selection, skips a firing while an export holds the context, and
     * stops for a typed chart time; and the whole sky turns both off -
     * through the production interactions and real pointer events.
     */
    private static void press(javax.swing.AbstractButton box) {
        box.setSelected(!box.isSelected());
        for (var listener : box.getActionListeners()) {
            listener.actionPerformed(new java.awt.event.ActionEvent(box,
                    java.awt.event.ActionEvent.ACTION_PERFORMED, ""));
        }
    }

    private static void meridianClockJourney() throws Exception {
        java.time.Instant evening = java.time.Instant.parse("2027-01-15T20:00:00Z");
        java.time.Instant saved = java.time.Instant.parse("2026-03-02T23:15:00Z");
        juranometria.ui.language.InterfaceText en =
                juranometria.ui.language.InterfaceText.forLanguage("en");
        ChartViewController controller = new ChartViewController();
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        juranometria.meridian.MeridianModule[] meridian =
                new juranometria.meridian.MeridianModule[1];
        juranometria.ui.placeandtime.MeridianHold[] hold =
                new juranometria.ui.placeandtime.MeridianHold[1];
        juranometria.ui.placeandtime.PlaceAndTimePanel[] panel =
                new juranometria.ui.placeandtime.PlaceAndTimePanel[1];
        juranometria.ui.WholeSkySession[] wholeSky = new juranometria.ui.WholeSkySession[1];
        java.time.Instant[] now = {evening.plusSeconds(600)};
        Runnable[] tick = new Runnable[1];
        int[] reads = new int[1];
        int[] selections = new int[1];
        SelectionModel selection = new SelectionModel();
        java.util.prefs.Preferences node = java.util.prefs.Preferences.userRoot()
                .node("juranometria-packaged-acceptance-770");
        try {
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
                chart[0].setSize(900, 700);
                juranometria.ui.PanInteraction pan = juranometria.ui.PanInteraction.install(
                        chart[0], controller, new juranometria.ui.PointerDrag());
                juranometria.ui.ZoomInteraction zoom =
                        juranometria.ui.ZoomInteraction.install(chart[0], controller);
                controller.onChange(chart[0]::setViewState);
                controller.recenter(new juranometria.chart.SkyPosition(80.0, 30.0), 120.0);
                juranometria.ui.ChartModuleHost host = new juranometria.ui.ChartModuleHost(
                        chart[0], selection, request -> controller.recenter(request.centre()));
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        host.workingSelection(), host.selectionMode());
                selection.onChange(change -> selections[0]++);
                meridian[0] = host.attach(new juranometria.meridian.MeridianModule(
                        new juranometria.sky.Observer(59.913, 10.752, evening)));
                meridian[0].showing(true, true, true);
                chart[0].setContext(meridian[0].context());
                hold[0] = new juranometria.ui.placeandtime.MeridianHold(controller, meridian[0],
                        () -> {
                            reads[0]++;
                            return now[0];
                        }, (period, firing) -> {
                            tick[0] = firing;
                            return () -> tick[0] = null;
                        }, () -> meridian[0].context().held());
                pan.holdWith(hold[0]);
                zoom.holdWith(hold[0]);
                hold[0].onChange(chart[0]::furnitureChanged);
                juranometria.ui.placeandtime.PlaceAndTimeFurniture.offer(meridian[0],
                        () -> false, new juranometria.ui.placeandtime.UpdateToNow(meridian[0],
                                hold[0]::readClock), en, hold[0]);
                panel[0] = new juranometria.ui.placeandtime.PlaceAndTimePanel(meridian[0],
                        juranometria.ui.placeandtime.PlaceStore.forNode(node),
                        hold[0]::readClock, en, hold[0]);
                wholeSky[0] = new juranometria.ui.WholeSkySession(controller,
                        () -> meridian[0].observer());
            });
            java.util.function.Supplier<juranometria.sky.LocalSky> sky =
                    () -> new juranometria.sky.LocalSky(meridian[0].observer());
            javax.swing.AbstractButton fixed = (javax.swing.AbstractButton) named(panel[0],
                    "keepMeridianFixed");
            javax.swing.AbstractButton clock = (javax.swing.AbstractButton) named(panel[0],
                    "clockMode");
            require(!fixed.isSelected() && !clock.isEnabled(),
                    "off at the start, and Clock mode waits for the switch");

            // Centre on zenith in the box, at a saved chart time.
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    meridian[0].observer(meridian[0].observer().at(saved)));
            javax.swing.SwingUtilities.invokeAndWait(() -> paint(chart[0]));
            require(chart[0].renderedControls().size() == 2
                            && chart[0].renderedControls().get(1).action().label()
                                    .equals("Centre on zenith"),
                    "the box carries Update to now and Centre on zenith");
            java.awt.Rectangle zenithControl = chart[0].renderedControls().get(1).frame();
            int zx = (int) zenithControl.getCenterX();
            int zy = (int) zenithControl.getCenterY();
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_PRESSED, zx, zy, false);
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_RELEASED, zx, zy, false);
            require(controller.state().centre().separationDegrees(sky.get().zenith()) < 1e-9
                            && meridian[0].observer().instant().equals(saved) && reads[0] == 0,
                    "Centre on zenith in the box uses the saved chart time and reads no clock");

            // Keep meridian fixed: the centre slides sideways onto the line.
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                meridian[0].observer(meridian[0].observer().at(evening));
                controller.recenter(new juranometria.chart.SkyPosition(80.0, 30.0), 120.0);
                press(fixed);
            });
            require(hold[0].fixed() && controller.state().centre().decDegrees() == 30.0
                            && juranometria.sky.MeridianAlignment.on(sky.get(),
                                    controller.state().centre()),
                    "the switch slides the centre onto the drawn meridian at its declination");
            juranometria.chart.SkyPosition star = new juranometria.chart.SkyPosition(69.0, 16.5);
            juranometria.project.PixelPoint zenithBefore = pixelOfSky(chart[0],
                    sky.get().zenith());
            juranometria.project.PixelPoint starBefore = pixelOfSky(chart[0], star);
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    meridian[0].observer(meridian[0].observer().at(evening.plusSeconds(3600))));
            juranometria.project.PixelPoint zenithAfter = pixelOfSky(chart[0],
                    sky.get().zenith());
            juranometria.project.PixelPoint starAfter = pixelOfSky(chart[0], star);
            require(Math.hypot(zenithAfter.x() - zenithBefore.x(),
                            zenithAfter.y() - zenithBefore.y()) < 1.0
                            && Math.abs(zenithAfter.x() - 450.0) < 2.0,
                    "an hour on, the zenith is where it was, on the centre column: "
                            + zenithBefore + " to " + zenithAfter);
            require(Math.abs(starAfter.x() - starBefore.x()) > 50.0,
                    "and the sky moved through the frame: " + starBefore + " to " + starAfter);

            // Dragging: sideways moves nothing; slanted moves along the meridian.
            juranometria.chart.ChartViewState still = controller.state();
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_PRESSED, 300, 350, false);
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_DRAGGED, 420, 350, false);
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_RELEASED, 420, 350, false);
            require(controller.state().equals(still), "a sideways drag moves nothing");
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_PRESSED, 200, 300, false);
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_DRAGGED, 330, 380, false);
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_DRAGGED, 360, 420, false);
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_RELEASED, 360, 420, false);
            require(hold[0].fixed() && !controller.state().equals(still)
                            && controller.state().centre().decDegrees() > 30.0
                            && juranometria.sky.MeridianAlignment.on(sky.get(),
                                    controller.state().centre()),
                    "a slanted drag moves along the meridian and stays on it: "
                            + controller.state().centre());

            // The wheel keeps the centre, through the projection change at 42 degrees.
            juranometria.chart.SkyPosition centred = controller.state().centre();
            java.util.Set<juranometria.chart.ChartProjection> drawnBy = new java.util.HashSet<>();
            for (int step = 0; step < 4; step++) {
                drawnBy.add(controller.state().projection());
                wheel(chart[0], -1.0);
                require(controller.state().centre().equals(centred) && hold[0].fixed(),
                        "a wheel step off the centre keeps the page centre at "
                                + controller.state().fieldWidthDegrees());
            }
            drawnBy.add(controller.state().projection());
            require(controller.state().fieldWidthDegrees() < 60.0 && drawnBy.size() == 2,
                    "the wheel crossed a change of projection with the switch on: " + drawnBy);
            for (int step = 0; step < 4; step++) {
                wheel(chart[0], 1.0);
            }
            require(controller.state().fieldWidthDegrees() == 120.0
                            && controller.state().centre().equals(centred),
                    "and came back to 120 degrees on the same centre");

            // Clock mode.
            javax.swing.SwingUtilities.invokeAndWait(() -> press(clock));
            require(hold[0].running() && reads[0] == 1 && tick[0] != null
                            && meridian[0].observer().instant().equals(now[0]),
                    "Clock mode reads the clock at once and starts its timer");
            javax.swing.SwingUtilities.invokeAndWait(() -> paint(chart[0]));
            java.util.List<String> boxLines = chart[0].renderedFurniture().get(0).placed()
                    .furniture().lines();
            require(boxLines.contains("Meridian kept fixed")
                            && boxLines.contains("Clock mode: read every 30 s"),
                    "the box says what is in force: " + boxLines);
            now[0] = now[0].plusSeconds(4 * 3600);
            javax.swing.SwingUtilities.invokeAndWait(() -> tick[0].run());
            require(meridian[0].observer().instant().equals(now[0]) && reads[0] == 2
                            && juranometria.sky.MeridianAlignment.on(sky.get(),
                                    controller.state().centre()),
                    "a firing reads the actual clock, hours on, and the meridian is kept");
            juranometria.chart.ChartViewState heldState = controller.state();
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_PRESSED, 200, 300, false);
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_DRAGGED, 330, 420, false);
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_RELEASED, 330, 420, false);
            wheel(chart[0], -1.0);
            wheel(chart[0], 1.0);
            require(controller.state().equals(heldState),
                    "while the clock runs, a drag and the wheel change nothing");
            int selectedBefore = selections[0];
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_PRESSED, 300, 260, false);
            pointer(chart[0], java.awt.event.MouseEvent.MOUSE_RELEASED, 300, 260, false);
            require(selections[0] > selectedBefore && controller.state().equals(heldState)
                            && hold[0].running(),
                    "a click still selects, and the view stays put");
            java.time.Instant sheetInstant = meridian[0].observer().instant();
            now[0] = now[0].plusSeconds(30);
            javax.swing.SwingUtilities.invokeAndWait(() -> meridian[0].context().hold(() -> {
                tick[0].run();
                return null;
            }));
            require(meridian[0].observer().instant().equals(sheetInstant)
                            && hold[0].skipped() == 1,
                    "a firing while an export holds the context is skipped: one sheet, one"
                            + " instant");
            javax.swing.SwingUtilities.invokeAndWait(() -> tick[0].run());
            require(meridian[0].observer().instant().equals(now[0]),
                    "and the next firing reads the clock as usual");
            javax.swing.JTextField instantField = (javax.swing.JTextField) named(panel[0],
                    "instantField");
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                instantField.setText("2027-03-01 22:00:00");
                instantField.postActionEvent();
            });
            require(!hold[0].running() && tick[0] == null && hold[0].fixed()
                            && meridian[0].observer().instant().equals(
                                    java.time.Instant.parse("2027-03-01T22:00:00Z"))
                            && !clock.isSelected() && fixed.isSelected()
                            && juranometria.sky.MeridianAlignment.on(sky.get(),
                                    controller.state().centre()),
                    "a typed chart time stops the clock, is applied, and the meridian is"
                            + " still kept");

            // The whole sky turns both off; leaving does not turn them back on.
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                press(clock);
                wholeSky[0].enter();
            });
            require(controller.state().wholeSky() && !hold[0].fixed() && !hold[0].running()
                            && tick[0] == null && !fixed.isSelected() && !fixed.isEnabled(),
                    "entering the whole sky turns the switch and the clock off");
            javax.swing.SwingUtilities.invokeAndWait(() -> paint(chart[0]));
            require(chart[0].renderedFurniture().stream().noneMatch(drawn -> drawn.placed()
                            .furniture().lines().contains("Meridian kept fixed")),
                    "and the box no longer says the meridian is kept");
            javax.swing.SwingUtilities.invokeAndWait(() -> wholeSky[0].leave());
            require(!controller.state().wholeSky() && !hold[0].fixed() && fixed.isEnabled(),
                    "leaving the whole sky offers the switch again and does not turn it on");
        } finally {
            node.removeNode();
        }
        System.out.println("meridian clock OK (Centre on zenith in the box uses a saved chart"
                + " time and reads no clock; Keep meridian fixed slides the page onto the"
                + " drawn meridian and an hour of chart time leaves the zenith in place while"
                + " the sky moves; a sideways drag moves nothing and a slanted one moves along"
                + " the meridian; the wheel keeps the centre across a change of projection;"
                + " Clock mode reads at once and at each firing, holds drag and wheel, leaves"
                + " selection, skips a firing during an export and stops for a typed chart"
                + " time; the whole sky turns both off)");
    }

    /**
     * Both dogfooding findings of road #698 in the packaged image (#700):
     * the Controller's Keep one section open (#699) - its box is the
     * remembered choice, opening a section collapses only its own group's
     * siblings as ordinary stored collapses, and turning it off reopens
     * nothing - and complete figures under an absolute stellar limit
     * (#571) - on the 120° page at V 4 no drawn star is fainter than the
     * limit, the figures switched off draw the same stars, the view report
     * counts the endpoints left in open sky, and raising the limit admits
     * them.
     */
    private static void dogfoodingJourney() throws Exception {
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-one-open-" + System.nanoTime());
        try {
            juranometria.ui.language.InterfaceText said =
                    juranometria.ui.language.InterfaceText.forLanguage("en");
            juranometria.ui.companion.CompanionStore store =
                    juranometria.ui.companion.CompanionStore.forNode(scratch);
            java.util.List<juranometria.ui.companion.CompanionSection> chartTab =
                    new java.util.ArrayList<>();
            java.util.List<juranometria.ui.companion.CompanionSection> solarTab =
                    new java.util.ArrayList<>();
            juranometria.ui.companion.OneSectionOpen[] one =
                    new juranometria.ui.companion.OneSectionOpen[1];
            javax.swing.JCheckBox[] box = new javax.swing.JCheckBox[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                for (int i = 0; i < 3; i++) {
                    chartTab.add(juranometria.ui.companion.CompanionSection.remembered(
                            "c" + i, "Chart " + i, new javax.swing.JLabel("c"), said, store,
                            i != 0));
                    solarTab.add(juranometria.ui.companion.CompanionSection.remembered(
                            "s" + i, "Body " + i, new javax.swing.JLabel("s"), said, store,
                            i != 1));
                }
                one[0] = new juranometria.ui.companion.OneSectionOpen(store);
                one[0].govern(chartTab);
                one[0].govern(solarTab);
                box[0] = one[0].checkBox(said);
            });
            require(!box[0].isSelected() && !one[0].on(), "a fresh profile keeps sections independent");
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                box[0].setSelected(true);
                for (var listener : box[0].getActionListeners()) {
                    listener.actionPerformed(new java.awt.event.ActionEvent(box[0],
                            java.awt.event.ActionEvent.ACTION_PERFORMED, ""));
                }
                chartTab.get(2).setExpanded(true);
            });
            require(!chartTab.get(0).expanded() && !chartTab.get(1).expanded()
                            && chartTab.get(2).expanded(),
                    "on: opening a Chart section collapses its siblings");
            require(solarTab.get(1).expanded(), "and the Solar System tab keeps its own");
            require(store.collapsed("c0", false), "an automatic collapse is an ordinary stored one");
            javax.swing.SwingUtilities.invokeAndWait(() -> one[0].setOn(false));
            require(!chartTab.get(0).expanded(), "off: nothing is reopened");
            javax.swing.SwingUtilities.invokeAndWait(() -> one[0].setOn(true));
            scratch.flush();
            require(new juranometria.ui.companion.OneSectionOpen(
                            juranometria.ui.companion.CompanionStore.forNode(scratch)).on(),
                    "a restart reads the choice back");
        } finally {
            scratch.removeNode();
        }

        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            chart[0].setSize(900, 700);
            chart[0].setViewState(new ChartViewState(new SkyPosition(83.0, 0.0), 120.0, 4.0));
        });
        paintHeadless(chart[0]);
        juranometria.render.ChartRenderer renderer = new juranometria.render.ChartRenderer(
                juranometria.chart.StarSizePolicy.DEFAULT, ENGLISH_PAGE);
        juranometria.chart.ChartScene scene = chart[0].currentScene();
        java.util.Set<String> withFigures = new java.util.HashSet<>();
        for (var mark : renderer.drawnMarks(scene, chart[0].drawnOptions())) {
            if (mark.star() != null) {
                require(mark.star().magnitude() <= 4.0,
                        "the limit is absolute: " + mark.star().id() + " V "
                                + mark.star().magnitude());
                withFigures.add(mark.star().id());
            }
        }
        int hidden = endpointsInOpenSky(chart[0], renderer);
        require(hidden > 0, "complete figures reach stars beyond V 4 on the 120° page");
        juranometria.render.ChartOptions o = chart[0].chartOptions();
        javax.swing.SwingUtilities.invokeAndWait(() -> chart[0].setChartOptions(
                new juranometria.render.ChartOptions(o.deepSkyObjects(), o.deepSkyLabels(),
                        false, o.constellationBoundaries(), o.constellationNames(),
                        o.starNames(), o.bayerLetters(), o.flamsteedNumbers(),
                        o.equatorialGrid(), o.titleBlock(), o.magnitudeKey(), o.galaxies(),
                        o.openClusters(), o.globularClusters(), o.nebulae(),
                        o.planetaryNebulae(), o.palette())));
        paintHeadless(chart[0]);
        java.util.Set<String> withoutFigures = new java.util.HashSet<>();
        for (var mark : renderer.drawnMarks(chart[0].currentScene(), chart[0].drawnOptions())) {
            if (mark.star() != null) {
                withoutFigures.add(mark.star().id());
            }
        }
        require(withoutFigures.equals(withFigures), "the figures change only the lines");
        require(endpointsInOpenSky(chart[0], renderer) == 0, "no figures, no count");
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0].setChartOptions(o);
            chart[0].setViewState(new ChartViewState(new SkyPosition(83.0, 0.0), 120.0, 7.0));
        });
        paintHeadless(chart[0]);
        require(endpointsInOpenSky(chart[0], renderer) == 0,
                "raising the limit to V 7 admits every endpoint");
        System.out.println("dogfooding OK (keep one section open: the box is the remembered"
                + " choice, opening collapses only its own group's siblings as stored"
                + " collapses, off reopens nothing; complete figures: at 120° and V 4 no drawn"
                + " star is beyond the limit, " + hidden + " endpoints in open sky are counted"
                + " for the report, figures off draw the same " + withFigures.size()
                + " stars, V 7 admits every endpoint)");
    }

    /**
     * The whole-sky journey (#704, closing road #703): the page as the
     * application composes it - a production chart with the meridian
     * module, the ecliptic and every Solar System module attached as
     * {@code JUranometriaMain} attaches them, driven by the real
     * controller through the one switch - entered from an ordinary 60°
     * page at the Oslo evening of the as-built study; every enabled body
     * accounted for on it and spoken; one body selected a pixel off its
     * mark; Open here landing on the ordinary chart centred there at the
     * field left; a whole-sky bookmark captured with its time and place,
     * written as the one mode member and read back byte for byte, then
     * opened through the real opener after the chart's time and place
     * were moved, so the stored ones become the chart's and the whole sky
     * is entered at the same central meridian. Nothing of the whole sky
     * is stored (R-10): a fresh controller starts ordinary.
     */
    private static void wholeSkyJourney() throws Exception {
        juranometria.sky.Observer evening = new juranometria.sky.Observer(59.91, 10.75,
                java.time.Instant.parse("2026-12-15T21:00:00Z"));
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        juranometria.ui.ChartViewController[] controller =
                new juranometria.ui.ChartViewController[1];
        juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
        juranometria.meridian.MeridianModule[] meridian =
                new juranometria.meridian.MeridianModule[1];
        juranometria.ui.WholeSkySession[] session = new juranometria.ui.WholeSkySession[1];
        juranometria.solar.SolarSystemService solar = juranometria.solar.SolarSystemService.load();
        juranometria.solar.SolarSystemPack solarPack = juranometria.solar.SolarSystemPack.load();
        juranometria.solar.JovianSystemService jovian = new juranometria.solar.JovianSystemService(
                solarPack, juranometria.solar.JovianPack.load());
        juranometria.solar.SaturnSystemService saturn = new juranometria.solar.SaturnSystemService(
                solarPack, juranometria.solar.SaturnPack.load());
        juranometria.solar.MarsService mars = new juranometria.solar.MarsService(solarPack,
                juranometria.solar.PlanetsPack.load(), juranometria.solar.MarsSystemPack.load());
        juranometria.solar.UranusService uranus = juranometria.solar.UranusService.load();
        juranometria.solar.NeptuneService neptune = juranometria.solar.NeptuneService.load();
        int w = 1440;
        int h = 720;
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            chart[0].setSize(w, h);
            controller[0] = new juranometria.ui.ChartViewController();
            controller[0].onChange(chart[0]::setViewState);
            host[0] = new juranometria.ui.ChartModuleHost(chart[0], new SelectionModel(),
                    request -> controller[0].recenter(request.centre()));
            host[0].attach(new juranometria.ui.onthispage.OnThisPageModule(
                    juranometria.ui.language.InterfaceText.forLanguage("en")));
            meridian[0] = host[0].attach(new juranometria.meridian.MeridianModule(evening));
            meridian[0].showing(true, true, true);
            meridian[0].subduing(true);
            chart[0].setContext(meridian[0].context());
            chart[0].setSubdueBelowHorizon(() -> meridian[0].attached() && meridian[0].subduing()
                    ? new juranometria.sky.LocalSky(meridian[0].observer()).zenith() : null);
            host[0].attach(new juranometria.ecliptic.EclipticModule()).showing(true);
            java.util.function.Supplier<juranometria.sky.Observer> observer =
                    () -> meridian[0].attached() ? meridian[0].observer() : null;
            juranometria.solarchart.SolarSystemModule planets = host[0].attach(
                    new juranometria.solarchart.SolarSystemModule(observer, () -> solar,
                            meridian[0]::subduing));
            planets.withMars(() -> mars);
            planets.withUranus(() -> uranus);
            planets.withNeptune(() -> neptune);
            planets.sunShowing(true);
            planets.moonShowing(true);
            planets.mercuryShowing(true);
            planets.venusShowing(true);
            planets.marsShowing(true);
            planets.uranusShowing(true);
            planets.neptuneShowing(true);
            host[0].attach(new juranometria.jovianchart.JovianModule(observer, () -> jovian,
                    meridian[0]::subduing)).showing(true);
            host[0].attach(new juranometria.saturnchart.SaturnModule(observer, () -> saturn,
                    meridian[0]::subduing)).showing(true);
            controller[0].recenter(ChartViewState.DEFAULT.centre(), 60.0);
            session[0] = new juranometria.ui.WholeSkySession(controller[0], observer);
            meridian[0].onChange(session[0]::observerChanged);
        });
        require(!controller[0].state().wholeSky(), "a fresh controller starts ordinary (R-10)");
        javax.swing.SwingUtilities.invokeAndWait(() -> session[0].enter());
        paintHeadless(chart[0]);
        ChartViewState whole = controller[0].state();
        require(whole.wholeSky(), "Whole sky entered through the one switch");
        java.util.Set<String> drawn = new java.util.TreeSet<>();
        for (var body : chart[0].renderedBodies()) {
            drawn.add(body.identity());
        }
        java.util.Set<String> enabled = new java.util.TreeSet<>(java.util.List.of("sun", "moon",
                "mercury", "venus", "mars", "jovian.jupiter", "saturn", "uranus", "neptune"));
        require(drawn.equals(enabled), "every enabled body is on the whole sky: " + drawn);
        String spoken = chart[0].getAccessibleContext().getAccessibleDescription();
        require(spoken.startsWith("Whole sky. Hammer projection, ecliptic north up,"
                + " ecliptic longitude increases left at centre. Central meridian at the"
                + " zenith's ecliptic longitude, "), "the ruled sentence is spoken: " + spoken);
        int below = 0;
        for (String name : new String[] {"Sun", "Moon", "Mercury", "Venus", "Mars", "Jupiter",
                "Saturn", "Uranus", "Neptune"}) {
            require(spoken.contains(name), "the page accounts for " + name + " aloud: " + spoken);
            if (spoken.contains(name + " (below the horizon)")) {
                below++;
            }
        }
        require(spoken.contains("Sun (below the horizon)"), "an evening Sun is below the horizon");
        java.util.List<String> title = new ChartRenderer(StarSizePolicy.DEFAULT, ENGLISH_PAGE)
                .titleBlockLines(chart[0].currentScene());
        require(title.size() == 2 && title.get(0).startsWith("Whole sky · Hammer")
                        && title.get(1).startsWith("Central meridian: zenith's ecliptic longitude"),
                "the ruled title lines: " + title);
        for (String line : title) {
            require(!line.contains("ICRS") && !line.contains("Field"),
                    "no radial claim on the whole sky: " + line);
        }
        String centralLongitude = chart[0].currentScene().title();
        require(centralLongitude.startsWith("λ "), "the language-free subject: " + centralLongitude);

        // Select one body a pixel off its mark, and Open here.
        var saturnMark = chart[0].renderedBodies().stream()
                .filter(b -> b.identity().equals("saturn")).findFirst().orElseThrow();
        var picked = chart[0].selectableBodyAt(saturnMark.centre().x() + 1.0,
                saturnMark.centre().y());
        require(picked.isPresent() && picked.get().identity().equals("saturn"),
                "a pointer a pixel off Saturn selects Saturn on the whole sky");
        SkyPosition where = ChartHitTest.skyAt(
                juranometria.project.DrawnPage.of(chart[0].currentScene()),
                saturnMark.centre().x(), saturnMark.centre().y());
        javax.swing.SwingUtilities.invokeAndWait(() -> controller[0].recenter(where));
        paintHeadless(chart[0]);
        ChartViewState opened = controller[0].state();
        require(!opened.wholeSky(), "Open here leaves the whole sky");
        require(opened.fieldWidthDegrees() == 60.0, "at the field the reader left: "
                + opened.fieldWidthDegrees());
        require(opened.centre().separationDegrees(where) < 1e-9, "centred where Saturn was");
        require(chart[0].currentScene().viewport().fieldWidthDegrees() == 60.0,
                "the ordinary 60° page is drawn");
        require(chart[0].renderedBodies().stream().anyMatch(b -> b.identity().equals("saturn")),
                "Saturn is on the ordinary detailed chart");
        java.util.List<String> ordinary = new ChartRenderer(StarSizePolicy.DEFAULT, ENGLISH_PAGE)
                .titleBlockLines(chart[0].currentScene());
        require(ordinary.stream().anyMatch(l -> l.contains("Field 60.0°")),
                "the ordinary chart states its field again: " + ordinary);

        // A whole-sky bookmark: captured with its time and place, written
        // as the one mode member, read back byte for byte, and opened.
        javax.swing.SwingUtilities.invokeAndWait(() -> session[0].enter());
        paintHeadless(chart[0]);
        juranometria.ui.bookmark.BookmarkCapture.Proposal proposal =
                juranometria.ui.bookmark.BookmarkCapture.propose(controller[0].state(),
                        java.util.List.of("saturn"), "saturn", meridian[0].observer());
        require(proposal.wholeSky() && proposal.timeTicked(),
                "a whole-sky proposal keeps its time and place");
        juranometria.bookmark.BookmarkLibrary.Draft draft =
                juranometria.ui.bookmark.BookmarkCapture.draft(proposal, "Tonight's whole sky",
                        proposal.subjects(), proposal.primary(), false,
                        juranometria.bookmark.ChartTime.Purpose.OBSERVATION, false, null);
        require(draft.time().isPresent() && draft.place().isPresent(),
                "time and place are kept whatever the boxes say (R-11)");
        juranometria.bookmark.Node.Bookmark bookmark = new juranometria.bookmark.Node.Bookmark(
                "whole-sky-1", draft.title(), draft.view(), draft.subjects(), draft.primary(),
                draft.time(), draft.place(), draft.note());
        juranometria.bookmark.Library library = new juranometria.bookmark.Library(
                AppInfo.version(), java.util.List.of(bookmark));
        String text = juranometria.bookmark.BookmarkDocument.text(library);
        require(text.contains("\"version\": 1") && text.contains("\"mode\": \"whole-sky\"")
                        && !text.contains("\"ra\"") && !text.contains("\"field\""),
                "written as the one mode member in schema 1: " + text);
        juranometria.bookmark.BookmarkDocument.Read read =
                juranometria.bookmark.BookmarkDocument.read(text);
        require(read instanceof juranometria.bookmark.BookmarkDocument.Usable, "read back: " + read);
        juranometria.bookmark.Library back =
                ((juranometria.bookmark.BookmarkDocument.Usable) read).library();
        require(back.equals(library) && juranometria.bookmark.BookmarkDocument.text(back)
                .equals(text), "byte for byte");
        juranometria.bookmark.Node.Bookmark stored = (juranometria.bookmark.Node.Bookmark)
                back.root().get(0);
        // Leave, move the chart's time and place, then open the bookmark.
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            session[0].leave();
            meridian[0].observer(new juranometria.sky.Observer(40.0, -74.0,
                    java.time.Instant.parse("2027-03-01T03:00:00Z")));
        });
        paintHeadless(chart[0]);
        require(!controller[0].state().wholeSky()
                        && controller[0].state().fieldWidthDegrees() == 60.0,
                "left to the ordinary page");
        juranometria.ui.bookmark.BookmarkOpener opener = new juranometria.ui.bookmark.BookmarkOpener(
                controller[0], meridian[0], host[0].workingSelection(), host[0]::inventory,
                () -> paintHeadlessNow(chart[0]), candidate -> false, java.util.Map.of(),
                subject -> java.util.Optional.empty(), session[0]::enter);
        juranometria.ui.bookmark.BookmarkOpener.Report[] report =
                new juranometria.ui.bookmark.BookmarkOpener.Report[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> report[0] = opener.open(stored));
        paintHeadless(chart[0]);
        require(controller[0].state().wholeSky(), "opening the bookmark enters the whole sky");
        require(meridian[0].observer().equals(evening),
                "after the stored time and place became the chart's: " + meridian[0].observer());
        require(chart[0].currentScene().title().equals(centralLongitude),
                "at the same central meridian: " + chart[0].currentScene().title()
                        + " vs " + centralLongitude);
        require(chart[0].renderedBodies().size() == 9, "with every body on it again");
        javax.swing.SwingUtilities.invokeAndWait(() -> session[0].leave());
        require(!controller[0].state().wholeSky()
                        && controller[0].state().fieldWidthDegrees() == 60.0,
                "and the ordinary page is restored exactly on leaving (R-8)");
        System.out.println("whole sky OK (entered through the one switch from a 60° page at the"
                + " Oslo evening: " + drawn.size() + " of " + enabled.size() + " enabled bodies"
                + " drawn and spoken, " + below + " below the horizon, the ruled title and"
                + " sentence with no radial claim, central meridian " + centralLongitude
                + "; Saturn selected a pixel off its mark and Open here landed on the ordinary"
                + " 60° chart centred there with Saturn on it; a whole-sky bookmark kept its"
                + " time and place, was written as the one mode member and read back byte for"
                + " byte, and opened through the real opener after the chart's time and place"
                + " were moved, restoring them and the whole sky at the same central meridian;"
                + " leaving restored the 60° page)");
    }

    /** Paints the chart as it stands, on the calling (event) thread. */
    private static void paintHeadlessNow(juranometria.ui.ChartComponent chart) {
        BufferedImage image = new BufferedImage(chart.getWidth(), chart.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = image.createGraphics();
        try {
            chart.paint(g);
        } finally {
            g.dispose();
        }
    }

    /** The view report's count, asked of its one source, the page's drawn marks. */
    private static int endpointsInOpenSky(juranometria.ui.ChartComponent chart,
                                          juranometria.render.ChartRenderer renderer) {
        return juranometria.render.FigureEndpoints.belowLimit(chart.currentScene(),
                chart.drawnOptions(), renderer.drawnMarks(chart.currentScene(),
                        chart.drawnOptions()));
    }

    private static java.awt.Component named(java.awt.Container root, String name) {
        for (java.awt.Component c : root.getComponents()) {
            if (name.equals(c.getName())) {
                return c;
            }
            if (c instanceof java.awt.Container inner) {
                java.awt.Component found = named(inner, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static juranometria.chart.SkyPosition skyAtPixel(
            juranometria.ui.ChartComponent chart, ChartViewController controller, int x, int y) {
        return juranometria.project.PanSolver.skyFromPlane(controller.state().projection(),
                controller.state().centre(), juranometria.project.PanSolver.planeFromPixel(
                        chart.currentScene().viewport(), new juranometria.project.PixelPoint(x, y)));
    }

    private static juranometria.project.PixelPoint pixelOfSky(
            juranometria.ui.ChartComponent chart, juranometria.chart.SkyPosition sky) {
        var viewport = chart.currentScene().viewport();
        var projection = juranometria.project.Projections.of(viewport.projection(),
                viewport.centre());
        return new juranometria.project.ViewportMapping(viewport, projection)
                .toPixel(projection.project(sky).orElseThrow());
    }

    private static void pointer(juranometria.ui.ChartComponent chart, int id, int x, int y,
                                boolean shift) throws Exception {
        int button = id == java.awt.event.MouseEvent.MOUSE_MOVED
                ? java.awt.event.MouseEvent.NOBUTTON : java.awt.event.MouseEvent.BUTTON1;
        int mods = (button == java.awt.event.MouseEvent.BUTTON1
                ? java.awt.event.InputEvent.BUTTON1_DOWN_MASK : 0)
                | (shift ? java.awt.event.InputEvent.SHIFT_DOWN_MASK : 0);
        javax.swing.SwingUtilities.invokeAndWait(() -> chart.dispatchEvent(
                new java.awt.event.MouseEvent(chart, id, System.nanoTime() / 1_000_000, mods,
                        x, y, 1, false, button)));
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
    }

    private static void wheel(juranometria.ui.ChartComponent chart, double rotation)
            throws Exception {
        javax.swing.SwingUtilities.invokeAndWait(() -> chart.dispatchEvent(
                new java.awt.event.MouseWheelEvent(chart,
                        java.awt.event.MouseEvent.MOUSE_WHEEL,
                        System.nanoTime() / 1_000_000, 0, 300, 200, 300, 200, 0, false,
                        java.awt.event.MouseWheelEvent.WHEEL_UNIT_SCROLL, 1,
                        (int) rotation, rotation)));
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
    }

    /**
     * The gallery's moment (#418), restated from
     * {@code juranometria.tool.GalleryPageMain#WHEN} because the
     * packaged journeys do not reach into the study tools;
     * {@code PackagedMoonInstantTest} holds the two equal.
     */
    static final java.time.Instant GALLERY_MOMENT =
            java.time.Instant.parse("2026-03-20T21:33:00Z");

    /**
     * The two-body sheet inside the packaged image (#418, which also
     * corrected #415's export: the application's sheet carried no
     * Solar System body). The production component at the sheet's own
     * chart size, the ecliptic and both bodies on at the gallery's
     * moment, exported to a 300 dpi PNG through the application's own
     * export path; the file's pixels are then held to an inspected
     * recording of the same layers, and that recording to the screen:
     * exact positions, true diameters, opaque discs, and both names
     * placed clear of every reference word, of each other and of every
     * disc. Whether the 4.3 % crescent's direction is visible is not
     * asked here: at 42° it is narrower than the printable outline, and
     * the close gallery page carries that proof.
     */
    private static void solarSystemSheetJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(
                59.913, 10.752, GALLERY_MOMENT);
        juranometria.chart.SkyPosition sun =
                ((juranometria.solar.SolarSystemService.SunObservation)
                        solar.observe(juranometria.solar.SolarSystemService.Body.SUN,
                                oslo)).astrometricJ2000();
        juranometria.solar.SolarSystemService.MoonObservation moonSeen =
                (juranometria.solar.SolarSystemService.MoonObservation)
                        solar.observe(juranometria.solar.SolarSystemService.Body.MOON,
                                oslo);
        juranometria.chart.SkyPosition moon = moonSeen.astrometricJ2000();
        juranometria.sheet.PaperSize paper = juranometria.sheet.PaperSize.A4;
        ChartViewController navigation = new ChartViewController();
        navigation.recenter(halfway(sun, moon), 42.0);
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            chart[0].setSize(paper.chartWideUnits(), paper.chartHighUnits());
            chart[0].setViewState(navigation.state());
            juranometria.ecliptic.EclipticModule ecliptic =
                    new juranometria.ecliptic.EclipticModule();
            ecliptic.showing(true);
            chart[0].overlays().offer(juranometria.ecliptic.EclipticModule.ID,
                    ecliptic::contributedGeometry);
            juranometria.solarchart.SolarSystemModule bodies =
                    new juranometria.solarchart.SolarSystemModule(() -> oslo,
                            () -> solar, () -> false);
            bodies.sunShowing(true);
            bodies.moonShowing(true);
            chart[0].overlays().offer(juranometria.solarchart.SolarSystemModule.ID,
                    bodies::contributedGeometry);
        });
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        java.awt.image.BufferedImage screen = new java.awt.image.BufferedImage(
                paper.chartWideUnits(), paper.chartHighUnits(),
                java.awt.image.BufferedImage.TYPE_INT_RGB);
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            java.awt.Graphics2D g = screen.createGraphics();
            try {
                chart[0].paint(g);
            } finally {
                g.dispose();
            }
        });
        java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> onScreen =
                chart[0].renderedBodies();

        // The application's own export, to a PNG on a scratch folder.
        java.nio.file.Path folder = java.nio.file.Files.createTempDirectory(
                "juranometria-solar-sheet");
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-sheet-" + System.nanoTime());
        java.awt.image.BufferedImage exported;
        try {
            ExportSheet.Outcome outcome = ExportSheetSession.exportTo(
                    folder.resolve("solar-system").toFile(),
                    new ExportSheet.Request(juranometria.sheet.SheetFormat.PNG,
                            paper, 300, false),
                    navigation, chart[0],
                    new ChartOptionsController(ChartOptionsStore.forNode(scratch)),
                    new juranometria.chart.WorkingSelection(), file -> true,
                    juranometria.ui.language.InterfaceText.forLanguage("en"));
            require(outcome instanceof ExportSheet.Outcome.Written,
                    "the two-body sheet is written: " + outcome);
            exported = javax.imageio.ImageIO.read(
                    folder.resolve("solar-system.png").toFile());
        } finally {
            scratch.removeNode();
            try (var files = java.nio.file.Files.list(folder)) {
                for (java.nio.file.Path file : files.toList()) {
                    java.nio.file.Files.delete(file);
                }
            }
            java.nio.file.Files.delete(folder);
        }

        // The same layers, inspected: what the bodies layer placed, and
        // the reference words it was placed against.
        java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> onPaper =
                new java.util.ArrayList<>();
        java.util.List<java.awt.geom.Rectangle2D> words = new java.util.ArrayList<>();
        juranometria.sheet.SheetRecording inspected = juranometria.sheet.ChartSheet.record(
                chart[0].assembler()::assemble, navigation.state(),
                chart[0].chartOptions(),
                juranometria.ui.SheetInk.reference(chart[0], java.util.Set.of()),
                (g, scene, reserved) -> {
                    juranometria.project.DrawnPage page =
                            juranometria.project.DrawnPage.of(scene);
                    var offered = chart[0].overlays().collect();
                    words.addAll(juranometria.ui.ReferenceInk.referenceBoxes(page,
                            offered, ENGLISH_PAGE, reserved, structure -> false));
                    onPaper.addAll(juranometria.ui.ReferenceInk.paintBodies(g, page,
                            offered, juranometria.render.ChartPalette.WHITE_PAPER,
                            ENGLISH_PAGE, reserved, java.util.List.copyOf(words)));
                },
                juranometria.render.ChartRenderer.ReferenceLayer.NONE, paper,
                ENGLISH_PAGE, java.util.Set.of());
        java.awt.image.BufferedImage expected = javax.imageio.ImageIO.read(
                new java.io.ByteArrayInputStream(
                        juranometria.sheet.PngSheetWriter.write(inspected, 300)));
        require(exported.getWidth() == expected.getWidth()
                        && exported.getHeight() == expected.getHeight(),
                "the exported sheet is the inspected sheet's size");
        long differing = 0;
        for (int y = 0; y < expected.getHeight(); y++) {
            for (int x = 0; x < expected.getWidth(); x++) {
                if (exported.getRGB(x, y) != expected.getRGB(x, y)) {
                    differing++;
                }
            }
        }
        require(differing == 0, "the exported sheet is pixel for pixel the"
                + " inspected one: " + differing + " pixels differ");

        // Positions and true diameters, on paper and on screen.
        require(onPaper.size() == 2 && onScreen.size() == 2,
                "both bodies on the sheet and on the screen: " + onPaper + " / " + onScreen);
        juranometria.project.DrawnPage page =
                juranometria.project.DrawnPage.of(chart[0].currentScene());
        juranometria.project.ViewportMapping mapping =
                new juranometria.project.ViewportMapping(page);
        for (int i = 0; i < 2; i++) {
            juranometria.ui.ReferenceInk.BodyPlacement drawn = onPaper.get(i);
            juranometria.ui.ReferenceInk.BodyPlacement shown = onScreen.get(i);
            require(drawn.identity().equals(shown.identity())
                            && Math.abs(drawn.centre().x() - shown.centre().x()) < 1e-9
                            && Math.abs(drawn.centre().y() - shown.centre().y()) < 1e-9
                            && Math.abs(drawn.disc().getBounds2D().getWidth()
                                    - shown.disc().getBounds2D().getWidth()) < 1e-9,
                    "the sheet draws " + drawn.identity() + " where and as large as"
                            + " the screen does");
            juranometria.chart.SkyPosition at = "sun".equals(drawn.identity()) ? sun : moon;
            juranometria.project.PixelPoint projected = mapping.toPixel(
                    page.projection().project(at).orElseThrow());
            double diameter = "sun".equals(drawn.identity())
                    ? ((juranometria.solar.SolarSystemService.SunObservation) solar.observe(
                            juranometria.solar.SolarSystemService.Body.SUN, oslo))
                            .angularDiameterArcseconds()
                    : moonSeen.angularDiameterArcseconds();
            juranometria.project.PixelPoint limb = mapping.toPixel(page.projection()
                    .project(new juranometria.chart.SkyPosition(at.raDegrees(),
                            at.decDegrees() + diameter / 3600.0 / 2.0)).orElseThrow());
            double radius = Math.hypot(limb.x() - projected.x(), limb.y() - projected.y());
            require(Math.hypot(drawn.centre().x() - projected.x(),
                            drawn.centre().y() - projected.y()) < 1e-9
                            && Math.abs(drawn.disc().getBounds2D().getWidth() - 2.0 * radius)
                                    < 1e-9,
                    drawn.identity() + " at its projected position and true size");
        }

        // Opaque: each disc's interior is its own ink in the exported file.
        double toPixels = 300.0 / 72.0;
        for (juranometria.ui.ReferenceInk.BodyPlacement drawn : onPaper) {
            double r = drawn.disc().getBounds2D().getWidth() / 2.0;
            int cx = (int) Math.floor((paper.marginPoints() + drawn.centre().x()) * toPixels);
            int cy = (int) Math.floor((paper.marginPoints() + drawn.centre().y()) * toPixels);
            int inside = (int) Math.round(0.6 * r * toPixels);
            if ("moon".equals(drawn.identity())) {
                // An almost-new Moon: its centre is the inked dark side.
                int red = new java.awt.Color(exported.getRGB(cx, cy)).getRed();
                require(Math.abs(red - (int) Math.round(255
                                * juranometria.ui.ReferenceInk.darkSide())) <= 2,
                        "the Moon's disc is opaque dark side: " + red);
            } else {
                require(new java.awt.Color(exported.getRGB(cx, cy)).getRed() < 60,
                        "the Sun's centre dot");
                for (int[] at : new int[][] {{cx - inside, cy}, {cx + inside, cy},
                        {cx, cy - inside}, {cx, cy + inside}}) {
                    require(exported.getRGB(at[0], at[1]) == java.awt.Color.WHITE.getRGB(),
                            "inside the Sun's ring the paper is the disc's own"
                                    + " ground, nothing showing through");
                }
            }
        }

        // Both names placed, clear of every reference word, of each other
        // and of every disc; the March equinox word kept and clear too.
        java.util.List<java.awt.geom.Ellipse2D> inks = new java.util.ArrayList<>();
        for (juranometria.ui.ReferenceInk.BodyPlacement drawn : onPaper) {
            java.awt.geom.Rectangle2D d = drawn.disc().getBounds2D();
            double grow = Math.max(1.0, d.getWidth() / 2.0 / 12.0) / 2.0 + 1.0;
            inks.add(new java.awt.geom.Ellipse2D.Double(d.getX() - grow, d.getY() - grow,
                    d.getWidth() + 2 * grow, d.getHeight() + 2 * grow));
        }
        require(!words.isEmpty(), "the ecliptic's words are on the sheet");
        for (java.awt.geom.Rectangle2D word : words) {
            for (java.awt.geom.Ellipse2D ink : inks) {
                require(!ink.intersects(word), "no reference word under a disc: " + word);
            }
        }
        for (juranometria.ui.ReferenceInk.BodyPlacement drawn : onPaper) {
            require(drawn.box() != null, drawn.identity() + " is named on the sheet");
            for (java.awt.geom.Rectangle2D word : words) {
                require(!drawn.box().intersects(word),
                        drawn.identity() + "'s name is not on a reference word");
            }
            for (java.awt.geom.Ellipse2D ink : inks) {
                require(!ink.intersects(drawn.box()),
                        drawn.identity() + "'s name is clear of every disc");
            }
        }
        require(!onPaper.get(0).box().intersects(onPaper.get(1).box()),
                "the two names are two labels");
        System.out.println("solar system sheet OK (the application's export of the"
                + " two-body sheet at the gallery's moment is pixel for pixel the"
                + " inspected recording; the Sun and the Moon at their projected"
                + " positions and true sizes, as on screen, opaque, and named"
                + " clear of the ecliptic's words, of each other and of both discs)");
    }

    /** Halfway along the great circle between two positions. */
    private static juranometria.chart.SkyPosition halfway(
            juranometria.chart.SkyPosition a, juranometria.chart.SkyPosition b) {
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;
        for (juranometria.chart.SkyPosition p : java.util.List.of(a, b)) {
            double ra = Math.toRadians(p.raDegrees());
            double dec = Math.toRadians(p.decDegrees());
            x += Math.cos(dec) * Math.cos(ra);
            y += Math.cos(dec) * Math.sin(ra);
            z += Math.sin(dec);
        }
        double ra = Math.toDegrees(Math.atan2(y, x));
        return new juranometria.chart.SkyPosition(ra < 0.0 ? ra + 360.0 : ra,
                Math.toDegrees(Math.atan2(z, Math.hypot(x, y))));
    }

    /**
     * The first quarter of the June 2026 lunation, restated from the
     * fixture {@code docs/studies/solar-system/moon-events-2026.txt}
     * (row {@code first-quarter-june}), because the packaged image
     * carries no studies; {@code PackagedMoonInstantTest} holds the two
     * equal.
     */
    static final java.time.Instant MOON_FIRST_QUARTER =
            java.time.Instant.parse("2026-06-21T21:55:00Z");

    /** Mercury on the chart (#542), inside the image: Venus's journey over Mercury's sample. */
    private static void mercuryOnTheChartJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                MERCURY_SAMPLE_INSTANT);
        juranometria.solar.MercuryService.MercuryObservation venus =
                (juranometria.solar.MercuryService.MercuryObservation)
                        solar.observe(juranometria.solar.SolarSystemService.Body.MERCURY, oslo);
        for (double field : new double[] {8.0,
                juranometria.chart.ChartViewState.normalMinimumFieldDegrees()}) {
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
            juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
                chart[0].setSize(900, 700);
                chart[0].setViewState(new juranometria.chart.ChartViewState(
                        venus.astrometricJ2000(), field, 8.0, null, null));
                host[0] = new juranometria.ui.ChartModuleHost(chart[0], selection, r -> { });
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        host[0].workingSelection(), new juranometria.chart.SelectionMode());
                juranometria.solarchart.SolarSystemModule module =
                        juranometria.ui.solar.SunChartSession.begin(host[0], () -> oslo,
                                () -> solar, () -> false);
                module.mercuryShowing(true);
            });
            try {
                paintHeadless(chart[0]);
                java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                        chart[0].renderedBodies();
                require(drawn.size() == 1 && juranometria.solarchart.SolarSystemModule.MERCURY
                        .equals(drawn.get(0).identity()), "the packaged chart drew Mercury at "
                        + field + "°: " + drawn);
                juranometria.project.DrawnPage page =
                        juranometria.project.DrawnPage.of(chart[0].currentScene());
                juranometria.project.PixelPoint expected =
                        new juranometria.project.ViewportMapping(page).toPixel(
                                page.projection().project(venus.astrometricJ2000()).orElseThrow());
                juranometria.project.PixelPoint centre = drawn.get(0).centre();
                require(Math.hypot(centre.x() - expected.x(), centre.y() - expected.y()) < 0.01,
                        "at the service's J2000 place at " + field + "°");
                require(drawn.get(0).symbol() && Math.abs(drawn.get(0).disc().getBounds2D()
                                .getWidth() - juranometria.solarchart.SolarSystemModule
                                .MERCURY_MINIMUM_MARK_PX) < 0.05,
                        "rule M: the phased 6 px symbol on the ordinary ladder at " + field + "°");
                String said = chart[0].getAccessibleContext().getAccessibleDescription();
                require(said.contains(" Mercury (a cartographic symbol, not Mercury's apparent"
                        + " diameter)."), "spoken as a symbol: " + said);
                if (field == juranometria.chart.ChartViewState.normalMinimumFieldDegrees()) {
                    clickOn(chart[0], centre);
                    require(selection.selection() instanceof juranometria.chart.Selection
                            .Occurrence chosen
                            && juranometria.solarchart.SolarSystemModule.MERCURY.equals(
                                    chosen.identity())
                            && MERCURY_SAMPLE_INSTANT.equals(chosen.instant()),
                            "a click on Mercury's mark is Mercury's occurrence (#513): "
                                    + selection.selection());
                }
            } finally {
                javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
            }
        }
        System.out.println("mercury on the chart OK (the packaged component draws Mercury"
                + " where the service puts it at the 2026 greatest eastern elongation - the"
                + " phased 6 px symbol at 8° and at the minimum field, spoken as one - and a"
                + " click on the mark selects Mercury's occurrence)");
    }

    /**
     * Mars on the chart (#606), inside the image: Mercury's journey over the
     * Mars sample, with the planets pack's Mars service attached as the
     * application attaches it - the phased 6 px symbol at 8° and at the
     * minimum field, spoken as one; a click on the mark selects Mars's
     * occurrence (R-5); and at 1° the closer fields offered with Mars on
     * the page (R-6), zoom in reaching 0.25° with Mars still drawn.
     */
    private static void marsOnTheChartJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.solar.MarsService marsService = juranometria.solar.MarsService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                MARS_SAMPLE_INSTANT);
        juranometria.solar.MarsService.MarsObservation mars = marsService.observe(oslo);
        String identity = juranometria.solarchart.SolarSystemModule.MARS;
        for (double field : new double[] {8.0,
                juranometria.chart.ChartViewState.normalMinimumFieldDegrees()}) {
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
            juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
            juranometria.ui.ChartViewController controller =
                    new juranometria.ui.ChartViewController();
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
                chart[0].setSize(900, 700);
                controller.onChange(chart[0]::setViewState);
                chart[0].setCloserFieldBodies(CLOSER_FIELD_BODIES);
                controller.offerCloserFields(chart[0]::offersCloserField);
                chart[0].onPageContentsChange(controller::closerOfferChanged);
                controller.recenter(mars.astrometricJ2000(), field);
                host[0] = new juranometria.ui.ChartModuleHost(chart[0], selection, r -> { });
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        host[0].workingSelection(), new juranometria.chart.SelectionMode());
                juranometria.solarchart.SolarSystemModule module =
                        juranometria.ui.solar.SunChartSession.begin(host[0], () -> oslo,
                                () -> solar, () -> false);
                module.withMars(() -> marsService);
                module.sunShowing(false);
                module.marsShowing(true);
            });
            try {
                paintHeadless(chart[0]);
                java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                        chart[0].renderedBodies();
                require(drawn.size() == 1 && identity.equals(drawn.get(0).identity()),
                        "the packaged chart drew Mars at " + field + "°: " + drawn);
                juranometria.project.DrawnPage page =
                        juranometria.project.DrawnPage.of(chart[0].currentScene());
                juranometria.project.PixelPoint expected =
                        new juranometria.project.ViewportMapping(page).toPixel(
                                page.projection().project(mars.astrometricJ2000()).orElseThrow());
                juranometria.project.PixelPoint centre = drawn.get(0).centre();
                require(Math.hypot(centre.x() - expected.x(), centre.y() - expected.y()) < 0.01,
                        "at the service's J2000 place at " + field + "°");
                require(drawn.get(0).symbol() && Math.abs(drawn.get(0).disc().getBounds2D()
                                .getWidth() - juranometria.solarchart.SolarSystemModule
                                .MARS_MINIMUM_MARK_PX) < 0.05,
                        "rule M: the phased 6 px symbol on the ordinary ladder at " + field + "°");
                String said = chart[0].getAccessibleContext().getAccessibleDescription();
                require(said.contains(" Mars (a cartographic symbol, not Mars's apparent"
                        + " diameter)."), "spoken as a symbol: " + said);
                if (field == juranometria.chart.ChartViewState.normalMinimumFieldDegrees()) {
                    clickOn(chart[0], centre);
                    require(selection.selection() instanceof juranometria.chart.Selection
                            .Occurrence chosen && identity.equals(chosen.identity())
                            && MARS_SAMPLE_INSTANT.equals(chosen.instant()),
                            "a click on Mars's mark is Mars's occurrence (R-5): "
                                    + selection.selection());
                    javax.swing.SwingUtilities.invokeAndWait(() -> { });
                    require(controller.canZoomIn(), "at 1° with Mars on the page, the closer"
                            + " step is offered (R-6)");
                    javax.swing.SwingUtilities.invokeAndWait(controller::zoomIn);
                    javax.swing.SwingUtilities.invokeAndWait(() -> { });
                    javax.swing.SwingUtilities.invokeAndWait(controller::zoomIn);
                    require(controller.state().fieldWidthDegrees() == 0.25,
                            "zoom in reaches 0.25° on Mars");
                    paintHeadless(chart[0]);
                    require(chart[0].renderedBodies().stream()
                                    .anyMatch(b -> identity.equals(b.identity())),
                            "Mars still drawn at 0.25°");
                }
            } finally {
                javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
            }
        }
        System.out.println("mars on the chart OK (the packaged component draws Mars where the"
                + " planets pack puts it at the Mars sample - the phased 6 px symbol at 8° and at"
                + " the minimum field, spoken as one - a click on the mark selects Mars's"
                + " occurrence, and the closer fields reach 0.25° on Mars)");
    }

    /**
     * Uranus on the chart (#638), inside the image: Mars's journey over the
     * Uranus sample, with the Uranus System pack's service attached as the
     * application attaches it - the 6 px symbol at 8° and at the minimum
     * field, spoken as one (R-1); a click on the mark selects Uranus's
     * occurrence (R-8); and at 1° the closer fields offered with Uranus on
     * the page (R-7), zoom in reaching 0.25° with Uranus still the 6 px mark.
     */
    private static void uranusOnTheChartJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.solar.UranusService uranusService = juranometria.solar.UranusService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                URANUS_SAMPLE_INSTANT);
        juranometria.solar.UranusService.UranusObservation uranus = uranusService.observe(oslo);
        String identity = juranometria.solarchart.SolarSystemModule.URANUS;
        for (double field : new double[] {8.0,
                juranometria.chart.ChartViewState.normalMinimumFieldDegrees()}) {
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
            juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
            juranometria.ui.ChartViewController controller =
                    new juranometria.ui.ChartViewController();
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
                chart[0].setSize(900, 700);
                controller.onChange(chart[0]::setViewState);
                chart[0].setCloserFieldBodies(CLOSER_FIELD_BODIES);
                controller.offerCloserFields(chart[0]::offersCloserField);
                chart[0].onPageContentsChange(controller::closerOfferChanged);
                controller.recenter(uranus.astrometricJ2000(), field);
                host[0] = new juranometria.ui.ChartModuleHost(chart[0], selection, r -> { });
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        host[0].workingSelection(), new juranometria.chart.SelectionMode());
                juranometria.solarchart.SolarSystemModule module =
                        juranometria.ui.solar.SunChartSession.begin(host[0], () -> oslo,
                                () -> solar, () -> false);
                module.withUranus(() -> uranusService);
                module.sunShowing(false);
                module.uranusShowing(true);
            });
            try {
                paintHeadless(chart[0]);
                // Since #638 part 2 a moon standing clear is drawn too: Uranus is
                // found by its identity, first among the bodies the page draws.
                java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                        chart[0].renderedBodies().stream()
                                .filter(b -> identity.equals(b.identity())).toList();
                require(drawn.size() == 1,
                        "the packaged chart drew Uranus at " + field + "°: " + chart[0].renderedBodies());
                juranometria.project.DrawnPage page =
                        juranometria.project.DrawnPage.of(chart[0].currentScene());
                juranometria.project.PixelPoint expected =
                        new juranometria.project.ViewportMapping(page).toPixel(
                                page.projection().project(uranus.astrometricJ2000()).orElseThrow());
                juranometria.project.PixelPoint centre = drawn.get(0).centre();
                require(Math.hypot(centre.x() - expected.x(), centre.y() - expected.y()) < 0.01,
                        "at the service's J2000 place at " + field + "°");
                require(drawn.get(0).symbol() && Math.abs(drawn.get(0).disc().getBounds2D()
                                .getWidth() - juranometria.solarchart.SolarSystemModule
                                .URANUS_MINIMUM_MARK_PX) < 0.05,
                        "rule M: the 6 px symbol at " + field + "°");
                String said = chart[0].getAccessibleContext().getAccessibleDescription();
                require(said.contains(" Uranus (a cartographic symbol, not Uranus's apparent"
                        + " diameter)."), "spoken as a symbol: " + said);
                if (field == juranometria.chart.ChartViewState.normalMinimumFieldDegrees()) {
                    clickOn(chart[0], centre);
                    require(selection.selection() instanceof juranometria.chart.Selection
                            .Occurrence chosen && identity.equals(chosen.identity())
                            && URANUS_SAMPLE_INSTANT.equals(chosen.instant()),
                            "a click on Uranus's mark is Uranus's occurrence (R-8): "
                                    + selection.selection());
                    javax.swing.SwingUtilities.invokeAndWait(() -> { });
                    require(controller.canZoomIn(), "at 1° with Uranus on the page, the closer"
                            + " step is offered (R-7)");
                    javax.swing.SwingUtilities.invokeAndWait(controller::zoomIn);
                    javax.swing.SwingUtilities.invokeAndWait(() -> { });
                    javax.swing.SwingUtilities.invokeAndWait(controller::zoomIn);
                    require(controller.state().fieldWidthDegrees() == 0.25,
                            "zoom in reaches 0.25° on Uranus");
                    paintHeadless(chart[0]);
                    require(chart[0].renderedBodies().stream()
                                    .anyMatch(b -> identity.equals(b.identity()) && b.symbol()
                                            && Math.abs(b.disc().getBounds2D().getWidth()
                                                    - juranometria.solarchart.SolarSystemModule
                                                    .URANUS_MINIMUM_MARK_PX) < 0.05),
                            "Uranus still the 6 px mark at 0.25° (R-1)");
                }
            } finally {
                javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
            }
        }
        System.out.println("uranus on the chart OK (the packaged component draws Uranus where the"
                + " Uranus System pack puts it at the Uranus sample - the 6 px symbol at 8° and at"
                + " the minimum field, spoken as one - a click on the mark selects Uranus's"
                + " occurrence, and the closer fields reach 0.25° on Uranus, still the 6 px mark)");
    }

    /**
     * Neptune on the chart (#659), inside the image: Uranus's journey over the
     * Neptune sample, with the Neptune System pack's service attached as the
     * application attaches it - the 6 px symbol at 8° and at the minimum
     * field, spoken as one (R-1); a click on the mark selects Neptune's
     * occurrence (R-9); and at 1° the closer fields offered with Neptune on
     * the page (R-8), zoom in reaching 0.25° with Neptune still the 6 px mark.
     */
    private static void neptuneOnTheChartJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.solar.NeptuneService neptuneService = juranometria.solar.NeptuneService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                NEPTUNE_SAMPLE_INSTANT);
        juranometria.solar.NeptuneService.NeptuneObservation neptune = neptuneService.observe(oslo);
        String identity = juranometria.solarchart.SolarSystemModule.NEPTUNE;
        for (double field : new double[] {8.0,
                juranometria.chart.ChartViewState.normalMinimumFieldDegrees()}) {
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
            juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
            juranometria.ui.ChartViewController controller =
                    new juranometria.ui.ChartViewController();
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
                chart[0].setSize(900, 700);
                controller.onChange(chart[0]::setViewState);
                chart[0].setCloserFieldBodies(CLOSER_FIELD_BODIES);
                controller.offerCloserFields(chart[0]::offersCloserField);
                chart[0].onPageContentsChange(controller::closerOfferChanged);
                controller.recenter(neptune.astrometricJ2000(), field);
                host[0] = new juranometria.ui.ChartModuleHost(chart[0], selection, r -> { });
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        host[0].workingSelection(), new juranometria.chart.SelectionMode());
                juranometria.solarchart.SolarSystemModule module =
                        juranometria.ui.solar.SunChartSession.begin(host[0], () -> oslo,
                                () -> solar, () -> false);
                module.withNeptune(() -> neptuneService);
                module.sunShowing(false);
                module.neptuneShowing(true);
            });
            try {
                paintHeadless(chart[0]);
                // Since #659 part 2 a moon standing clear is drawn too at 1°: Neptune is
                // found by its identity among the bodies the page draws.
                java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                        chart[0].renderedBodies().stream()
                                .filter(b -> identity.equals(b.identity())).toList();
                require(drawn.size() == 1,
                        "the packaged chart drew Neptune at " + field + "°: " + chart[0].renderedBodies());
                juranometria.project.DrawnPage page =
                        juranometria.project.DrawnPage.of(chart[0].currentScene());
                juranometria.project.PixelPoint expected =
                        new juranometria.project.ViewportMapping(page).toPixel(
                                page.projection().project(neptune.astrometricJ2000()).orElseThrow());
                juranometria.project.PixelPoint centre = drawn.get(0).centre();
                require(Math.hypot(centre.x() - expected.x(), centre.y() - expected.y()) < 0.01,
                        "at the service's J2000 place at " + field + "°");
                require(drawn.get(0).symbol() && Math.abs(drawn.get(0).disc().getBounds2D()
                                .getWidth() - juranometria.solarchart.SolarSystemModule
                                .NEPTUNE_MINIMUM_MARK_PX) < 0.05,
                        "rule M: the 6 px symbol at " + field + "°");
                String said = chart[0].getAccessibleContext().getAccessibleDescription();
                require(said.contains(" Neptune (a cartographic symbol, not Neptune's apparent"
                        + " diameter)."), "spoken as a symbol: " + said);
                if (field == juranometria.chart.ChartViewState.normalMinimumFieldDegrees()) {
                    clickOn(chart[0], centre);
                    require(selection.selection() instanceof juranometria.chart.Selection
                            .Occurrence chosen && identity.equals(chosen.identity())
                            && NEPTUNE_SAMPLE_INSTANT.equals(chosen.instant()),
                            "a click on Neptune's mark is Neptune's occurrence (R-9): "
                                    + selection.selection());
                    javax.swing.SwingUtilities.invokeAndWait(() -> { });
                    require(controller.canZoomIn(), "at 1° with Neptune on the page, the closer"
                            + " step is offered (R-8)");
                    javax.swing.SwingUtilities.invokeAndWait(controller::zoomIn);
                    javax.swing.SwingUtilities.invokeAndWait(() -> { });
                    javax.swing.SwingUtilities.invokeAndWait(controller::zoomIn);
                    require(controller.state().fieldWidthDegrees() == 0.25,
                            "zoom in reaches 0.25° on Neptune");
                    paintHeadless(chart[0]);
                    require(chart[0].renderedBodies().stream()
                                    .anyMatch(b -> identity.equals(b.identity()) && b.symbol()
                                            && Math.abs(b.disc().getBounds2D().getWidth()
                                                    - juranometria.solarchart.SolarSystemModule
                                                    .NEPTUNE_MINIMUM_MARK_PX) < 0.05),
                            "Neptune still the 6 px mark at 0.25° (R-1)");
                }
            } finally {
                javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
            }
        }
        System.out.println("neptune on the chart OK (the packaged component draws Neptune where the"
                + " Neptune System pack puts it at the Neptune sample - the 6 px symbol at 8° and at"
                + " the minimum field, spoken as one - a click on the mark selects Neptune's"
                + " occurrence, and the closer fields reach 0.25° on Neptune, still the 6 px mark)");
    }

    /**
     * Neptune's moons on the chart (#659 part 2), inside the image: at the
     * moons' sample, Neptune on and the page centred on it, at the minimum
     * field Nereid is drawn as a 3 px symbol at its own J2000 place, named,
     * not selectable (R-5, R-9), and Triton, on the mark, is spoken as too
     * close to tell apart; at 8° the moons are not offered (R-6a): none is
     * drawn and none is spoken.
     */
    private static void neptuneMoonsOnTheChartJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.solar.NeptuneService neptuneService = juranometria.solar.NeptuneService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                NEPTUNE_MOONS_SAMPLE_INSTANT);
        juranometria.solar.NeptuneService.Configuration moons = neptuneService.observeMoons(oslo);
        for (double field : new double[] {
                juranometria.chart.ChartViewState.normalMinimumFieldDegrees(), 8.0}) {
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
            juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
                chart[0].setSize(900, 700);
                chart[0].setViewState(new juranometria.chart.ChartViewState(
                        neptuneService.observe(oslo).astrometricJ2000(), field, 8.0, null, null));
                host[0] = new juranometria.ui.ChartModuleHost(chart[0], selection, r -> { });
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        host[0].workingSelection(), new juranometria.chart.SelectionMode());
                juranometria.solarchart.SolarSystemModule module =
                        juranometria.ui.solar.SunChartSession.begin(host[0], () -> oslo,
                                () -> solar, () -> false);
                module.withNeptune(() -> neptuneService);
                module.sunShowing(false);
                module.neptuneShowing(true);
            });
            try {
                paintHeadless(chart[0]);
                java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                        chart[0].renderedBodies();
                String said = chart[0].getAccessibleContext().getAccessibleDescription();
                juranometria.project.DrawnPage page =
                        juranometria.project.DrawnPage.of(chart[0].currentScene());
                juranometria.project.ViewportMapping mapping =
                        new juranometria.project.ViewportMapping(page);
                for (juranometria.solar.NeptuneService.MoonPlace moon : moons.moons()) {
                    String identity = juranometria.solarchart.SolarSystemModule.identityOf(
                            moon.moon());
                    String name = moon.moon().name().charAt(0)
                            + moon.moon().name().substring(1).toLowerCase(java.util.Locale.ROOT);
                    juranometria.ui.ReferenceInk.BodyPlacement placed = drawn.stream()
                            .filter(b -> identity.equals(b.identity())).findFirst().orElse(null);
                    if (field == 8.0) {
                        require(placed == null && !said.contains(" " + name),
                                "at 8° " + name + " is neither drawn nor spoken (R-6a): " + said);
                        continue;
                    }
                    if (placed == null) {
                        require(said.contains(" " + name + ", too close to tell apart at this field,"
                                + " not drawn."), "at " + field + "° " + name + " is not drawn and"
                                + " is spoken so: " + said);
                        continue;
                    }
                    require(placed.symbol() && !placed.selectable()
                            && Math.abs(placed.disc().getBounds2D().getWidth()
                                    - juranometria.solarchart.SolarSystemModule.NEPTUNE_MOON_MARK_PX)
                                    < 0.05, name + " is a 3 px symbol, not selectable: " + drawn);
                    juranometria.project.PixelPoint expected = mapping.toPixel(page.projection()
                            .project(moon.astrometricJ2000()).orElseThrow());
                    require(Math.hypot(placed.centre().x() - expected.x(),
                                    placed.centre().y() - expected.y()) < 0.01,
                            name + " at the service's J2000 place");
                    require(said.contains(" " + name + " (a cartographic symbol, not " + name
                            + "'s apparent diameter)."), "spoken as a symbol: " + said);
                }
                if (field != 8.0) {
                    String nereid = juranometria.solarchart.SolarSystemModule.identityOf(
                            juranometria.solar.NeptuneService.Moon.NEREID);
                    String triton = juranometria.solarchart.SolarSystemModule.identityOf(
                            juranometria.solar.NeptuneService.Moon.TRITON);
                    require(drawn.stream().anyMatch(b -> nereid.equals(b.identity()))
                                    && drawn.stream().noneMatch(b -> triton.equals(b.identity())),
                            "at the minimum field Nereid stands clear and is drawn, Triton on the"
                                    + " mark is not: " + drawn);
                }
            } finally {
                javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
            }
        }
        System.out.println("neptune moons on the chart OK (the packaged component draws Nereid at the"
                + " 2026 opposition as a 3 px symbol at its own J2000 place at the minimum field,"
                + " named and not selectable, Triton on the mark spoken as too close to tell apart;"
                + " at 8° the moons are not offered: none drawn, none spoken)");
    }

    /**
     * Phobos and Deimos on the chart (#606 part 2), inside the image: at
     * the moons' sample, Mars on and the page centred on it, at the
     * minimum field both moons are drawn as 3 px symbols at their own
     * J2000 places, named, not selectable - a click on one is not an
     * occurrence of it; at 8° neither is drawn (no floor, R-3) and the
     * page says each is too close to tell apart.
     */
    private static void marsMoonsOnTheChartJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.solar.MarsService marsService = juranometria.solar.MarsService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                MARS_MOONS_SAMPLE_INSTANT);
        juranometria.solar.MarsService.Configuration moons = marsService.observeMoons(oslo);
        for (double field : new double[] {
                juranometria.chart.ChartViewState.normalMinimumFieldDegrees(), 8.0}) {
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
            juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
                chart[0].setSize(900, 700);
                chart[0].setViewState(new juranometria.chart.ChartViewState(
                        marsService.observe(oslo).astrometricJ2000(), field, 8.0, null, null));
                host[0] = new juranometria.ui.ChartModuleHost(chart[0], selection, r -> { });
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        host[0].workingSelection(), new juranometria.chart.SelectionMode());
                juranometria.solarchart.SolarSystemModule module =
                        juranometria.ui.solar.SunChartSession.begin(host[0], () -> oslo,
                                () -> solar, () -> false);
                module.withMars(() -> marsService);
                module.sunShowing(false);
                module.marsShowing(true);
            });
            try {
                paintHeadless(chart[0]);
                java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                        chart[0].renderedBodies();
                String said = chart[0].getAccessibleContext().getAccessibleDescription();
                juranometria.project.DrawnPage page =
                        juranometria.project.DrawnPage.of(chart[0].currentScene());
                juranometria.project.ViewportMapping mapping =
                        new juranometria.project.ViewportMapping(page);
                for (juranometria.solar.MarsService.MoonPlace moon : moons.moons()) {
                    String identity = juranometria.solarchart.SolarSystemModule.identityOf(
                            moon.moon());
                    juranometria.ui.ReferenceInk.BodyPlacement placed = drawn.stream()
                            .filter(b -> identity.equals(b.identity())).findFirst().orElse(null);
                    String name = placed == null ? identity : placed.name();
                    if (field == 8.0) {
                        require(placed == null && said.contains(", too close to tell apart at"
                                + " this field, not drawn."), "at 8° " + identity + " stands on"
                                + " Mars's mark: not drawn, and spoken: " + said);
                        continue;
                    }
                    require(placed != null && placed.symbol() && !placed.selectable()
                            && Math.abs(placed.disc().getBounds2D().getWidth()
                                    - juranometria.solarchart.SolarSystemModule.MARS_MOON_MARK_PX)
                                    < 0.05, "at the minimum field " + identity + " is a 3 px"
                                    + " symbol, not selectable: " + drawn);
                    juranometria.project.PixelPoint expected = mapping.toPixel(page.projection()
                            .project(moon.astrometricJ2000()).orElseThrow());
                    require(Math.hypot(placed.centre().x() - expected.x(),
                                    placed.centre().y() - expected.y()) < 0.01,
                            name + " at the service's J2000 place");
                    require(said.contains(" " + name + " (a cartographic symbol, not " + name
                            + "'s apparent diameter)."), "spoken as a symbol: " + said);
                }
            } finally {
                javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
            }
        }
        System.out.println("mars moons on the chart OK (the packaged component draws Phobos and"
                + " Deimos at the moons' sample as 3 px symbols at their own J2000 places at the"
                + " minimum field, named and not selectable; at 8° neither is drawn and the page"
                + " says each is too close to tell apart)");
    }

    /**
     * Uranus's moons on the chart (#638 part 2), inside the image: at the
     * moons' sample, Uranus on and the page centred on it, at the minimum
     * field Titania and Oberon are drawn as 3 px symbols at their own J2000
     * places, named, not selectable (R-5, R-8), and every moon not drawn is
     * spoken as too close to tell apart; at 8° none is drawn (no floor).
     */
    private static void uranusMoonsOnTheChartJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.solar.UranusService uranusService = juranometria.solar.UranusService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                URANUS_MOONS_SAMPLE_INSTANT);
        juranometria.solar.UranusService.Configuration moons = uranusService.observeMoons(oslo);
        for (double field : new double[] {
                juranometria.chart.ChartViewState.normalMinimumFieldDegrees(), 8.0}) {
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
            juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
                chart[0].setSize(900, 700);
                chart[0].setViewState(new juranometria.chart.ChartViewState(
                        uranusService.observe(oslo).astrometricJ2000(), field, 8.0, null, null));
                host[0] = new juranometria.ui.ChartModuleHost(chart[0], selection, r -> { });
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        host[0].workingSelection(), new juranometria.chart.SelectionMode());
                juranometria.solarchart.SolarSystemModule module =
                        juranometria.ui.solar.SunChartSession.begin(host[0], () -> oslo,
                                () -> solar, () -> false);
                module.withUranus(() -> uranusService);
                module.sunShowing(false);
                module.uranusShowing(true);
            });
            try {
                paintHeadless(chart[0]);
                java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                        chart[0].renderedBodies();
                String said = chart[0].getAccessibleContext().getAccessibleDescription();
                juranometria.project.DrawnPage page =
                        juranometria.project.DrawnPage.of(chart[0].currentScene());
                juranometria.project.ViewportMapping mapping =
                        new juranometria.project.ViewportMapping(page);
                int count = 0;
                for (juranometria.solar.UranusService.MoonPlace moon : moons.moons()) {
                    String identity = juranometria.solarchart.SolarSystemModule.identityOf(
                            moon.moon());
                    String name = moon.moon().name().charAt(0)
                            + moon.moon().name().substring(1).toLowerCase(java.util.Locale.ROOT);
                    juranometria.ui.ReferenceInk.BodyPlacement placed = drawn.stream()
                            .filter(b -> identity.equals(b.identity())).findFirst().orElse(null);
                    if (placed == null) {
                        require(said.contains(" " + name + ", too close to tell apart at this field,"
                                + " not drawn."), "at " + field + "° " + name + " is not drawn and"
                                + " is spoken so: " + said);
                        continue;
                    }
                    count++;
                    require(field != 8.0, "at 8° no moon of Uranus is drawn: " + drawn);
                    require(placed.symbol() && !placed.selectable()
                            && Math.abs(placed.disc().getBounds2D().getWidth()
                                    - juranometria.solarchart.SolarSystemModule.URANUS_MOON_MARK_PX)
                                    < 0.05, name + " is a 3 px symbol, not selectable: " + drawn);
                    juranometria.project.PixelPoint expected = mapping.toPixel(page.projection()
                            .project(moon.astrometricJ2000()).orElseThrow());
                    require(Math.hypot(placed.centre().x() - expected.x(),
                                    placed.centre().y() - expected.y()) < 0.01,
                            name + " at the service's J2000 place");
                    require(said.contains(" " + name + " (a cartographic symbol, not " + name
                            + "'s apparent diameter)."), "spoken as a symbol: " + said);
                }
                if (field != 8.0) {
                    String titania = juranometria.solarchart.SolarSystemModule.identityOf(
                            juranometria.solar.UranusService.Moon.TITANIA);
                    String oberon = juranometria.solarchart.SolarSystemModule.identityOf(
                            juranometria.solar.UranusService.Moon.OBERON);
                    require(drawn.stream().anyMatch(b -> titania.equals(b.identity()))
                                    && drawn.stream().anyMatch(b -> oberon.equals(b.identity())),
                            "at the minimum field Titania and Oberon stand clear and are drawn: "
                                    + count + " moons drawn");
                }
            } finally {
                javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
            }
        }
        System.out.println("uranus moons on the chart OK (the packaged component draws Titania and"
                + " Oberon at the 2026 opposition as 3 px symbols at their own J2000 places at the"
                + " minimum field, named and not selectable, every moon not drawn spoken as too close"
                + " to tell apart; at 8° none is drawn)");
    }

    /**
     * The closer fields inside the packaged image (#544, closing #481,
     * rulings 4-6 on #539): wired as the application wires them, zoom in
     * at 1° is the closer step where Mercury stands on the page it would
     * show - 0.5°, then 0.25° - and at 0.25° Mercury's true disc is
     * drawn with both its lit and dark sides (ruling 4's acceptance); a
     * pan that leaves Mercury keeps the field and offers no closer step;
     * zoom out returns to the ladder.
     */
    private static void closerFieldsJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                MERCURY_SAMPLE_INSTANT);
        juranometria.chart.SkyPosition place =
                ((juranometria.solar.MercuryService.MercuryObservation) solar.observe(
                        juranometria.solar.SolarSystemService.Body.MERCURY, oslo))
                        .astrometricJ2000();
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        juranometria.ui.ChartViewController controller =
                new juranometria.ui.ChartViewController();
        juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            chart[0].setSize(900, 700);
            controller.onChange(chart[0]::setViewState);
            chart[0].setCloserFieldBodies(CLOSER_FIELD_BODIES);
            controller.offerCloserFields(chart[0]::offersCloserField);
            chart[0].onPageContentsChange(controller::closerOfferChanged);
            controller.recenter(place, 1.0);
            host[0] = new juranometria.ui.ChartModuleHost(chart[0],
                    new juranometria.chart.SelectionModel(), r -> { });
            juranometria.solarchart.SolarSystemModule module =
                    juranometria.ui.solar.SunChartSession.begin(host[0], () -> oslo,
                            () -> solar, () -> false);
            module.sunShowing(false);
            module.mercuryShowing(true);
        });
        try {
            javax.swing.SwingUtilities.invokeAndWait(() -> { });
            require(controller.canZoomIn(), "at 1° with Mercury on the page, the closer step"
                    + " is offered");
            javax.swing.SwingUtilities.invokeAndWait(controller::zoomIn);
            require(controller.state().fieldWidthDegrees() == 0.5, "zoom in reaches 0.5°");
            javax.swing.SwingUtilities.invokeAndWait(controller::zoomIn);
            require(controller.state().fieldWidthDegrees() == 0.25, "and then 0.25°");
            require(!controller.canZoomIn(), "0.25° is the closest");
            java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(900, 700,
                    java.awt.image.BufferedImage.TYPE_INT_RGB);
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                java.awt.Graphics2D g = image.createGraphics();
                try {
                    chart[0].paint(g);
                } finally {
                    g.dispose();
                }
            });
            juranometria.ui.ReferenceInk.BodyPlacement drawn = chart[0].renderedBodies()
                    .stream().filter(b -> juranometria.solarchart.SolarSystemModule.MERCURY
                            .equals(b.identity())).findFirst().orElse(null);
            require(drawn != null && !drawn.symbol(), "at 0.25° Mercury is its true disc: "
                    + drawn);
            double diameter = drawn.disc().getBounds2D().getWidth();
            double cx = drawn.centre().x() + chart[0].pageOffsetX();
            double cy = drawn.centre().y() + chart[0].pageOffsetY();
            double inner = diameter / 2.0 - 1.0;
            int lit = 0;
            int dark = 0;
            for (int y = (int) (cy - inner); y <= (int) (cy + inner); y++) {
                for (int x = (int) (cx - inner); x <= (int) (cx + inner); x++) {
                    if (Math.hypot(x + 0.5 - cx, y + 0.5 - cy) > inner) {
                        continue;
                    }
                    int rgb = image.getRGB(x, y);
                    int luminance = ((rgb >> 16 & 0xff) + (rgb >> 8 & 0xff) + (rgb & 0xff)) / 3;
                    if (luminance > 200) {
                        lit++;
                    } else if (luminance < 120) {
                        dark++;
                    }
                }
            }
            require(lit >= 3 && dark >= 3, "Mercury's phase is on the screen at 0.25°: " + lit
                    + " lit and " + dark + " dark pixels");
            String said = chart[0].getAccessibleContext().getAccessibleDescription();
            require(said.contains("Closer field 0.25 degrees wide"), "called a closer field: "
                    + said);
            javax.swing.SwingUtilities.invokeAndWait(() -> controller.recenter(
                    new juranometria.chart.SkyPosition(place.raDegrees() + 1.0,
                            place.decDegrees())));
            require(controller.state().fieldWidthDegrees() == 0.25
                    && !controller.canZoomIn(), "a pan off Mercury keeps the field and offers"
                    + " nothing closer");
            javax.swing.SwingUtilities.invokeAndWait(controller::zoomOut);
            javax.swing.SwingUtilities.invokeAndWait(controller::zoomOut);
            require(controller.state().fieldWidthDegrees() == 1.0, "zoom out returns to the"
                    + " ladder");
        } finally {
            javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
        }
        closerFieldsForJupiter();
        System.out.println("closer fields OK (zoom in at 1° offers 0.5° and then 0.25° where"
                + " Mercury stands on the page, at the 2026 greatest eastern elongation, and"
                + " where Jupiter stands, at the 2026-12-11 triple transit; at 0.25° Mercury's"
                + " true disc shows its lit and dark sides and Jupiter is drawn; a pan off"
                + " either keeps the field and offers nothing closer; zoom out returns to the"
                + " ladder)");
    }

    /** The bodies the application names for the closer fields (#544), as JUranometriaMain does. */
    private static final java.util.Set<String> CLOSER_FIELD_BODIES = java.util.Set.of(
            juranometria.solarchart.SolarSystemModule.MERCURY,
            juranometria.solarchart.SolarSystemModule.VENUS,
            juranometria.solarchart.SolarSystemModule.MARS,
            juranometria.jovianchart.JovianModule.JUPITER,
            juranometria.solarchart.SolarSystemModule.URANUS,
            juranometria.solarchart.SolarSystemModule.NEPTUNE);

    /** Jupiter's half of the closer-fields journey, at the Jovian sheet's moment. */
    private static void closerFieldsForJupiter() throws Exception {
        juranometria.solar.JovianSystemService jovianService =
                juranometria.solar.JovianSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                JOVIAN_SHEET_MOMENT);
        juranometria.chart.SkyPosition place =
                jovianService.observeJupiter(oslo).astrometricJ2000();
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        juranometria.ui.ChartViewController controller =
                new juranometria.ui.ChartViewController();
        juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            chart[0].setSize(900, 700);
            controller.onChange(chart[0]::setViewState);
            chart[0].setCloserFieldBodies(CLOSER_FIELD_BODIES);
            controller.offerCloserFields(chart[0]::offersCloserField);
            chart[0].onPageContentsChange(controller::closerOfferChanged);
            controller.recenter(place, 1.0);
            host[0] = new juranometria.ui.ChartModuleHost(chart[0],
                    new juranometria.chart.SelectionModel(), r -> { });
            juranometria.jovianchart.JovianModule jovian = host[0].attach(
                    new juranometria.jovianchart.JovianModule(() -> oslo, () -> jovianService,
                            () -> false));
            jovian.showing(true);
        });
        try {
            javax.swing.SwingUtilities.invokeAndWait(() -> { });
            require(controller.canZoomIn(), "at 1° with Jupiter on the page, the closer step"
                    + " is offered");
            javax.swing.SwingUtilities.invokeAndWait(controller::zoomIn);
            javax.swing.SwingUtilities.invokeAndWait(controller::zoomIn);
            require(controller.state().fieldWidthDegrees() == 0.25, "Jupiter's page reaches"
                    + " 0.25°");
            paintHeadless(chart[0]);
            require(chart[0].renderedBodies().stream().anyMatch(b ->
                            juranometria.jovianchart.JovianModule.JUPITER.equals(b.identity())),
                    "Jupiter is drawn at 0.25°: " + chart[0].renderedBodies());
            javax.swing.SwingUtilities.invokeAndWait(() -> controller.recenter(
                    new juranometria.chart.SkyPosition(place.raDegrees() + 1.0,
                            place.decDegrees())));
            require(controller.state().fieldWidthDegrees() == 0.25
                    && !controller.canZoomIn(), "a pan off Jupiter keeps the field and offers"
                    + " nothing closer");
        } finally {
            javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
        }
    }

    /**
     * Venus on the chart inside the packaged image (#514, the rulings on
     * #512 and #513): at the elongation the packaged Venus sample
     * restates, the production component with the Solar System module
     * attached draws Venus at 8° as the phased 6 px symbol, spoken as
     * one, and at the minimum field as its true disc; a click on the disc
     * selects Venus's occurrence; the layer is the same on paper.
     */
    private static void venusOnTheChartJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                VENUS_SAMPLE_INSTANT);
        juranometria.solar.VenusService.VenusObservation venus =
                (juranometria.solar.VenusService.VenusObservation)
                        solar.observe(juranometria.solar.SolarSystemService.Body.VENUS, oslo);
        for (double field : new double[] {8.0,
                juranometria.chart.ChartViewState.normalMinimumFieldDegrees()}) {
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
            juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
                chart[0].setSize(900, 700);
                chart[0].setViewState(new juranometria.chart.ChartViewState(
                        venus.astrometricJ2000(), field, 8.0, null, null));
                host[0] = new juranometria.ui.ChartModuleHost(chart[0], selection, r -> { });
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        host[0].workingSelection(), new juranometria.chart.SelectionMode());
                juranometria.solarchart.SolarSystemModule module =
                        juranometria.ui.solar.SunChartSession.begin(host[0], () -> oslo,
                                () -> solar, () -> false);
                module.venusShowing(true);
            });
            try {
                paintHeadless(chart[0]);
                java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                        chart[0].renderedBodies();
                require(drawn.size() == 1 && juranometria.solarchart.SolarSystemModule.VENUS
                        .equals(drawn.get(0).identity()), "the packaged chart drew Venus at "
                        + field + "°: " + drawn);
                juranometria.project.DrawnPage page =
                        juranometria.project.DrawnPage.of(chart[0].currentScene());
                juranometria.project.PixelPoint expected =
                        new juranometria.project.ViewportMapping(page).toPixel(
                                page.projection().project(venus.astrometricJ2000()).orElseThrow());
                juranometria.project.PixelPoint centre = drawn.get(0).centre();
                require(Math.hypot(centre.x() - expected.x(), centre.y() - expected.y()) < 0.01,
                        "at the service's J2000 place at " + field + "°");
                String said = chart[0].getAccessibleContext().getAccessibleDescription();
                boolean symbol = field > juranometria.chart.ChartViewState
                        .normalMinimumFieldDegrees();
                require(drawn.get(0).symbol() == symbol,
                        "the phased 6 px symbol at 8°, the true disc at the minimum field: "
                                + field + "° " + drawn.get(0).symbol());
                if (symbol) {
                    double width = drawn.get(0).disc().getBounds2D().getWidth();
                    require(Math.abs(width - juranometria.solarchart.SolarSystemModule
                            .VENUS_MINIMUM_MARK_PX) < 0.05, "the 6 px mark: " + width);
                    require(said.contains(" Venus (a cartographic symbol, not Venus's apparent"
                            + " diameter)."), "spoken as a symbol: " + said);
                } else {
                    require(said.contains(" Venus.") || said.endsWith(" Venus."),
                            "spoken as Venus: " + said);
                    clickOn(chart[0], centre);
                    require(selection.selection() instanceof juranometria.chart.Selection
                            .Occurrence chosen
                            && juranometria.solarchart.SolarSystemModule.VENUS.equals(
                                    chosen.identity())
                            && VENUS_SAMPLE_INSTANT.equals(chosen.instant()),
                            "a click on Venus's disc is Venus's occurrence (#513): "
                                    + selection.selection());
                }
            } finally {
                javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
            }
        }
        System.out.println("venus on the chart OK (the packaged component draws Venus"
                + " where the service puts it at the 2026 greatest eastern elongation -"
                + " the phased 6 px symbol at 8°, spoken as one; the true disc at the"
                + " minimum field - and a click on the disc selects Venus's occurrence)");
    }

    /**
     * The Moon on the chart inside the packaged image (issue #416): the
     * production component draws the Moon at true scale where the
     * service puts it, lit on the side the table's χ states through the
     * page's own north and east, named and spoken; a click on the disc
     * is the empty sky there.
     */
    private static void moonOnTheChartJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(
                59.913, 10.752, MOON_FIRST_QUARTER);
        juranometria.solar.SolarSystemService.MoonObservation moon =
                (juranometria.solar.SolarSystemService.MoonObservation)
                        solar.observe(juranometria.solar.SolarSystemService.Body.MOON, oslo);
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(),
                    juranometria.ui.language.PageText.in(
                            juranometria.ui.language.InterfaceText.forLanguage("en")));
            chart[0].setSize(900, 700);
            chart[0].setViewState(new juranometria.chart.ChartViewState(
                    moon.astrometricJ2000(), 3.0, 8.0, null, null));
            juranometria.ui.SelectInteraction.install(chart[0], selection,
                    new juranometria.chart.WorkingSelection(),
                    new juranometria.chart.SelectionMode());
            juranometria.solarchart.SolarSystemModule module =
                    new juranometria.solarchart.SolarSystemModule(() -> oslo,
                            () -> solar, () -> false);
            module.moonShowing(true);
            chart[0].overlays().offer(juranometria.solarchart.SolarSystemModule.ID,
                    module::contributedGeometry);
        });
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                900, 700, java.awt.image.BufferedImage.TYPE_INT_RGB);
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            java.awt.Graphics2D g = image.createGraphics();
            try {
                chart[0].paint(g);
            } finally {
                g.dispose();
            }
        });
        java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                chart[0].renderedBodies();
        require(drawn.size() == 1 && "moon".equals(drawn.get(0).identity()),
                "the packaged chart drew the Moon: " + drawn);
        juranometria.project.DrawnPage page =
                juranometria.project.DrawnPage.of(chart[0].currentScene());
        juranometria.project.PixelPoint expected =
                new juranometria.project.ViewportMapping(page).toPixel(
                        page.projection().project(moon.astrometricJ2000()).orElseThrow());
        juranometria.project.PixelPoint centre = drawn.get(0).centre();
        double off = Math.hypot(centre.x() - expected.x(), centre.y() - expected.y());
        double r = drawn.get(0).disc().getBounds2D().getWidth() / 2.0;
        double arcsecondsPerPixel = 3.0 * 3600.0 / 900.0;
        double trueRadius = moon.angularDiameterArcseconds() / 2.0 / arcsecondsPerPixel;
        require(off < 0.01 && Math.abs(r - trueRadius) < 0.02 * trueRadius,
                "at the projected position, at true scale: " + off + " px off,"
                        + " radius " + r + " px against " + trueRadius);
        // The lit side where the table's χ says, through the page's own basis.
        juranometria.project.PageBasis basis =
                juranometria.project.PageBasis.at(page, moon.astrometricJ2000()).orElseThrow();
        double[] towards = basis.direction(moon.brightLimbAngleDegrees());
        int litX = (int) Math.round(centre.x() + 0.6 * r * towards[0]) + chart[0].pageOffsetX();
        int litY = (int) Math.round(centre.y() + 0.6 * r * towards[1]) + chart[0].pageOffsetY();
        int darkX = (int) Math.round(centre.x() - 0.6 * r * towards[0]) + chart[0].pageOffsetX();
        int darkY = (int) Math.round(centre.y() - 0.6 * r * towards[1]) + chart[0].pageOffsetY();
        int litRed = new java.awt.Color(image.getRGB(litX, litY)).getRed();
        int darkRed = new java.awt.Color(image.getRGB(darkX, darkY)).getRed();
        require(litRed > 200 && darkRed < 120,
                "the bright limb faces χ = " + moon.brightLimbAngleDegrees()
                        + "°: lit " + litRed + ", dark " + darkRed);
        require("Moon".equals(drawn.get(0).name()) && drawn.get(0).box() != null,
                "named in the page's language beside the disc");
        require(chart[0].getAccessibleContext().getAccessibleDescription().endsWith(" Moon."),
                "and spoken: " + chart[0].getAccessibleContext().getAccessibleDescription());
        int cx = (int) Math.round(centre.x()) + chart[0].pageOffsetX();
        int cy = (int) Math.round(centre.y()) + chart[0].pageOffsetY();
        for (int id : new int[] {java.awt.event.MouseEvent.MOUSE_PRESSED,
                java.awt.event.MouseEvent.MOUSE_RELEASED,
                java.awt.event.MouseEvent.MOUSE_CLICKED}) {
            javax.swing.SwingUtilities.invokeAndWait(() -> chart[0].dispatchEvent(
                    new java.awt.event.MouseEvent(chart[0], id,
                            System.nanoTime() / 1_000_000, 0, cx, cy, 1, false,
                            java.awt.event.MouseEvent.BUTTON1)));
        }
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        require(selection.selection() instanceof juranometria.chart.Selection.Occurrence pointed
                        && juranometria.solarchart.SolarSystemModule.MOON.equals(pointed.identity())
                        && selection.candidates().isEmpty(),
                "a click on the Moon's disc is the Moon's occurrence, nothing behind it"
                        + " offered (#513): " + selection.selection());
        System.out.println("moon on the chart OK (the packaged component draws"
                + " the first-quarter Moon at true scale where the service puts it,"
                + " lit towards the table's bright limb, names it, speaks it, and a"
                + " click on the disc selects the Moon's occurrence and nothing behind it)");
    }

    /**
     * The Jovian sheet's moment and measured field (#486), restated from
     * {@code juranometria.tool.JupiterOnTheChartStudyMain} because the
     * packaged journeys do not reach into the study tools;
     * {@code PackagedJovianSheetTest} holds them equal to the study's.
     */
    static final java.time.Instant JOVIAN_SHEET_MOMENT =
            java.time.Instant.parse("2026-12-11T22:45:00Z");
    static final double JOVIAN_SHEET_FIELD = 1.0;

    /**
     * The Jovian sheet inside the packaged image (issue #486): at the triple
     * transit and the sheet's measured field, the application's own A4 export
     * is pixel for pixel the inspected recording of the same layers, and the
     * screen at the sheet's size and the paper agree on Jupiter's centre,
     * figure and pole, every moon's position and state, and every name.
     */
    private static void jovianSheetJourney() throws Exception {
        juranometria.solar.JovianSystemService jovian =
                juranometria.solar.JovianSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.913, 10.752,
                JOVIAN_SHEET_MOMENT);
        double field = JOVIAN_SHEET_FIELD;
        juranometria.sheet.PaperSize paper = juranometria.sheet.PaperSize.A4;
        ChartViewController navigation = new ChartViewController();
        navigation.recenter(jovian.observeJupiter(oslo).astrometricJ2000(), field);
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            chart[0].setSize(paper.chartWideUnits(), paper.chartHighUnits());
            chart[0].setViewState(navigation.state());
            juranometria.jovianchart.JovianModule module =
                    new juranometria.jovianchart.JovianModule(() -> oslo, () -> jovian,
                            () -> false);
            module.showing(true);
            chart[0].overlays().offer(juranometria.jovianchart.JovianModule.ID,
                    module::contributedGeometry);
        });
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        java.awt.image.BufferedImage screen = new java.awt.image.BufferedImage(
                paper.chartWideUnits(), paper.chartHighUnits(),
                java.awt.image.BufferedImage.TYPE_INT_RGB);
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            java.awt.Graphics2D g = screen.createGraphics();
            try {
                chart[0].paint(g);
            } finally {
                g.dispose();
            }
        });
        java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> onScreen =
                chart[0].renderedBodies();

        java.nio.file.Path folder = java.nio.file.Files.createTempDirectory(
                "juranometria-jovian-sheet");
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-jovian-sheet-" + System.nanoTime());
        java.awt.image.BufferedImage exported;
        try {
            ExportSheet.Outcome outcome = ExportSheetSession.exportTo(
                    folder.resolve("jovian").toFile(),
                    new ExportSheet.Request(juranometria.sheet.SheetFormat.PNG, paper, 300,
                            false),
                    navigation, chart[0],
                    new ChartOptionsController(ChartOptionsStore.forNode(scratch)),
                    new juranometria.chart.WorkingSelection(), file -> true,
                    juranometria.ui.language.InterfaceText.forLanguage("en"));
            require(outcome instanceof ExportSheet.Outcome.Written,
                    "the Jovian sheet is written: " + outcome);
            exported = javax.imageio.ImageIO.read(folder.resolve("jovian.png").toFile());
        } finally {
            scratch.removeNode();
            try (var files = java.nio.file.Files.list(folder)) {
                for (java.nio.file.Path file : files.toList()) {
                    java.nio.file.Files.delete(file);
                }
            }
            java.nio.file.Files.delete(folder);
        }

        java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> onPaper =
                new java.util.ArrayList<>();
        juranometria.sheet.SheetRecording inspected = juranometria.sheet.ChartSheet.record(
                chart[0].assembler()::assemble, navigation.state(), chart[0].chartOptions(),
                juranometria.ui.SheetInk.reference(chart[0], java.util.Set.of()),
                (g, scene, reserved) -> {
                    juranometria.project.DrawnPage page =
                            juranometria.project.DrawnPage.of(scene);
                    var offered = chart[0].overlays().collect();
                    onPaper.addAll(juranometria.ui.ReferenceInk.paintBodies(g, page, offered,
                            juranometria.render.ChartPalette.WHITE_PAPER, ENGLISH_PAGE, reserved,
                            juranometria.ui.ReferenceInk.referenceBoxes(page, offered,
                                    ENGLISH_PAGE, reserved, structure -> false)));
                },
                juranometria.render.ChartRenderer.ReferenceLayer.NONE, paper, ENGLISH_PAGE,
                java.util.Set.of());
        java.awt.image.BufferedImage expected = javax.imageio.ImageIO.read(
                new java.io.ByteArrayInputStream(
                        juranometria.sheet.PngSheetWriter.write(inspected, 300)));
        require(exported.getWidth() == expected.getWidth()
                        && exported.getHeight() == expected.getHeight(),
                "the exported Jovian sheet is the inspected sheet's size");
        long differing = 0;
        for (int y = 0; y < expected.getHeight(); y++) {
            for (int x = 0; x < expected.getWidth(); x++) {
                if (exported.getRGB(x, y) != expected.getRGB(x, y)) {
                    differing++;
                }
            }
        }
        require(differing == 0, "the export is the inspected recording, pixel for pixel: "
                + differing + " differ");

        // Screen and paper: the same Jupiter, the same moons, the same names.
        require(onScreen.size() == onPaper.size() && !onScreen.isEmpty(),
                "the same bodies on screen and paper: " + onScreen.size() + " and "
                        + onPaper.size());
        int inFront = 0;
        for (int i = 0; i < onScreen.size(); i++) {
            juranometria.ui.ReferenceInk.BodyPlacement a = onScreen.get(i);
            juranometria.ui.ReferenceInk.BodyPlacement b = onPaper.get(i);
            require(a.identity().equals(b.identity())
                            && Math.abs(a.centre().x() - b.centre().x()) < 1e-9
                            && Math.abs(a.centre().y() - b.centre().y()) < 1e-9
                            && a.disc().getBounds2D().equals(b.disc().getBounds2D())
                            && a.symbol() == b.symbol()
                            && java.util.Objects.equals(a.state(), b.state())
                            && java.util.Objects.equals(a.name(), b.name())
                            && java.util.Objects.equals(a.box(), b.box()),
                    "screen and paper agree on " + a.identity() + ": " + a + " / " + b);
            inFront += "jovian.inFront".equals(b.state()) ? 1 : 0;
        }
        require(juranometria.jovianchart.JovianModule.JUPITER.equals(onPaper.get(0).identity())
                        && !onPaper.get(0).symbol(),
                "Jupiter's true disc on the sheet: " + onPaper.get(0));
        require(inFront == 3, "the three in front of Jupiter on paper: " + inFront);
        System.out.println("jovian sheet OK (the application's A4 export at the triple transit"
                + " and the measured " + field + "° field is the inspected recording pixel"
                + " for pixel; screen and paper draw the same Jupiter disc and figure and"
                + " the same " + (onPaper.size() - 1) + " moons, three in front, at the same"
                + " places with the same states and names)");
    }

    /**
     * The four Galilean moons inside the packaged image (issue #485, ruled
     * on #482): at the 22:45 triple transit of 11 December 2026 and the
     * normal minimum field, every moon not behind Jupiter is drawn at its
     * own J2000 place - the three in front over Jupiter's disc, never a
     * lone Jupiter mark - each spoken with its state and as a symbol; at a
     * 36° field none is distinguishable from Jupiter's mark and none is
     * drawn, while Jupiter stays.
     */
    /**
     * The seven Saturnian moons on the packaged chart (#579, ruling 3 on
     * #578): at the normal minimum field every moon not behind Saturn is
     * drawn at its own J2000 place as a 3 px symbol with its state, no
     * click is consumed by a moon and none is selectable; at 36° none can
     * be told apart from the figure and none is drawn.
     */
    private static void saturnMoonsOnTheChartJourney() throws Exception {
        juranometria.solar.SaturnSystemService saturnService =
                juranometria.solar.SaturnSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                SATURN_CARD_INSTANT);
        juranometria.solar.SaturnSystemService.Configuration c = saturnService.observeMoons(oslo);
        int[] moonsDrawn = new int[2];
        int notBehind = 0;
        for (juranometria.solar.SaturnSystemService.MoonPlace m : c.moons()) {
            notBehind += m.discRelation()
                    == juranometria.solar.SaturnSystemService.DiscRelation.BEHIND ? 0 : 1;
        }
        double[] fields = {juranometria.chart.ChartViewState.normalMinimumFieldDegrees(), 36.0};
        String spoken = null;
        for (int f = 0; f < fields.length; f++) {
            double field = fields[f];
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(),
                        juranometria.ui.language.PageText.in(
                                juranometria.ui.language.InterfaceText.forLanguage("en")));
                chart[0].setSize(900, 700);
                chart[0].setViewState(new juranometria.chart.ChartViewState(
                        c.saturn().astrometricJ2000(), field, 8.0, null, null));
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        new juranometria.chart.WorkingSelection(),
                        new juranometria.chart.SelectionMode());
                juranometria.saturnchart.SaturnModule module =
                        new juranometria.saturnchart.SaturnModule(() -> oslo,
                                () -> saturnService, () -> false);
                module.showing(true);
                chart[0].overlays().offer(juranometria.saturnchart.SaturnModule.ID,
                        module::contributedGeometry);
            });
            javax.swing.SwingUtilities.invokeAndWait(() -> { });
            java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                    900, 700, java.awt.image.BufferedImage.TYPE_INT_RGB);
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                java.awt.Graphics2D g = image.createGraphics();
                try {
                    chart[0].paint(g);
                } finally {
                    g.dispose();
                }
            });
            java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                    chart[0].renderedBodies();
            require(!drawn.isEmpty() && juranometria.saturnchart.SaturnModule.SATURN.equals(
                    drawn.get(0).identity()), "Saturn is drawn first at " + field + "°");
            juranometria.project.DrawnPage page =
                    juranometria.project.DrawnPage.of(chart[0].currentScene());
            juranometria.project.ViewportMapping mapping =
                    new juranometria.project.ViewportMapping(page);
            for (juranometria.ui.ReferenceInk.BodyPlacement p : drawn.subList(1, drawn.size())) {
                moonsDrawn[f]++;
                juranometria.solar.SaturnSystemService.MoonPlace m = null;
                for (juranometria.solar.SaturnSystemService.MoonPlace each : c.moons()) {
                    if (juranometria.saturnchart.SaturnModule.identityOf(each.moon())
                            .equals(p.identity())) {
                        m = each;
                    }
                }
                require(m != null && m.discRelation()
                                != juranometria.solar.SaturnSystemService.DiscRelation.BEHIND,
                        "a drawn moon is a moon not behind Saturn: " + p.identity());
                juranometria.project.PixelPoint expected = mapping.toPixel(
                        page.projection().project(m.astrometricJ2000()).orElseThrow());
                require(Math.hypot(p.centre().x() - expected.x(), p.centre().y() - expected.y())
                        < 0.01, p.identity() + " at its own J2000 place");
                require(p.symbol(), p.identity() + " is a symbol");
                require(!p.selectable(), p.identity() + " is not selectable (ruling 5)");
                java.util.Optional<juranometria.ui.ReferenceInk.BodyPlacement> under =
                        chart[0].selectableBodyAt(p.centre().x(), p.centre().y());
                require(under.isEmpty() || !under.get().identity().equals(p.identity()),
                        "a click on " + p.identity() + " never selects the moon");
            }
            if (f == 0) {
                spoken = chart[0].getAccessibleContext().getAccessibleDescription();
            }
        }
        require(moonsDrawn[0] == notBehind, "at the normal minimum field every moon not behind"
                + " Saturn is drawn: " + moonsDrawn[0] + " of " + notBehind);
        require(moonsDrawn[1] == 0, "at 36° no moon can be told apart from the figure: "
                + moonsDrawn[1]);
        boolean namedOne = false;
        for (juranometria.solar.SaturnSystemService.MoonPlace m : c.moons()) {
            if (m.discRelation() == juranometria.solar.SaturnSystemService.DiscRelation.BEHIND) {
                continue;
            }
            String name = juranometria.saturnchart.SaturnModule.nameOf(m.moon());
            namedOne |= spoken.contains(" " + name + " (a cartographic symbol, not " + name
                    + "'s apparent diameter).") || spoken.contains(" " + name + ", ");
        }
        require(namedOne, "a drawn moon is spoken with the symbol note: " + spoken);
        System.out.println("saturn moons on the chart OK (the packaged component draws the"
                + " seven ruled moons with Saturn at the card instant: at the normal minimum"
                + " field " + moonsDrawn[0] + " of " + notBehind + " moons not behind Saturn,"
                + " each a 3 px symbol at its own J2000 place with its state, none selectable,"
                + " no click consumed by a moon; at 36° none is told apart from the figure)");
    }

    private static void jovianMoonsOnTheChartJourney() throws Exception {
        juranometria.solar.JovianSystemService jovian =
                juranometria.solar.JovianSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.913, 10.752,
                java.time.Instant.parse("2026-12-11T22:45:00Z"));
        juranometria.solar.JovianSystemService.Configuration c = jovian.observeMoons(oslo);
        int[] moonsDrawn = new int[2];
        String spoken = null;
        double[] fields = {juranometria.chart.ChartViewState.normalMinimumFieldDegrees(), 36.0};
        for (int f = 0; f < fields.length; f++) {
            double field = fields[f];
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(),
                        juranometria.ui.language.PageText.in(
                                juranometria.ui.language.InterfaceText.forLanguage("en")));
                chart[0].setSize(900, 700);
                chart[0].setViewState(new juranometria.chart.ChartViewState(
                        c.jupiter().astrometricJ2000(), field, 8.0, null, null));
                juranometria.jovianchart.JovianModule module =
                        new juranometria.jovianchart.JovianModule(() -> oslo, () -> jovian,
                                () -> false);
                module.showing(true);
                chart[0].overlays().offer(juranometria.jovianchart.JovianModule.ID,
                        module::contributedGeometry);
            });
            javax.swing.SwingUtilities.invokeAndWait(() -> { });
            java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                    900, 700, java.awt.image.BufferedImage.TYPE_INT_RGB);
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                java.awt.Graphics2D g = image.createGraphics();
                try {
                    chart[0].paint(g);
                } finally {
                    g.dispose();
                }
            });
            java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                    chart[0].renderedBodies();
            require(!drawn.isEmpty() && juranometria.jovianchart.JovianModule.JUPITER.equals(
                    drawn.get(0).identity()), "Jupiter is drawn at " + field + "°");
            juranometria.project.DrawnPage page =
                    juranometria.project.DrawnPage.of(chart[0].currentScene());
            juranometria.project.ViewportMapping mapping =
                    new juranometria.project.ViewportMapping(page);
            int inFront = 0;
            for (juranometria.ui.ReferenceInk.BodyPlacement p : drawn.subList(1, drawn.size())) {
                moonsDrawn[f]++;
                juranometria.solar.JovianSystemService.MoonPlace m = null;
                for (juranometria.solar.JovianSystemService.MoonPlace each : c.moons()) {
                    if (juranometria.jovianchart.JovianModule.identityOf(each.moon())
                            .equals(p.identity())) {
                        m = each;
                    }
                }
                require(m != null && m.discRelation()
                                != juranometria.solar.JovianSystemService.DiscRelation.BEHIND,
                        "a drawn moon is a moon not behind Jupiter: " + p.identity());
                juranometria.project.PixelPoint expected = mapping.toPixel(
                        page.projection().project(m.astrometricJ2000()).orElseThrow());
                require(Math.hypot(p.centre().x() - expected.x(), p.centre().y() - expected.y())
                        < 0.01, p.identity() + " at its own J2000 place");
                require(p.symbol(), p.identity() + " is a symbol");
                inFront += "jovian.inFront".equals(p.state()) ? 1 : 0;
            }
            if (f == 0) {
                require(inFront == 3, "the triple transit keeps its three marks in front: "
                        + inFront);
                spoken = chart[0].getAccessibleContext().getAccessibleDescription();
                require(spoken.contains(" Io, in front of Jupiter (a cartographic symbol, not"
                        + " Io's apparent diameter)."), "spoken with its state: " + spoken);
            }
        }
        require(moonsDrawn[1] == 0, "at 36° no moon is distinguishable, and none is drawn: "
                + moonsDrawn[1]);
        System.out.println("jovian moons on the chart OK (the packaged component draws"
                + " " + moonsDrawn[0] + " Galilean moons at the 22:45 triple transit at the normal"
                + " minimum field, each at its own J2000 place, the three in front over"
                + " Jupiter's disc and spoken as in front of it; at 36° none is drawn)");
    }

    /**
     * Jupiter on the chart inside the packaged image (issue #484, ruled
     * on #482): the Jovian module over the packaged Jovian pack draws
     * Jupiter where the service puts it - at 8° as the 6 px cartographic
     * symbol, spoken as one and passing a click through; at the normal
     * minimum field as its true disc, spoken as Jupiter, a click on it the
     * empty sky - and Centre on chart in Jupiter's Controller group turns
     * the module's own switch on and centres there at that field.
     */
    /**
     * Saturn on the chart in the packaged image (issue #579, the owner's
     * rulings on #578): at 8° a 6 px cartographic symbol, spoken as one,
     * that hides nothing; at the normal minimum field its true figure -
     * globe and rings - spoken as Saturn, a click on it selecting nothing
     * behind it; Centre on chart from Saturn's Controller group turning
     * the switch on and centring there.
     */
    private static void saturnOnTheChartJourney() throws Exception {
        juranometria.solar.SaturnSystemService saturnService =
                juranometria.solar.SaturnSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                SATURN_CARD_INSTANT);
        juranometria.solar.SaturnSystemService.SaturnObservation saturn =
                saturnService.observeSaturn(oslo);
        for (double field : new double[] {8.0,
                juranometria.chart.ChartViewState.normalMinimumFieldDegrees()}) {
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
            juranometria.saturnchart.SaturnModule[] module =
                    new juranometria.saturnchart.SaturnModule[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(),
                        juranometria.ui.language.PageText.in(
                                juranometria.ui.language.InterfaceText.forLanguage("en")));
                chart[0].setSize(900, 700);
                chart[0].setViewState(new juranometria.chart.ChartViewState(
                        saturn.astrometricJ2000(), field, 8.0, null, null));
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        new juranometria.chart.WorkingSelection(),
                        new juranometria.chart.SelectionMode());
                module[0] = new juranometria.saturnchart.SaturnModule(() -> oslo,
                        () -> saturnService, () -> false);
                module[0].showing(true);
                chart[0].overlays().offer(juranometria.saturnchart.SaturnModule.ID,
                        module[0]::contributedGeometry);
            });
            javax.swing.SwingUtilities.invokeAndWait(() -> { });
            java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                    900, 700, java.awt.image.BufferedImage.TYPE_INT_RGB);
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                java.awt.Graphics2D g = image.createGraphics();
                try {
                    chart[0].paint(g);
                } finally {
                    g.dispose();
                }
            });
            java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                    chart[0].renderedBodies();
            require(!drawn.isEmpty() && juranometria.saturnchart.SaturnModule.SATURN.equals(
                            drawn.get(0).identity()),
                    "the packaged chart drew Saturn first at " + field + "°: " + drawn);
            juranometria.project.DrawnPage page =
                    juranometria.project.DrawnPage.of(chart[0].currentScene());
            juranometria.project.PixelPoint expected =
                    new juranometria.project.ViewportMapping(page).toPixel(
                            page.projection().project(saturn.astrometricJ2000()).orElseThrow());
            juranometria.project.PixelPoint centre = drawn.get(0).centre();
            require(Math.hypot(centre.x() - expected.x(), centre.y() - expected.y()) < 0.01,
                    "at the service's J2000 place at " + field + "°");
            String said = chart[0].getAccessibleContext().getAccessibleDescription();
            boolean symbol = field > juranometria.chart.ChartViewState.normalMinimumFieldDegrees();
            require(drawn.get(0).symbol() == symbol,
                    "a symbol at 8°, the true figure at the minimum field: " + field + "° "
                            + drawn.get(0).symbol());
            if (symbol) {
                double width = drawn.get(0).disc().getBounds2D().getWidth();
                require(Math.abs(width - juranometria.saturnchart.SaturnModule.MINIMUM_MARK_PX) < 0.05,
                        "the 6 px minimum: " + width);
                require(said.contains(" Saturn (a cartographic symbol, not Saturn's apparent"
                        + " diameter)."), "spoken as a symbol: " + said);
                require(chart[0].bodyAt(centre.x(), centre.y()).isEmpty(),
                        "a click through the symbol is not consumed");
            } else {
                double width = drawn.get(0).disc().getBounds2D().getWidth();
                require(width > 8.0 && width < 13.0,
                        "the rings 8.5-11.7 px across at 1° (the #578 study): " + width);
                require(said.contains(" Saturn. ") || said.endsWith(" Saturn."),
                        "spoken as Saturn: " + said);
                int cx = (int) Math.round(centre.x()) + chart[0].pageOffsetX();
                int cy = (int) Math.round(centre.y()) + chart[0].pageOffsetY();
                for (int id : new int[] {java.awt.event.MouseEvent.MOUSE_PRESSED,
                        java.awt.event.MouseEvent.MOUSE_RELEASED,
                        java.awt.event.MouseEvent.MOUSE_CLICKED}) {
                    javax.swing.SwingUtilities.invokeAndWait(() -> chart[0].dispatchEvent(
                            new java.awt.event.MouseEvent(chart[0], id,
                                    System.nanoTime() / 1_000_000, 0, cx, cy, 1, false,
                                    java.awt.event.MouseEvent.BUTTON1)));
                }
                javax.swing.SwingUtilities.invokeAndWait(() -> { });
                require(selection.selection() instanceof juranometria.chart.Selection.Occurrence o
                                && juranometria.saturnchart.SaturnModule.SATURN.equals(o.identity())
                                && selection.candidates().isEmpty(),
                        "a click on Saturn's figure is Saturn's occurrence, nothing behind it"
                                + " offered (#513): " + selection.selection());
            }
        }
        // Centre on chart from Saturn's Controller group: the module's own
        // switch turns on, and the chart is sent to Saturn at the minimum.
        juranometria.saturnchart.SaturnModule module =
                new juranometria.saturnchart.SaturnModule(() -> oslo, () -> saturnService, () -> false);
        java.util.prefs.Preferences scratch = java.util.prefs.Preferences.userRoot()
                .node("juranometria-packaged-saturn-chart-" + System.nanoTime());
        try {
            juranometria.ui.solar.BodyOnChart layer =
                    juranometria.ui.solar.SaturnChartSession.switchOf(module,
                            juranometria.ui.solar.SaturnChartStore.forNode(scratch));
            juranometria.chart.SkyPosition[] sent = new juranometria.chart.SkyPosition[1];
            double[] field = new double[1];
            juranometria.ui.solar.CentreOnChart action = new juranometria.ui.solar.CentreOnChart(
                    new juranometria.ui.solar.CentreOnChart.Chart() {
                        @Override
                        public void centre(juranometria.chart.SkyPosition at, double width) {
                            sent[0] = at;
                            field[0] = width;
                        }

                        @Override
                        public void bringForward() {
                        }

                        @Override
                        public double normalMinimumFieldDegrees() {
                            return juranometria.chart.ChartViewState.normalMinimumFieldDegrees();
                        }
                    });
            juranometria.ui.solar.SaturnTableSession session =
                    new juranometria.ui.solar.SaturnTableSession(() -> oslo, () -> saturnService);
            javax.swing.JButton[] button = new javax.swing.JButton[1];
            juranometria.ui.solar.SaturnTableControls[] controls =
                    new juranometria.ui.solar.SaturnTableControls[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                controls[0] = new juranometria.ui.solar.SaturnTableControls(session,
                        juranometria.ui.language.InterfaceText.forLanguage("en"), false,
                        layer, action, layer);
                button[0] = controls[0].centreOnChart;
            });
            require(button[0] != null && !module.showing(), "the button, the switch off");
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                Object pressed = button[0].getInputMap(javax.swing.JComponent.WHEN_FOCUSED)
                        .get(javax.swing.KeyStroke.getKeyStroke("SPACE"));
                Object released = button[0].getInputMap(javax.swing.JComponent.WHEN_FOCUSED)
                        .get(javax.swing.KeyStroke.getKeyStroke("released SPACE"));
                button[0].getActionMap().get(pressed).actionPerformed(
                        new java.awt.event.ActionEvent(button[0], 0, "SPACE"));
                button[0].getActionMap().get(released).actionPerformed(
                        new java.awt.event.ActionEvent(button[0], 0, "SPACE"));
            });
            require(module.showing(), "Centre on chart turned Saturn's switch on");
            require(saturn.astrometricJ2000().equals(sent[0])
                            && field[0] == juranometria.chart.ChartViewState
                                    .normalMinimumFieldDegrees(),
                    "and centred on Saturn's J2000 place at the minimum field: " + sent[0]
                            + " " + field[0]);
            javax.swing.SwingUtilities.invokeAndWait(() -> controls[0].release());
        } finally {
            scratch.removeNode();
        }
        System.out.println("saturn on the chart OK (the packaged component draws Saturn"
                + " where the Saturn pack puts it: at 8° a 6 px cartographic symbol, spoken"
                + " as one, that hides nothing; at the normal minimum field its true figure"
                + " of globe and rings, spoken as Saturn, a click on it selecting nothing"
                + " behind it; Centre on chart turns the switch on and centres there)");
    }

    private static void jupiterOnTheChartJourney() throws Exception {
        juranometria.solar.JovianSystemService jovian =
                juranometria.solar.JovianSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.913, 10.752,
                java.time.Instant.parse("2026-12-11T22:45:00Z"));
        juranometria.solar.JovianSystemService.JupiterObservation jupiter =
                jovian.observeJupiter(oslo);
        String symbolSaid = null;
        for (double field : new double[] {8.0,
                juranometria.chart.ChartViewState.normalMinimumFieldDegrees()}) {
            juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
            juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
            juranometria.jovianchart.JovianModule[] module =
                    new juranometria.jovianchart.JovianModule[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(),
                        juranometria.ui.language.PageText.in(
                                juranometria.ui.language.InterfaceText.forLanguage("en")));
                chart[0].setSize(900, 700);
                chart[0].setViewState(new juranometria.chart.ChartViewState(
                        jupiter.astrometricJ2000(), field, 8.0, null, null));
                juranometria.ui.SelectInteraction.install(chart[0], selection,
                        new juranometria.chart.WorkingSelection(),
                        new juranometria.chart.SelectionMode());
                module[0] = new juranometria.jovianchart.JovianModule(() -> oslo,
                        () -> jovian, () -> false);
                module[0].showing(true);
                chart[0].overlays().offer(juranometria.jovianchart.JovianModule.ID,
                        module[0]::contributedGeometry);
            });
            javax.swing.SwingUtilities.invokeAndWait(() -> { });
            java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                    900, 700, java.awt.image.BufferedImage.TYPE_INT_RGB);
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                java.awt.Graphics2D g = image.createGraphics();
                try {
                    chart[0].paint(g);
                } finally {
                    g.dispose();
                }
            });
            java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                    chart[0].renderedBodies();
            // Jupiter first; its moons (#485), each decided on its own, after it.
            require(!drawn.isEmpty() && juranometria.jovianchart.JovianModule.JUPITER.equals(
                            drawn.get(0).identity()),
                    "the packaged chart drew Jupiter at " + field + "°: " + drawn);
            juranometria.project.DrawnPage page =
                    juranometria.project.DrawnPage.of(chart[0].currentScene());
            juranometria.project.PixelPoint expected =
                    new juranometria.project.ViewportMapping(page).toPixel(
                            page.projection().project(jupiter.astrometricJ2000()).orElseThrow());
            juranometria.project.PixelPoint centre = drawn.get(0).centre();
            require(Math.hypot(centre.x() - expected.x(), centre.y() - expected.y()) < 0.01,
                    "at the service's J2000 place at " + field + "°");
            String said = chart[0].getAccessibleContext().getAccessibleDescription();
            boolean symbol = field > juranometria.chart.ChartViewState.normalMinimumFieldDegrees();
            require(drawn.get(0).symbol() == symbol,
                    "a symbol at 8°, the true disc at the minimum field: " + field + "° "
                            + drawn.get(0).symbol());
            if (symbol) {
                double width = drawn.get(0).disc().getBounds2D().getWidth();
                require(Math.abs(width - juranometria.jovianchart.JovianModule.MINIMUM_MARK_PX) < 0.05,
                        "the 6 px minimum: " + width);
                require(said.contains(" Jupiter (a cartographic symbol, not Jupiter's apparent"
                        + " diameter)."), "spoken as a symbol: " + said);
                require(chart[0].bodyAt(centre.x(), centre.y()).isEmpty(),
                        "a click through the symbol is not consumed");
                symbolSaid = said;
            } else {
                require(said.contains(" Jupiter. ") || said.endsWith(" Jupiter."),
                        "spoken as Jupiter: " + said);
                int cx = (int) Math.round(centre.x()) + chart[0].pageOffsetX();
                int cy = (int) Math.round(centre.y()) + chart[0].pageOffsetY();
                for (int id : new int[] {java.awt.event.MouseEvent.MOUSE_PRESSED,
                        java.awt.event.MouseEvent.MOUSE_RELEASED,
                        java.awt.event.MouseEvent.MOUSE_CLICKED}) {
                    javax.swing.SwingUtilities.invokeAndWait(() -> chart[0].dispatchEvent(
                            new java.awt.event.MouseEvent(chart[0], id,
                                    System.nanoTime() / 1_000_000, 0, cx, cy, 1, false,
                                    java.awt.event.MouseEvent.BUTTON1)));
                }
                javax.swing.SwingUtilities.invokeAndWait(() -> { });
                require(selection.selection() instanceof juranometria.chart.Selection.Occurrence j
                                && juranometria.jovianchart.JovianModule.JUPITER.equals(j.identity())
                                && selection.candidates().isEmpty(),
                        "a click on Jupiter's disc is Jupiter's occurrence, nothing behind it"
                                + " offered (#513): " + selection.selection());
            }
        }
        // Centre on chart from Jupiter's Controller group: the module's own
        // switch turns on, and the chart is sent to Jupiter at the minimum.
        juranometria.jovianchart.JovianModule module =
                new juranometria.jovianchart.JovianModule(() -> oslo, () -> jovian, () -> false);
        java.util.prefs.Preferences scratch = java.util.prefs.Preferences.userRoot()
                .node("juranometria-packaged-jupiter-" + System.nanoTime());
        try {
            juranometria.ui.solar.BodyOnChart layer =
                    juranometria.ui.solar.JovianChartSession.switchOf(module,
                            juranometria.ui.solar.JovianChartStore.forNode(scratch));
            juranometria.chart.SkyPosition[] sent = new juranometria.chart.SkyPosition[1];
            double[] field = new double[1];
            juranometria.ui.solar.CentreOnChart action = new juranometria.ui.solar.CentreOnChart(
                    new juranometria.ui.solar.CentreOnChart.Chart() {
                        @Override
                        public void centre(juranometria.chart.SkyPosition at, double width) {
                            sent[0] = at;
                            field[0] = width;
                        }

                        @Override
                        public void bringForward() {
                        }

                        @Override
                        public double normalMinimumFieldDegrees() {
                            return juranometria.chart.ChartViewState.normalMinimumFieldDegrees();
                        }
                    });
            juranometria.ui.solar.JovianTableSession session =
                    new juranometria.ui.solar.JovianTableSession(() -> oslo, () -> jovian);
            javax.swing.JButton[] button = new javax.swing.JButton[1];
            juranometria.ui.solar.JovianTableControls[] controls =
                    new juranometria.ui.solar.JovianTableControls[1];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                controls[0] = new juranometria.ui.solar.JovianTableControls(session,
                        juranometria.ui.language.InterfaceText.forLanguage("en"), false,
                        layer, action, layer);
                button[0] = controls[0].centreOnChart;
            });
            require(button[0] != null && !module.showing(), "the button, the switch off");
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                Object pressed = button[0].getInputMap(javax.swing.JComponent.WHEN_FOCUSED)
                        .get(javax.swing.KeyStroke.getKeyStroke("SPACE"));
                Object released = button[0].getInputMap(javax.swing.JComponent.WHEN_FOCUSED)
                        .get(javax.swing.KeyStroke.getKeyStroke("released SPACE"));
                button[0].getActionMap().get(pressed).actionPerformed(
                        new java.awt.event.ActionEvent(button[0], 0, "SPACE"));
                button[0].getActionMap().get(released).actionPerformed(
                        new java.awt.event.ActionEvent(button[0], 0, "SPACE"));
            });
            require(module.showing(), "Centre on chart turned Jupiter's switch on");
            require(jupiter.astrometricJ2000().equals(sent[0])
                            && field[0] == juranometria.chart.ChartViewState
                                    .normalMinimumFieldDegrees(),
                    "and centred on Jupiter's J2000 place at the minimum field: " + sent[0]
                            + " " + field[0]);
            javax.swing.SwingUtilities.invokeAndWait(() -> controls[0].release());
        } finally {
            scratch.removeNode();
        }
        System.out.println("jupiter on the chart OK (the packaged component draws Jupiter"
                + " where the Jovian pack puts it: at 8° a 6 px cartographic symbol, spoken"
                + " as one, that hides nothing; at the normal minimum field its true disc,"
                + " spoken as Jupiter, a click on it selecting nothing behind it; Centre on"
                + " chart turns the switch on and centres there)");
        require(symbolSaid != null, "the symbol was spoken");
    }

    /**
     * The Sun on the chart inside the packaged image (issue #415): the
     * production component with the Solar System module attached
     * draws the Sun at true scale where the service puts it, names it
     * in the page's language, and answers a click on the disc as the
     * empty sky rather than a star behind it.
     */
    private static void sunOnTheChartJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(
                59.913, 10.752, java.time.Instant.parse("2026-03-20T14:45:53Z"));
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        juranometria.chart.SelectionModel selection = new juranometria.chart.SelectionModel();
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(),
                    juranometria.ui.language.PageText.in(
                            juranometria.ui.language.InterfaceText.forLanguage("en")));
            chart[0].setSize(900, 700);
            chart[0].setViewState(new juranometria.chart.ChartViewState(
                    new juranometria.chart.SkyPosition(0.0, 0.0), 24.0, 8.0, null, null));
            juranometria.ui.SelectInteraction.install(chart[0], selection,
                    new juranometria.chart.WorkingSelection(),
                    new juranometria.chart.SelectionMode());
            juranometria.solarchart.SolarSystemModule module =
                    new juranometria.solarchart.SolarSystemModule(() -> oslo,
                            () -> solar, () -> false);
            module.sunShowing(true);
            chart[0].overlays().offer(juranometria.solarchart.SolarSystemModule.ID,
                    module::contributedGeometry);
        });
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                900, 700, java.awt.image.BufferedImage.TYPE_INT_RGB);
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            java.awt.Graphics2D g = image.createGraphics();
            try {
                chart[0].paint(g);
            } finally {
                g.dispose();
            }
        });
        java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> drawn =
                chart[0].renderedBodies();
        require(drawn.size() == 1 && "sun".equals(drawn.get(0).identity()),
                "the packaged chart drew the Sun: " + drawn);
        juranometria.solar.SolarSystemService.SunObservation sun =
                (juranometria.solar.SolarSystemService.SunObservation)
                        solar.observe(juranometria.solar.SolarSystemService.Body.SUN, oslo);
        juranometria.project.DrawnPage page =
                juranometria.project.DrawnPage.of(chart[0].currentScene());
        juranometria.project.PixelPoint expected =
                new juranometria.project.ViewportMapping(page).toPixel(
                        page.projection().project(sun.astrometricJ2000()).orElseThrow());
        double off = Math.hypot(drawn.get(0).centre().x() - expected.x(),
                drawn.get(0).centre().y() - expected.y());
        double diameter = drawn.get(0).disc().getBounds2D().getWidth();
        require(off < 0.01 && diameter > 19.0 && diameter < 22.0,
                "at the projected position, at true scale: " + off + " px off,"
                        + " " + diameter + " px across");
        require("Sun".equals(drawn.get(0).name()) && drawn.get(0).box() != null,
                "named in the page's language beside the disc");
        require(chart[0].getAccessibleContext().getAccessibleDescription().endsWith(" Sun."),
                "and spoken: " + chart[0].getAccessibleContext().getAccessibleDescription());
        // A click on the disc: the empty sky there, never a hidden star.
        int cx = (int) Math.round(drawn.get(0).centre().x());
        int cy = (int) Math.round(drawn.get(0).centre().y()) + chart[0].pageOffsetY();
        for (int id : new int[] {java.awt.event.MouseEvent.MOUSE_PRESSED,
                java.awt.event.MouseEvent.MOUSE_RELEASED,
                java.awt.event.MouseEvent.MOUSE_CLICKED}) {
            javax.swing.SwingUtilities.invokeAndWait(() -> chart[0].dispatchEvent(
                    new java.awt.event.MouseEvent(chart[0], id,
                            System.nanoTime() / 1_000_000, 0, cx, cy, 1, false,
                            java.awt.event.MouseEvent.BUTTON1)));
        }
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        require(selection.selection() instanceof juranometria.chart.Selection.Occurrence pointed
                        && juranometria.solarchart.SolarSystemModule.SUN.equals(pointed.identity())
                        && selection.candidates().isEmpty(),
                "a click on the Sun's disc is the Sun's occurrence, nothing behind it"
                        + " offered (#513): " + selection.selection());
        System.out.println("sun on the chart OK (the packaged component draws"
                + " the Sun at true scale where the service puts it, names it,"
                + " speaks it, and a click on the disc selects the Sun's occurrence and"
                + " nothing behind it)");
    }


    /**
     * The reader's journey, run INSIDE the packaged application on
     * the bundled runtime (issue #146, sprint review P1). The other
     * checks above prove the image can answer questions about
     * itself; this one proves the atlas works in it.
     *
     * Every step goes through the production classes the window
     * drives - the same search, the same navigation controller, the
     * same renderer, the same preference store - so what is proved
     * here is the packaged artifact, not a rehearsal of it in the
     * test suite. It renders headlessly because a release cell has
     * no screen; what a screen adds is the on-screen journey the
     * maintainer runs on real machines.
     */
    /**
     * What a reader does with <strong>On this page</strong>, inside
     * the packaged runtime (Sprint 24, issue #217).
     *
     * <p>Every native image runs this. The feature is built out of
     * the bundled pack, the projection and the renderer, and a
     * package that shipped a broken one of those would answer this
     * wrongly here rather than in front of a reader.
     *
     * <p>It marks an object the page does <em>not</em> draw, on
     * purpose: that is the case the whole sprint exists for, and the
     * one a smoke test of the visible chart would never reach.
     */
    private static void meridianJourney() throws Exception {
        // The removable meridian module, on a real chart component,
        // through the bundled runtime (issue #227). Counted rather
        // than predicted, and for the same reason as the journey
        // below it: an image missing the module, the reference
        // painter or the sky model must fail here, and only a page
        // that was actually drawn can show that.
        //
        // The observer is a stated case, not a place anyone lives:
        // 42.5 N, 130.994 W at the 2026 equinox, chosen because it
        // lays the meridian across the released reference page and
        // puts the zenith on clear paper above M31. The horizon is
        // ninety degrees from that zenith and crosses no part of
        // this page - the silence the decision asks for, exercised
        // on purpose.
        juranometria.ui.ChartComponent chart =
                new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
        chart.setSize(900, 700);
        chart.setViewState(ChartViewState.DEFAULT);
        java.util.List<juranometria.module.NavigationRequest> asked =
                new java.util.ArrayList<>();
        juranometria.ui.ChartModuleHost host =
                new juranometria.ui.ChartModuleHost(chart,
                        new juranometria.chart.SelectionModel(), asked::add);

        java.awt.image.BufferedImage without = paint(chart);

        juranometria.meridian.MeridianModule module =
                host.attach(new juranometria.meridian.MeridianModule(
                        new juranometria.sky.Observer(42.5, -130.994,
                                java.time.Instant.parse(
                                        "2026-03-20T21:33:00Z"))));

        // Attached but showing nothing: removable has to mean
        // removable, and a module that is merely quiet must leave the
        // page exactly as it found it.
        module.showing(false, false, false);
        require(differingPixels(without, paint(chart)) == 0,
                "a module showing nothing leaves no mark on the page");
        require(module.timesTheSkyWasComputed() == 0,
                "and works out no sidereal time to say so");

        // Each geometry alone, before all three together: a single
        // combined count would accept an incorrectly drawn horizon,
        // because any pixels it wrongly put down would hide inside
        // the meridian's and the zenith's (review). On this page the
        // horizon is ninety degrees from a zenith that is ON the
        // page, so the right amount of horizon ink is exactly none -
        // proved on its own, where nothing else's ink can cover for
        // it.
        module.showing(false, true, false);
        require(differingPixels(without, paint(chart)) == 0,
                "the horizon alone leaves this page untouched: it"
                        + " crosses no part of the paper, and off the"
                        + " page is silence");
        module.showing(true, false, false);
        int meridianInk = differingPixels(without, paint(chart));
        require(meridianInk > 100, "the meridian alone is drawn: "
                + meridianInk + " pixels");
        module.showing(false, false, true);
        int zenithInk = differingPixels(without, paint(chart));
        require(zenithInk > 8 && zenithInk < meridianInk,
                "the zenith alone is a small ring, not a line: "
                        + zenithInk + " pixels");

        module.showing(true, true, true);
        java.awt.image.BufferedImage with = paint(chart);
        int ink = differingPixels(without, with);
        require(ink > 100, "the reference ink reaches the page: " + ink
                + " pixels changed");
        require(ink <= meridianInk + zenithInk,
                "and all three together add nothing a horizon could"
                        + " be hiding in: " + ink + " pixels against "
                        + meridianInk + " + " + zenithInk);

        java.util.List<String> offered = new java.util.ArrayList<>();
        for (var owned : chart.overlays().collect()) {
            offered.add(owned.geometry().identity());
        }
        // Three lines - and with the horizon shown, its four
        // cardinal landmarks ride with it (#359): the observer's N,
        // E, S and W are the horizon's own, contributed and
        // withdrawn with it.
        require(offered.equals(java.util.List.of("meridian", "horizon",
                        "cardinal-north", "cardinal-east",
                        "cardinal-south", "cardinal-west", "zenith")),
                "the module offers its lines and the shown horizon's"
                        + " landmarks: " + offered);

        // And the zenith ring is drawn where the model puts it.
        double[] at = host.projection()
                .toPage(new juranometria.sky.LocalSky(module.observer())
                        .zenith())
                .orElseThrow();
        require(inkNear(with, without, (int) Math.round(at[0]),
                        (int) Math.round(at[1]), 10),
                "and the zenith is inked where the model puts it, at "
                        + Math.round(at[0]) + "," + Math.round(at[1]));

        // The meridian's graduation (#515): ticks ride the meridian -
        // more ink with them, the line alone without, nothing at all
        // when the line is hidden whatever the tick switch says - and
        // each tick this page holds is inked where the sky puts it.
        // On a page that holds ticks: the released page's meridian
        // runs from the zenith down past M31 with no tick inside it,
        // so the chart is turned, for this check only, to the 40°
        // south tick at 60° - five ticks on the paper - and turned
        // back after.
        juranometria.sky.LocalSky sky =
                new juranometria.sky.LocalSky(module.observer());
        module.showing(false, false, false);
        chart.setViewState(new ChartViewState(sky.onMeridian(40.0, false), 60.0,
                ChartViewState.defaultMagnitudeFor(60.0)));
        java.awt.image.BufferedImage tickPage = paint(chart);
        module.showing(true, false, false);
        module.ticksShowing(false);
        int lineAlone = differingPixels(tickPage, paint(chart));
        module.ticksShowing(true);
        java.awt.image.BufferedImage graduated = paint(chart);
        int withTicks = differingPixels(tickPage, graduated);
        require(withTicks > lineAlone, "the graduation adds ink to the"
                + " meridian: " + withTicks + " against " + lineAlone);
        int ticksOnPage = 0;
        for (double altitude : module.ticks().altitudes()) {
            for (boolean north : new boolean[] {true, false}) {
                double[] tick = host.projection()
                        .toPage(sky.onMeridian(altitude, north)).orElse(null);
                // Off the paper is silence; and the title block's band
                // along the bottom is the page's own furniture, drawn
                // over the reference layer by rule, with a height that
                // depends on the desktop's fonts - CI's Linux laid it over
                // the 20° tick at y=646 - so a tick there is not asked for.
                if (tick == null || tick[0] < 12 || tick[1] < 12
                        || tick[0] > 888 || tick[1] > 600) {
                    continue;
                }
                ticksOnPage++;
                require(inkNear(graduated, tickPage, (int) Math.round(tick[0]),
                                (int) Math.round(tick[1]), 4),
                        "the " + altitude + "° tick is inked where the sky"
                                + " puts it, at " + Math.round(tick[0]) + ","
                                + Math.round(tick[1]));
            }
        }
        require(ticksOnPage > 0, "this page holds at least one tick");
        module.showing(false, false, false);
        require(differingPixels(tickPage, paint(chart)) == 0,
                "no meridian, no ticks: the switch alone draws nothing");
        module.showing(true, false, false);
        module.ticksShowing(false);
        require(differingPixels(tickPage, paint(chart)) == lineAlone,
                "and off again is the line alone");
        require(chart.overlays().collect().stream().noneMatch(owned ->
                        owned.geometry() instanceof
                                juranometria.module.OverlayContribution.Tick),
                "nothing is offered for a hidden graduation");
        System.out.println("meridian ticks OK (every "
                + Math.round(module.ticks().stepDegrees())
                + "° of altitude on both halves, " + ticksOnPage + " on this page,"
                + " inked where the sky puts them; ride the meridian, off with it;"
                + " furniture, nothing selects them)");
        chart.setViewState(ChartViewState.DEFAULT);
        module.showing(true, true, true);
        require(differingPixels(without, paint(chart)) == ink,
                "turned back, the released page is as it was");

        // Setting a place or an instant redraws and does not move the
        // page; only a reader asking does that.
        juranometria.chart.ChartViewState where = chart.viewState();
        // Installed on the event thread, as every chart-context change is (#612).
        javax.swing.SwingUtilities.invokeAndWait(() ->
                module.observer(module.observer().from(-33.87, 151.21)));
        require(chart.viewState().equals(where)
                        && asked.isEmpty(),
                "changing the place redraws the lines and leaves the"
                        + " page where the reader put it");
        module.centreOnZenith();
        require(asked.size() == 1,
                "and only a reader asking moves it, once: " + asked);

        module.detach();
        require(chart.overlays().collect().isEmpty(),
                "detaching withdraws every line");
        require(differingPixels(without, paint(chart)) == 0,
                "and the page is the page the atlas draws without it");

        // The second removable module, on the same chart, through the
        // same host and painter (Sprint 28, issue #273). Asked of the
        // final pixels: a reconstruction of the expected line would
        // prove the test's arithmetic, not the atlas's.
        juranometria.ecliptic.EclipticModule ecliptic =
                host.attach(new juranometria.ecliptic.EclipticModule());
        require(!ecliptic.showing(),
                "a fresh ecliptic module is hidden: the released"
                        + " default is that a reader who never asked"
                        + " for it does not get it");
        require(differingPixels(without, paint(chart)) == 0,
                "so attaching it changes no page");
        require(ecliptic.timesTheGeometryWasBuilt() == 0,
                "and it works out no ecliptic to say so");

        // Shown, and still nothing - because the reviewed default
        // page is centred on M31, at declination +41, and the
        // ecliptic does not pass anywhere near it. An earlier version
        // of this check asserted ink here and failed on every native
        // image: zero was the correct answer, and the premise was
        // wrong (PR #278 correction). Off the page is silence, and
        // that is worth asserting where it is true.
        ecliptic.showing(true);
        require(differingPixels(without, paint(chart)) == 0,
                "on the default page the ecliptic is drawn as"
                        + " nothing: it does not cross this sky, and a"
                        + " line drawn anyway would be a promise the"
                        + " sky has not made");
        boolean anyLandmarkOnTheDefaultPage = false;
        for (juranometria.sky.Ecliptic.Landmark landmark
                : juranometria.sky.Ecliptic.landmarks()) {
            var page = host.projection().toPage(landmark.at());
            anyLandmarkOnTheDefaultPage |= page.isPresent()
                    && page.get()[0] >= 0 && page.get()[0] < 900
                    && page.get()[1] >= 0 && page.get()[1] < 700;
        }
        require(!anyLandmarkOnTheDefaultPage,
                "and none of its landmarks is on this page either, so"
                        + " the silence above is the geometry and not"
                        + " a module that has stopped working");

        // A stated ecliptic page: centred on the March equinox, where
        // the circle crosses the equator by definition. Here the
        // geometry must reach the paper, and this is where the ink is
        // proved.
        ChartViewState eclipticPage = new ChartViewState(
                new SkyPosition(0.0, 0.0), 24.0,
                ChartViewState.DEFAULT.limitingMagnitude());
        chart.setViewState(eclipticPage);
        ecliptic.showing(false);
        java.awt.image.BufferedImage withoutOnEclipticPage = paint(chart);
        ecliptic.showing(true);
        java.awt.image.BufferedImage withEcliptic = paint(chart);
        int eclipticInk = differingPixels(withoutOnEclipticPage,
                withEcliptic);
        require(eclipticInk > 100,
                "on the March equinox page at 24 degrees the ecliptic"
                        + " reaches the paper: " + eclipticInk
                        + " pixels");

        java.util.List<String> eclipticOffered =
                new java.util.ArrayList<>();
        for (var owned : chart.overlays().collect()) {
            eclipticOffered.add(owned.geometry().identity());
        }
        require(eclipticOffered.equals(java.util.List.of("ecliptic",
                        "march-equinox", "june-solstice",
                        "september-equinox", "december-solstice")),
                "offering the circle and its four landmarks: "
                        + eclipticOffered);

        // Each landmark that this page can hold is inked where the
        // model puts it - and on this page at least one is, which is
        // what makes the loop an answer.
        int landmarksSeen = 0;
        int landmarkInk = 0;
        for (juranometria.sky.Ecliptic.Landmark landmark
                : juranometria.sky.Ecliptic.landmarks()) {
            var page = host.projection().toPage(landmark.at());
            if (page.isEmpty()) {
                continue;
            }
            int x = (int) Math.round(page.get()[0]);
            int y = (int) Math.round(page.get()[1]);
            if (x < 10 || y < 10 || x > 890 || y > 690) {
                continue;
            }
            // Against THIS page's baseline. An earlier version
            // compared with the M31 page, so every pixel differed
            // and the check could not fail (PR #278 re-review).
            //
            // And counted, not merely found: the circle passes
            // through every landmark, so ink NEAR one is satisfied by
            // the line alone and a missing mark would go unnoticed.
            // A mark puts down several times what the line does in
            // the same small box.
            landmarkInk = inkCount(withEcliptic, withoutOnEclipticPage,
                    x, y, 6);
            require(inkNear(withEcliptic, withoutOnEclipticPage,
                            x, y, 10),
                    landmark.name() + " is inked where the model puts"
                            + " it, at " + x + "," + y);
            landmarksSeen++;
        }
        require(landmarksSeen > 0,
                "and at least one landmark was on this page, so that"
                        + " check is an answer");
        // The circle itself, probed WELL AWAY from every landmark.
        // An earlier version probed the middle of the page, which on
        // this page is the March equinox - so the diamond satisfied
        // both the landmark check and the circle check, and one mark
        // stood for the whole line (PR #278 re-review).
        SkyPosition onTheCircle =
                juranometria.sky.Ecliptic.toEquatorial(10.0, 0.0);
        double[] alongIt = host.projection().toPage(onTheCircle)
                .orElseThrow(() -> new IllegalStateException(
                        "the probe point is on this page"));
        int px = (int) Math.round(alongIt[0]);
        int py = (int) Math.round(alongIt[1]);
        for (juranometria.sky.Ecliptic.Landmark landmark
                : juranometria.sky.Ecliptic.landmarks()) {
            var mark = host.projection().toPage(landmark.at());
            if (mark.isEmpty()) {
                continue;
            }
            require(Math.hypot(mark.get()[0] - px, mark.get()[1] - py)
                            > 60.0,
                    "the probe is clear of " + landmark.name()
                            + ", so what it finds is the line and not"
                            + " a mark");
        }
        int lineInk = inkCount(withEcliptic, withoutOnEclipticPage,
                px, py, 6);
        require(lineInk > 0,
                "and the circle itself is drawn along the sky between"
                        + " its landmarks, at " + px + "," + py);
        require(landmarkInk > lineInk * 2,
                "and a landmark is a mark and not just the line"
                        + " passing through it: " + landmarkInk
                        + " pixels in a box at the landmark against "
                        + lineInk + " in the same box on bare line");

        // Both modules at once: each keeps its own ink, and detaching
        // one leaves the other's alone.
        host.attach(module);
        module.showing(true, true, true);
        // Three lines plus the shown horizon's four cardinal
        // landmarks (#359), and the ecliptic's five.
        require(chart.overlays().collect().size() == 12,
                "the two modules compose: seven geometries and five");
        java.awt.image.BufferedImage both = paint(chart);

        ecliptic.detach();
        java.util.List<String> leftBehind = new java.util.ArrayList<>();
        for (var owned : chart.overlays().collect()) {
            leftBehind.add(owned.geometry().identity());
        }
        require(leftBehind.equals(java.util.List.of("meridian",
                        "horizon", "cardinal-north", "cardinal-east",
                        "cardinal-south", "cardinal-west", "zenith")),
                "detaching the ecliptic removes its own contributions"
                        + " and leaves the other module's, the shown"
                        + " horizon's landmarks included: "
                        + leftBehind);
        // Asked of the page as the difference detaching made, not of
        // whether the meridian happens to cross this sky: an earlier
        // version required the meridian to be drawn here, which is
        // the same false premise the ecliptic check had (PR #278
        // correction).
        require(differingPixels(both, paint(chart)) > 0,
                "and the ecliptic's ink is off the page with it");
        module.detach();
        require(differingPixels(withoutOnEclipticPage, paint(chart)) == 0,
                "and with both gone the atlas is the atlas again");

        // The reviewed restart semantics, as a second application
        // session (issue #275): the choice is saved through the
        // bundled preference backend, and the whole wiring is built
        // again the way JUranometriaMain builds it - a fresh chart,
        // a fresh host, a fresh module, a fresh store, and the
        // production restore that sets both the chart and the tick
        // from one read. Against a dedicated node, never the
        // reader's real preferences.
        java.util.prefs.Preferences eclipticNode =
                java.util.prefs.Preferences.userRoot().node(
                        "juranometria-packaged-ecliptic");
        try {
            juranometria.ui.ecliptic.EclipticStore fresh =
                    juranometria.ui.ecliptic.EclipticStore
                            .forNode(eclipticNode);
            require(fresh.shown().isEmpty(),
                    "a reader who has never chosen has nothing"
                            + " remembered");
            require(!fresh.shownOrDefault(),
                    "and gets the released default, hidden");

            juranometria.ui.ChartComponent nextSession =
                    new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            nextSession.setSize(900, 700);
            nextSession.setViewState(eclipticPage);
            juranometria.ui.ChartModuleHost nextHost =
                    new juranometria.ui.ChartModuleHost(nextSession,
                            new juranometria.chart.SelectionModel(),
                            asked::add);
            java.awt.image.BufferedImage nextWithout =
                    paint(nextSession);

            juranometria.ecliptic.EclipticModule remembered =
                    juranometria.ui.ecliptic.EclipticSession.begin(
                            nextHost);
            // The reader's control since #675: the Ecliptic box in Chart
            // Options' Chart checklist, over the session's one switch.
            juranometria.ui.ecliptic.EclipticSession.Switch nextSwitch =
                    juranometria.ui.ecliptic.EclipticSession.of(remembered, fresh);
            ChartOptionsControls nextControls = new ChartOptionsControls(
                    new ChartOptionsController(ChartOptionsStore.forNode(eclipticNode)),
                    () -> false, nextSwitch,
                    juranometria.ui.language.InterfaceText.forLanguage("en"));
            javax.swing.JCheckBox nextItem = nextControls.eclipticBox();
            require(nextItem != null, "Chart Options carries the Ecliptic box");
            nextSwitch.restore();
            require(!remembered.showing() && !nextItem.isSelected(),
                    "a first session opens hidden, chart and tick"
                            + " agreeing");
            require(differingPixels(nextWithout, paint(nextSession)) == 0,
                    "and draws the page the atlas draws without it");

            // The reader asks, through the box.
            nextItem.doClick();
            fresh.flush();
            require(remembered.showing() && nextItem.isSelected(),
                    "asking for it shows it, and the tick says so");
            require(differingPixels(nextWithout, paint(nextSession)) > 100,
                    "and the ecliptic reaches the page");

            // A genuine second session reads it back.
            juranometria.ui.ecliptic.EclipticStore reopened =
                    juranometria.ui.ecliptic.EclipticStore
                            .forNode(eclipticNode);
            require(reopened.shown().orElse(false),
                    "a fresh store reads the choice back");
            juranometria.ui.ChartComponent secondSession =
                    new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            secondSession.setSize(900, 700);
            secondSession.setViewState(eclipticPage);
            juranometria.ui.ChartModuleHost secondHost =
                    new juranometria.ui.ChartModuleHost(secondSession,
                            new juranometria.chart.SelectionModel(),
                            asked::add);
            java.awt.image.BufferedImage secondWithout =
                    paint(secondSession);
            juranometria.ecliptic.EclipticModule secondModule =
                    juranometria.ui.ecliptic.EclipticSession.begin(
                            secondHost);
            juranometria.ui.ecliptic.EclipticSession.Switch secondSwitch =
                    juranometria.ui.ecliptic.EclipticSession.of(secondModule, reopened);
            ChartOptionsControls secondControls = new ChartOptionsControls(
                    new ChartOptionsController(ChartOptionsStore.forNode(eclipticNode)),
                    () -> false, secondSwitch,
                    juranometria.ui.language.InterfaceText.forLanguage("en"));
            javax.swing.JCheckBox secondItem = secondControls.eclipticBox();
            secondSwitch.restore();
            require(secondModule.showing() && secondItem.isSelected(),
                    "and the next session opens with the ecliptic"
                            + " drawn and its tick set, from one read");
            require(differingPixels(secondWithout,
                            paint(secondSession)) > 100,
                    "with the line actually on the page");
        } finally {
            java.util.prefs.Preferences parentOfEcliptic =
                    eclipticNode.parent();
            eclipticNode.removeNode();
            parentOfEcliptic.flush();
        }

        chart.setViewState(ChartViewState.DEFAULT);

        // The stored-state restart, as a second application session
        // (issue #229): the place is saved through the bundled
        // preference backend, and then the whole wiring is built
        // again the way JUranometriaMain builds it - a fresh chart,
        // a fresh host, a fresh module fed from a fresh store. A
        // first version only reloaded the store and constructed an
        // observer by hand, which proves the backend and nothing
        // about what a reader's next evening looks like (sprint
        // review). Run against a dedicated node, never the reader's
        // real preferences.
        java.util.prefs.Preferences restartNode =
                java.util.prefs.Preferences.userRoot().node(
                        "juranometria-packaged-restart");
        try {
            juranometria.ui.placeandtime.PlaceStore first =
                    juranometria.ui.placeandtime.PlaceStore
                            .forNode(restartNode);
            first.save(42.5, -130.994);
            first.flush();

            // A September moment at the same sidereal time as the
            // equinox case, so the remembered place puts the same
            // lines back on this same page - the sky repeats every
            // sidereal day, and an arbitrary hour would honestly
            // draw nothing here.
            java.time.Instant secondSession =
                    java.time.Instant.parse("2026-09-05T10:28:31Z");
            juranometria.ui.ChartComponent nextEvening =
                    new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            nextEvening.setSize(900, 700);
            nextEvening.setViewState(ChartViewState.DEFAULT);
            juranometria.ui.ChartModuleHost secondHost =
                    new juranometria.ui.ChartModuleHost(nextEvening,
                            new juranometria.chart.SelectionModel(),
                            request -> { });
            juranometria.meridian.MeridianModule restarted =
                    juranometria.ui.placeandtime.PlaceAndTimeSession
                            .begin(secondHost,
                                    juranometria.ui.placeandtime.PlaceStore
                                            .forNode(restartNode),
                                    secondSession);
            try {
                require(restarted.observer().latitudeDegrees() == 42.5
                                && restarted.observer()
                                        .eastLongitudeDegrees()
                                        == -130.994,
                        "the second session's module wears the place the"
                                + " first one saved, read through the"
                                + " bundled preference backend");
                require(restarted.observer().instant()
                                .equals(secondSession),
                        "and the new session's instant: no stored"
                                + " moment exists to masquerade as Now");
                require(differingPixels(without, paint(nextEvening)) == 0,
                        "the next evening begins on the ordinary chart:"
                                + " the switches were not remembered");
                restarted.showing(true, true, true);
                require(differingPixels(without, paint(nextEvening)) > 100,
                        "and the remembered place draws real lines when"
                                + " asked");
                for (String key : restartNode.keys()) {
                    require(key.startsWith("place."),
                            "the store holds the place and nothing"
                                    + " else: " + key);
                }
            } finally {
                secondHost.detachAll();
            }
        } finally {
            restartNode.removeNode();
        }

        System.out.println("meridian module OK (" + meridianInk
                + " px meridian + " + zenithInk + " px zenith, the"
                + " horizon proved silent alone, withdrawn cleanly,"
                + " page never moved except when asked, and the place"
                + " survives a restart while the instant does not)");
        System.out.println("ecliptic module OK (hidden by default and"
                + " silent on the M31 page it does not cross, "
                + eclipticInk + " px on the March equinox page at 24"
                + " degrees with " + landmarksSeen + " landmark(s)"
                + " inked where the model puts them - " + landmarkInk
                + " px in a box at the mark against " + lineInk
                + " on bare line - composed with the meridian,"
                + " withdrawn without touching it, and a second"
                + " session opening with the reader's choice on the"
                + " chart and on its tick)");
    }

    /**
     * The ecliptic's longitude scale and the solar-longitude marker
     * (#719), through the packaged application's own modules, switches
     * and export, on a real chart, with the ink counted.
     */
    private static void eclipticLongitudeJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        // A December evening: the Sun's place is below Oslo's horizon,
        // far from any landmark of the ecliptic.
        java.time.Instant evening = java.time.Instant.parse("2027-12-14T20:00:00Z");
        java.time.Instant[] now = {evening};
        double longitude = solar.solarLongitudeJ2000Degrees(evening);
        juranometria.chart.SkyPosition sunsPlace =
                juranometria.sky.Ecliptic.toEquatorial(longitude, 0.0);

        ChartViewController navigation = new ChartViewController();
        navigation.recenter(sunsPlace, 24.0);
        juranometria.ui.ChartComponent chart =
                new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
        chart.setSize(900, 700);
        chart.setViewState(navigation.state());
        navigation.onChange(chart::setViewState);
        juranometria.chart.SelectionModel selection =
                new juranometria.chart.SelectionModel();
        juranometria.ui.ChartModuleHost host =
                new juranometria.ui.ChartModuleHost(chart, selection, request -> { });
        juranometria.ecliptic.EclipticModule ecliptic =
                juranometria.ui.ecliptic.EclipticSession.begin(host);
        // As JUranometriaMain wires it: the ecliptic module has no date,
        // so the marker is the Solar System module's, on the ecliptic's
        // wish. The Sun itself stays off throughout.
        juranometria.solarchart.SolarSystemModule bodies =
                new juranometria.solarchart.SolarSystemModule(
                        () -> new juranometria.sky.Observer(59.913, 10.752, now[0]),
                        () -> solar, () -> false);
        bodies.withSolarLongitudeMarker(ecliptic::solarMarkerDrawn);
        chart.overlays().offer(juranometria.solarchart.SolarSystemModule.ID,
                bodies::contributedGeometry);

        java.util.prefs.Preferences node = java.util.prefs.Preferences.userRoot()
                .node("juranometria-packaged-ecliptic-longitude");
        node.clear();
        int strokes24;
        int strokes8;
        int strokesWhole;
        int markerInk;
        String figure = ENGLISH_PAGE.solarLongitudeFigure(longitude);
        try {
            juranometria.ui.ecliptic.EclipticStore store =
                    juranometria.ui.ecliptic.EclipticStore.forNode(node);
            require(!store.scaleShown() && !store.solarMarkerShown(),
                    "a reader who has never chosen has neither notation");
            juranometria.ui.ecliptic.EclipticSession.Switch chosen =
                    juranometria.ui.ecliptic.EclipticSession.of(ecliptic, store);
            ChartOptionsController options = new ChartOptionsController(
                    ChartOptionsStore.forNode(node));
            ChartOptionsControls controls = new ChartOptionsControls(options,
                    () -> false, chosen,
                    juranometria.ui.language.InterfaceText.forLanguage("en"));
            javax.swing.JCheckBox line = controls.eclipticBox();
            javax.swing.JCheckBox scale = controls.longitudeScaleBox();
            javax.swing.JCheckBox marker = controls.solarLongitudeMarkerBox();
            require(line != null && scale != null && marker != null,
                    "Chart Options carries the Ecliptic box and its two notations");
            chosen.restore();

            // Hidden with the ecliptic: off, unavailable, and no ink.
            java.awt.image.BufferedImage atlas = paint(chart);
            require(!scale.isSelected() && !marker.isSelected()
                            && !scale.isEnabled() && !marker.isEnabled(),
                    "both notations begin off and unavailable while the"
                            + " ecliptic is hidden");
            require(longitudeNotations(chart).isEmpty(),
                    "and nothing of either is offered to the page");

            line.doClick();
            java.awt.image.BufferedImage lineOnly = paint(chart);
            require(scale.isEnabled() && marker.isEnabled()
                            && !scale.isSelected() && !marker.isSelected(),
                    "showing the ecliptic makes both available, still off");
            require(differingPixels(atlas, lineOnly) > 100
                            && longitudeNotations(chart).isEmpty(),
                    "the line alone carries no graduation and no marker");

            // The scale, on a 24 degree page: every 5 degrees, a figure
            // every 10, and only the part this page holds.
            scale.doClick();
            java.awt.image.BufferedImage graduated = paint(chart);
            juranometria.module.OverlayContribution.LongitudeScale offeredScale =
                    longitudeNotations(chart).stream()
                            .filter(juranometria.module.OverlayContribution
                                    .LongitudeScale.class::isInstance)
                            .map(juranometria.module.OverlayContribution
                                    .LongitudeScale.class::cast)
                            .findFirst().orElse(null);
            require(offeredScale != null && longitudeNotations(chart).size() == 1,
                    "the ecliptic module offers one scale and nothing else");
            java.util.List<juranometria.ui.ReferenceInk.LongitudeStroke> on24 =
                    juranometria.ui.ReferenceInk.longitudeStrokes(
                            juranometria.project.DrawnPage.of(chart.currentScene()),
                            offeredScale);
            strokes24 = on24.size();
            require(strokes24 >= 3 && on24.stream().allMatch(stroke ->
                            stroke.degrees() % 5.0 == 0.0
                                    && stroke.figured() == (stroke.degrees() % 10.0 == 0.0)
                                    && Math.abs(stroke.degrees() - longitude) < 25.0),
                    "a 24 degree page is graduated every 5 degrees with a"
                            + " figure every 10, within the page: " + on24);
            require(differingPixels(lineOnly, graduated) > 20,
                    "and the graduation reaches the page");
            for (juranometria.ui.ReferenceInk.LongitudeStroke stroke : on24) {
                require(inkNear(graduated, lineOnly,
                                (int) Math.round(stroke.at().x()),
                                (int) Math.round(stroke.at().y()) + chart.pageOffsetY(), 7),
                        "a stroke is drawn where the model puts "
                                + stroke.degrees() + " degrees");
            }

            // The marker: the chart time's own geocentric J2000 solar
            // longitude, with the Sun not shown.
            marker.doClick();
            java.awt.image.BufferedImage marked = paint(chart);
            java.util.List<juranometria.module.OverlayContribution.LongitudeMarker>
                    offeredMarkers = longitudeNotations(chart).stream()
                            .filter(juranometria.module.OverlayContribution
                                    .LongitudeMarker.class::isInstance)
                            .map(juranometria.module.OverlayContribution
                                    .LongitudeMarker.class::cast)
                            .toList();
            require(offeredMarkers.size() == 1
                            && Math.abs(offeredMarkers.get(0).degrees() - longitude) < 1e-9,
                    "one marker, at the service's solar longitude of the"
                            + " chart time: " + offeredMarkers);
            require(chart.renderedBodies().isEmpty(),
                    "drawn although the Sun itself is not shown");
            juranometria.ui.ReferenceInk.LongitudeMarkerPlacement placed =
                    juranometria.ui.ReferenceInk.longitudeMarker(
                            juranometria.project.DrawnPage.of(chart.currentScene()),
                            offeredMarkers.get(0)).orElseThrow();
            markerInk = differingPixels(graduated, marked);
            require(markerInk > 20 && inkNear(marked, graduated,
                            (int) Math.round(placed.north().getBounds2D().getCenterX()),
                            (int) Math.round(placed.north().getBounds2D().getCenterY())
                                    + chart.pageOffsetY(), 4)
                            && inkNear(marked, graduated,
                            (int) Math.round(placed.south().getBounds2D().getCenterX()),
                            (int) Math.round(placed.south().getBounds2D().getCenterY())
                                    + chart.pageOffsetY(), 4),
                    "two carets either side of the line: " + markerInk + " px");
            String spoken = chart.getAccessibleContext().getAccessibleDescription();
            require(figure.matches("\\d{1,3}\\.\\d°") && spoken.contains(figure),
                    "the marker's value is spoken to one decimal: " + figure
                            + " in " + spoken);

            // Chart time moves the marker; the place does not appear in it.
            now[0] = evening.plus(java.time.Duration.ofDays(10));
            chart.repaint();
            double later = longitudeNotations(chart).stream()
                    .filter(juranometria.module.OverlayContribution
                            .LongitudeMarker.class::isInstance)
                    .map(juranometria.module.OverlayContribution
                            .LongitudeMarker.class::cast)
                    .findFirst().orElseThrow().degrees();
            require(later - longitude > 9.0 && later - longitude < 11.5
                            && Math.abs(later - solar.solarLongitudeJ2000Degrees(now[0]))
                                    < 1e-9,
                    "ten days later the marker stands about ten degrees"
                            + " on: " + longitude + " to " + later);
            now[0] = evening;

            // The export carries both through the ordinary route.
            java.nio.file.Path with = java.nio.file.Files.createTempFile(
                    "juranometria-acceptance-longitude-", ".png");
            java.nio.file.Path without = java.nio.file.Files.createTempFile(
                    "juranometria-acceptance-longitude-bare-", ".png");
            try {
                ExportSheet.Request request = new ExportSheet.Request(
                        juranometria.sheet.SheetFormat.PNG,
                        juranometria.sheet.PaperSize.A4, 150, false, false);
                juranometria.chart.WorkingSelection none =
                        new juranometria.chart.WorkingSelection();
                juranometria.ui.language.InterfaceText english =
                        juranometria.ui.language.InterfaceText.forLanguage("en");
                require(ExportSheetSession.exportTo(with.toFile(), request, navigation,
                                chart, options, none, existing -> true, english)
                                instanceof ExportSheet.Outcome.Written,
                        "the sheet with both notations is written");
                scale.doClick();
                marker.doClick();
                paint(chart);
                require(ExportSheetSession.exportTo(without.toFile(), request,
                                navigation, chart, options, none, existing -> true,
                                english) instanceof ExportSheet.Outcome.Written,
                        "and the sheet without them");
                java.awt.image.BufferedImage sheetWith =
                        javax.imageio.ImageIO.read(with.toFile());
                java.awt.image.BufferedImage sheetWithout =
                        javax.imageio.ImageIO.read(without.toFile());
                require(sheetWith.getWidth() == sheetWithout.getWidth()
                                && differingPixels(sheetWithout, sheetWith) > 40,
                        "the exported sheet carries the scale and the marker");
                scale.doClick();
                marker.doClick();
            } finally {
                java.nio.file.Files.deleteIfExists(with);
                java.nio.file.Files.deleteIfExists(without);
            }
            require(differingPixels(marked, paint(chart)) == 0,
                    "switched off and on again, the page is the same page");

            // An 8 degree page: by the degree, a figure every 5, and
            // the carets clear of where the Sun's disc would be.
            navigation.recenter(sunsPlace, 8.0);
            paint(chart);
            juranometria.project.DrawnPage close =
                    juranometria.project.DrawnPage.of(chart.currentScene());
            java.util.List<juranometria.ui.ReferenceInk.LongitudeStroke> on8 =
                    juranometria.ui.ReferenceInk.longitudeStrokes(close, offeredScale);
            strokes8 = on8.size();
            require(strokes8 >= 6 && on8.stream().allMatch(stroke ->
                            stroke.figured() == (stroke.degrees() % 5.0 == 0.0)),
                    "an 8 degree page is graduated by the degree with a"
                            + " figure every 5: " + on8);
            juranometria.ui.ReferenceInk.LongitudeMarkerPlacement closePlaced =
                    juranometria.ui.ReferenceInk.longitudeMarker(close,
                            offeredMarkers.get(0)).orElseThrow();
            double discRadius = offeredMarkers.get(0).clearDiameterArcseconds()
                    / 2.0 / 3600.0 * chart.currentScene().viewport().widthPx() / 8.0;
            // Three pixels clear by the ruling; one allowed for rounding.
            require(closePlaced.tipPx() >= discRadius + 2.0,
                    "the carets stand clear of the Sun's limb: tip "
                            + closePlaced.tipPx() + " px, disc radius " + discRadius);

            // The whole sky: the full ruler, every 10 degrees but the
            // four landmarks, zero never written as 360.
            chart.setViewState(juranometria.chart.ChartViewState.wholeSky(
                    juranometria.sky.Ecliptic.toEquatorial(55.0, 0.0), 5.0));
            java.awt.image.BufferedImage whole = paint(chart);
            java.util.List<juranometria.ui.ReferenceInk.LongitudeStroke> onWhole =
                    juranometria.ui.ReferenceInk.longitudeStrokes(
                            juranometria.project.DrawnPage.of(chart.currentScene()),
                            offeredScale);
            strokesWhole = onWhole.size();
            require(strokesWhole == 32 && onWhole.stream().noneMatch(stroke ->
                            stroke.degrees() % 90.0 == 0.0 || stroke.degrees() >= 360.0),
                    "the whole sky carries thirty-two strokes, none at a"
                            + " landmark and none called 360: " + onWhole);
            require("0°".equals(ENGLISH_PAGE.longitudeTick(360.0)),
                    "zero is written 0°");
            scale.doClick();
            marker.doClick();
            require(differingPixels(whole, paint(chart)) > 100,
                    "and both are ink on the whole-sky page");
            scale.doClick();
            marker.doClick();

            // Hiding the ecliptic hides both without forgetting them.
            navigation.recenter(sunsPlace, 24.0);
            line.doClick();
            require(!scale.isEnabled() && !marker.isEnabled()
                            && longitudeNotations(chart).isEmpty()
                            && differingPixels(atlas, paint(chart)) == 0,
                    "with the ecliptic hidden both are unavailable and the"
                            + " page is the atlas's again, pixel for pixel");
            line.doClick();
            require(scale.isSelected() && marker.isSelected()
                            && differingPixels(marked, paint(chart)) == 0,
                    "and shown again they return as they were");
            store.flush();

            // A second session, assembled again from the stored choice.
            juranometria.ui.ecliptic.EclipticStore reopened =
                    juranometria.ui.ecliptic.EclipticStore.forNode(node);
            require(reopened.scaleShown() && reopened.solarMarkerShown(),
                    "a fresh store reads both choices back");
            juranometria.ui.ChartComponent next =
                    new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            next.setSize(900, 700);
            next.setViewState(navigation.state());
            juranometria.ui.ChartModuleHost nextHost =
                    new juranometria.ui.ChartModuleHost(next,
                            new juranometria.chart.SelectionModel(), request -> { });
            try {
                juranometria.ecliptic.EclipticModule nextEcliptic =
                        juranometria.ui.ecliptic.EclipticSession.begin(nextHost);
                juranometria.solarchart.SolarSystemModule nextBodies =
                        new juranometria.solarchart.SolarSystemModule(
                                () -> new juranometria.sky.Observer(59.913, 10.752,
                                        evening),
                                () -> solar, () -> false);
                nextBodies.withSolarLongitudeMarker(nextEcliptic::solarMarkerDrawn);
                next.overlays().offer(juranometria.solarchart.SolarSystemModule.ID,
                        nextBodies::contributedGeometry);
                juranometria.ui.ecliptic.EclipticSession.Switch nextChosen =
                        juranometria.ui.ecliptic.EclipticSession.of(nextEcliptic,
                                reopened);
                ChartOptionsControls nextControls = new ChartOptionsControls(
                        new ChartOptionsController(ChartOptionsStore.forNode(node)),
                        () -> false, nextChosen,
                        juranometria.ui.language.InterfaceText.forLanguage("en"));
                nextChosen.restore();
                require(nextControls.longitudeScaleBox().isSelected()
                                && nextControls.solarLongitudeMarkerBox().isSelected()
                                && nextControls.eclipticBox().isSelected(),
                        "the next session opens with all three ticks set");
                require(differingPixels(marked, paint(next)) == 0,
                        "and draws the page the first session left, pixel"
                                + " for pixel");
            } finally {
                nextHost.detachAll();
            }
        } finally {
            host.detachAll();
            java.util.prefs.Preferences parent = node.parent();
            node.removeNode();
            parent.flush();
        }

        System.out.println("ecliptic longitude OK (both notations off and"
                + " unavailable until the ecliptic shows; " + strokes24
                + " strokes on a 24 degree page every 5 degrees, " + strokes8
                + " on an 8 degree page by the degree, " + strokesWhole
                + " on the whole sky with none at a landmark; the marker at "
                + figure + " with the Sun not shown, " + markerInk
                + " px, spoken, ten days moving it about ten degrees, clear"
                + " of the limb on the close page; both on the exported"
                + " sheet; hidden with the ecliptic and restored by a"
                + " second session pixel for pixel)");
    }

    /** The longitude scale and marker the chart is offered now. */
    private static java.util.List<juranometria.module.OverlayContribution>
            longitudeNotations(juranometria.ui.ChartComponent chart) {
        java.util.List<juranometria.module.OverlayContribution> found =
                new java.util.ArrayList<>();
        for (var owned : chart.overlays().collect()) {
            if (owned.geometry() instanceof juranometria.module.OverlayContribution
                    .LongitudeScale
                    || owned.geometry() instanceof juranometria.module
                            .OverlayContribution.LongitudeMarker) {
                found.add(owned.geometry());
            }
        }
        return found;
    }

    private static void onThisPageJourney() throws Exception {
        // Through the real module on a real chart component, and the
        // ink is counted rather than predicted.
        //
        // The first version of this built its own marks model and
        // recomputed which objects "would" be crossed with a copy of
        // the module's own rule (sprint review). It never attached
        // the module and never drew a pixel, so it could have passed
        // in an image where the module was missing or the ink was
        // broken - which is the one thing a packaged acceptance
        // exists to catch.
        juranometria.ui.ChartComponent chart =
                new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
        chart.setSize(900, 700);
        chart.setViewState(ChartViewState.DEFAULT);
        juranometria.ui.ChartModuleHost host =
                new juranometria.ui.ChartModuleHost(chart,
                        new juranometria.chart.SelectionModel(),
                        request -> { });
        juranometria.ui.onthispage.OnThisPageModule module =
                host.attach(new juranometria.ui.onthispage.OnThisPageModule(
                                juranometria.ui.language.InterfaceText
                                        .forLanguage("en")));

        juranometria.page.PageContents inventory = host.inventory();
        require(inventory.entries().size() > 50,
                "the released page has an inventory: "
                        + inventory.entries().size() + " entries");
        int listed = module.panel().rows().size();
        require(listed > 10,
                "and the module's own table lists it: " + listed
                        + " rows");

        // Present and invisible: the state the table exists to
        // explain, and the only kind of object that gets a cross.
        juranometria.page.PageEntry invisible = null;
        juranometria.page.PageEntry drawn = null;
        for (juranometria.page.PageEntry entry : inventory.entries()) {
            if (invisible == null && entry.visibility()
                    != juranometria.page.PageVisibility.DRAWN) {
                invisible = entry;
            }
            if (drawn == null && entry.visibility()
                    == juranometria.page.PageVisibility.DRAWN) {
                drawn = entry;
            }
        }
        require(invisible != null && drawn != null,
                "the released page holds both a drawn object and one"
                        + " that is present but not drawn");

        java.awt.image.BufferedImage unmarked = paint(chart);
        // The reader's own preferences, every key and value, as they
        // stand before anything is marked (#719). The promise is that
        // working marks change none of them - not that no setting is
        // ever named after a mark, which the solar-longitude marker's
        // switch showed was never the same thing.
        Preferences readers = Preferences.userRoot().node("juranometria");
        readers.flush();
        java.util.SortedMap<String, String> before =
                preferenceSnapshot(readers);
        // Declared out here so the summary below can still say what
        // was measured, and assigned inside the guarded region.
        int added;
        try {

        host.workingSelection().replaceWith(java.util.List.of(drawn.identity(),
                invisible.identity()), invisible.identity());

        // What the chart was actually given to ink, by the module.
        java.util.List<String> offered = new java.util.ArrayList<>();
        for (var owned : chart.overlays().collect()) {
            offered.add(owned.geometry().identity());
        }
        require(offered.equals(java.util.List.of(invisible.identity())),
                "the module offers one cross, for the object the page"
                        + " does not draw: " + offered);

        // And what it looks like on the page: ink that was not there
        // before, at the pixel the projection puts the object at.
        java.awt.image.BufferedImage marked = paint(chart);
        added = differingPixels(unmarked, marked);
        require(added > 8, "the cross reaches the page: " + added
                + " pixels changed");
        double[] at = host.projection().toPage(invisible.position())
                .orElseThrow();
        require(inkNear(marked, unmarked, (int) Math.round(at[0]),
                        (int) Math.round(at[1]), 9),
                "and it is drawn where the object is, at "
                        + Math.round(at[0]) + "," + Math.round(at[1]));

        host.workingSelection().clear();
        require(chart.overlays().collect().isEmpty(),
                "clearing withdraws the ink");
        require(differingPixels(unmarked, paint(chart)) == 0,
                "and the page returns to the one the atlas draws with"
                        + " nothing marked, pixel for pixel");

        // A restart begins empty, because there is nowhere for a mark
        // to have been kept: the reader's stored options survive and
        // the working set does not.
        readers.flush();
        java.util.SortedMap<String, String> after =
                preferenceSnapshot(readers);
        require(before.equals(after),
                "marking, replacing and clearing left the reader's"
                        + " preferences exactly as they were: "
                        + preferenceDifference(before, after));
        } finally {
            host.detachAll();
        }
        require(chart.overlays().collect().isEmpty(),
                "and leaving releases the module");

        // A second session, built the way the first was. Asserting
        // that a fresh WorkingMarksModel is empty proves only that a
        // new object is new (sprint review): what a restart has to
        // show is that the application, assembled again from
        // scratch, comes up with nothing marked and nothing inked -
        // while the reader's stored options are still there, which
        // is the difference between ephemeral and forgotten.
        // The reader leaves with a choice made: galaxies off, and
        // it goes back whatever happens below - including when a
        // require fails and this run ends here.
        ChartOptions theirs = ChartOptionsStore.user().load();
        ChartOptions galaxiesOff = theirs.withFamily(
                juranometria.render.SymbolFamily.GALAXIES, false);
        int[] hiddenByChoice = {0};
        withTemporaryOptions(ChartOptionsStore.user(), galaxiesOff, () -> {
            juranometria.ui.ChartComponent restarted =
                    new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            restarted.setSize(900, 700);
            restarted.setViewState(ChartViewState.DEFAULT);
            ChartOptions reloaded = ChartOptionsStore.user().load();
            restarted.setChartOptions(reloaded);
            juranometria.ui.ChartModuleHost second =
                    new juranometria.ui.ChartModuleHost(restarted,
                            new juranometria.chart.SelectionModel(),
                            request -> { });
            juranometria.ui.onthispage.OnThisPageModule again =
                    second.attach(
                            new juranometria.ui.onthispage.OnThisPageModule(
                                juranometria.ui.language.InterfaceText
                                        .forLanguage("en")));
            try {
                require(second.workingSelection().members().isEmpty()
                                && second.workingSelection().lead() == null,
                        "the new session begins with nothing marked");
                require(restarted.overlays().collect().isEmpty(),
                        "and nothing inked");
                require(again.panel().rows().size() == listed,
                        "it lists the same page as before: "
                                + again.panel().rows().size() + " rows");

                // The reader's choice is not merely readable - it is
                // in force.
                require(reloaded.equals(galaxiesOff),
                        "the restart read the choice the reader left");
                require(restarted.chartOptions().equals(galaxiesOff),
                        "and applied it, rather than starting on the"
                                + " defaults");
                hiddenByChoice[0] = second.inventory().tally()
                        .get(juranometria.page.PageVisibility.FAMILY_HIDDEN);
                require(hiddenByChoice[0] > 0,
                        "so the restarted session reports objects"
                                + " hidden by a chart option: "
                                + second.inventory().tally());
                require(second.inventory().entries().size()
                                == inventory.entries().size(),
                        "while the page holds exactly what it held"
                                + " before - a choice about drawing is"
                                + " not a choice about what is there");
            } finally {
                second.detachAll();
            }
        });
        require(ChartOptionsStore.user().load().equals(theirs),
                "and the reader's own options are back");
        int hidden = hiddenByChoice[0];

        System.out.println("on this page OK (" + inventory.entries().size()
                + " entries, " + listed
                + " rows, marked " + invisible.identity()
                + " which the page does not draw, " + added
                + " pixels of selection ink - its cross at its own"
                + " position, the drawn member's ring - laid down,"
                + " cleared to the byte, and a second session begins"
                + " empty while wearing the reader's stored choice,"
                + " with " + hidden + " objects hidden by it)");
    }

    /** The component's own painting, into an image. */
    /**
     * Temporary cartographic emphasis, demonstrated INSIDE the
     * packaged runtime on real pages (issue #361): the meridian, the
     * ecliptic, the equatorial grid and the constellation figures
     * each rise from the page through chart-owned ink, and choosing
     * Normal settles the page byte-exactly. Two released pages carry
     * the four: the opening M31 page holds the grid and, at the
     * meridian journey's stated observer, the meridian; a 120-degree
     * Orion page holds the figures and the ecliptic.
     */
    /**
     * Emphasis survives navigation (#537, amending #361): constellation
     * figures and boundaries raised on a 42° page where the detail policy
     * draws them, a zoom to 8° where it draws neither and a pan, both
     * kept and still toggleable while absent, and back on the 42° page
     * the same deep-red ink, byte for byte; switching the figures' layer
     * off still settles theirs.
     */
    /**
     * All star identities where they fit (#558, the rulings on #557): the
     * Aries page at 8° drawn through the packaged component with the switch
     * off and on - Mesarthim named, every released label kept, no extra
     * identity forced - and the 60° Orion page with no bare number.
     */
    private static void allStarIdentities() throws Exception {
        juranometria.chart.SkyPosition mesarthim = Atlas.search().search("Mesarthim")
                .stream().filter(r -> r.kind() == juranometria.search.SearchResult.Kind.STAR)
                .findFirst().orElseThrow().position();
        juranometria.ui.ChartComponent chart =
                new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
        chart.setSize(900, 700);
        chart.setViewState(new ChartViewState(mesarthim, 8.0, 8.0));
        juranometria.render.ChartRenderer renderer = new juranometria.render.ChartRenderer(
                juranometria.chart.StarSizePolicy.DEFAULT, ENGLISH_PAGE);
        java.util.List<juranometria.render.LabelPlacement.Placement> released =
                renderer.textPlacements(juranometria.render.ChartRenderer.TextMetrics
                        .offscreen(), chart.currentScene(), chart.drawnOptions());
        java.awt.image.BufferedImage off = paint(chart);
        chart.setChartOptions(chart.chartOptions().withAllStarIdentities(true));
        java.util.List<juranometria.render.LabelPlacement.Placement> dense =
                renderer.textPlacements(juranometria.render.ChartRenderer.TextMetrics
                        .offscreen(), chart.currentScene(), chart.drawnOptions());
        require(dense.stream().anyMatch(p -> p.at() != null
                        && p.request().text().equals("Mesarthim γ¹")),
                "Mesarthim is named with the switch on");
        require(released.stream().noneMatch(p -> p.at() != null
                        && p.request().text().startsWith("Mesarthim")),
                "and only by its letter with it off");
        java.util.Set<String> kept = new java.util.HashSet<>();
        for (var p : dense) {
            if (p.at() != null) {
                kept.add(p.request().family() + "/" + p.request().id());
            }
        }
        for (var p : released) {
            require(p.at() == null || kept.contains(p.request().family() + "/"
                    + p.request().id()), "every released label is kept: " + p.request().text());
        }
        long forced = dense.subList(released.size(), dense.size()).stream()
                .filter(p -> p.underDuress()).count();
        require(forced == 0, "no extra identity is forced: " + forced);
        int extra = (int) dense.subList(released.size(), dense.size()).stream()
                .filter(p -> p.at() != null).count();
        require(differingPixels(off, paint(chart)) > 0, "the page shows the added identities");
        chart.setViewState(new ChartViewState(Atlas.search().search("Alnilam").stream()
                .filter(r -> r.kind() == juranometria.search.SearchResult.Kind.STAR)
                .findFirst().orElseThrow().position(), 60.0, 8.0));
        for (var p : renderer.textPlacements(juranometria.render.ChartRenderer.TextMetrics
                .offscreen(), chart.currentScene(), chart.drawnOptions())) {
            require(p.at() == null || !p.request().text().matches("\\d+"),
                    "no bare Flamsteed number at 60°: " + p.request().text());
        }
        System.out.println("all star identities OK (Aries at 8°: Mesarthim named, every"
                + " released label kept, " + extra + " identities added in free room and none"
                + " forced; Orion at 60° with no bare number)");
    }

    private static void emphasisThroughNavigation() throws Exception {
        juranometria.ui.ChartComponent chart =
                new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
        chart.setSize(900, 700);
        ChartViewState drawn = new ChartViewState(
                new juranometria.chart.SkyPosition(83.0, 0.0), 42.0, 8.0);
        chart.setViewState(drawn);
        java.awt.image.BufferedImage canonical = paint(chart);
        chart.toggleEmphasis(juranometria.render.ChartStructure.CONSTELLATION_FIGURES);
        chart.toggleEmphasis(juranometria.render.ChartStructure.CONSTELLATION_BOUNDARIES);
        java.util.Set<juranometria.render.ChartStructure> raised = java.util.Set.of(
                juranometria.render.ChartStructure.CONSTELLATION_FIGURES,
                juranometria.render.ChartStructure.CONSTELLATION_BOUNDARIES);
        require(chart.emphasizedSet().equals(raised), "both raised where drawn");
        java.awt.image.BufferedImage emphasized = paint(chart);
        int ink = differingPixels(canonical, emphasized);
        require(ink > 0, "the raised figures and boundaries change the page");

        chart.setViewState(new ChartViewState(
                new juranometria.chart.SkyPosition(83.0, 0.0), 8.0, 8.0));
        require(chart.emphasizedSet().equals(raised),
                "zooming past the detail policy keeps both choices: " + chart.emphasizedSet());
        chart.toggleEmphasis(juranometria.render.ChartStructure.CONSTELLATION_BOUNDARIES);
        chart.toggleEmphasis(juranometria.render.ChartStructure.CONSTELLATION_BOUNDARIES);
        require(chart.emphasizedSet().equals(raised), "and both toggle while absent");
        chart.setViewState(new ChartViewState(
                new juranometria.chart.SkyPosition(200.0, -60.0), 8.0, 8.0));
        require(chart.emphasizedSet().equals(raised), "a pan keeps them");
        chart.setViewState(drawn);
        int returned = differingPixels(emphasized, paint(chart));
        require(returned == 0, "back on the 42° page the same deep-red ink returns: "
                + returned + " px differ");

        juranometria.render.ChartOptions on = chart.chartOptions();
        chart.setChartOptions(new juranometria.render.ChartOptions(on.deepSkyObjects(),
                on.deepSkyLabels(), false, on.constellationBoundaries(),
                on.constellationNames(), on.starNames(), on.bayerLetters(),
                on.flamsteedNumbers(), on.equatorialGrid(), on.titleBlock(),
                on.magnitudeKey(), on.galaxies(), on.openClusters(),
                on.globularClusters(), on.nebulae(), on.planetaryNebulae(), on.palette()));
        require(!chart.emphasizedSet().contains(
                        juranometria.render.ChartStructure.CONSTELLATION_FIGURES)
                        && !chart.emphasisAvailable(
                                juranometria.render.ChartStructure.CONSTELLATION_FIGURES),
                "switching the figures off settles and disables their emphasis");
        require(chart.emphasizedSet().contains(
                        juranometria.render.ChartStructure.CONSTELLATION_BOUNDARIES),
                "and leaves the boundaries' alone");
        System.out.println("emphasis through navigation OK (figures and boundaries raised at"
                + " 42°, " + ink + " px of emphasis; kept and toggleable through a zoom"
                + " to 8° and a pan; the same ink returns byte for byte; switching the"
                + " figures off still settles theirs)");
    }

    private static void emphasisJourney() throws Exception {
        // Page one: the opening page, with the stated observer's
        // meridian laid across it.
        juranometria.ui.ChartComponent chart =
                new juranometria.ui.ChartComponent(Atlas.assembler(),
                        ENGLISH_PAGE);
        chart.setSize(900, 700);
        chart.setViewState(ChartViewState.DEFAULT);
        juranometria.ui.ChartModuleHost host =
                new juranometria.ui.ChartModuleHost(chart,
                        new juranometria.chart.SelectionModel(),
                        request -> { });
        juranometria.meridian.MeridianModule meridian =
                host.attach(new juranometria.meridian.MeridianModule(
                        new juranometria.sky.Observer(42.5, -130.994,
                                java.time.Instant.parse(
                                        "2026-03-20T21:33:00Z"))));
        meridian.showing(true, false, false);

        java.awt.image.BufferedImage canonical = paint(chart);
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .EQUATORIAL_GRID);
        int gridInk = differingPixels(canonical, paint(chart));
        require(gridInk > 100, "the grid rises from the page: "
                + gridInk + " pixels of ink change, geometry none");
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .EQUATORIAL_GRID);
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .MERIDIAN);
        int meridianInk = differingPixels(canonical, paint(chart));
        require(meridianInk > 50, "the meridian rises with its"
                + " module's own line: " + meridianInk + " pixels");
        chart.clearEmphasis();
        require(differingPixels(canonical, paint(chart)) == 0,
                "and Normal settles the page byte-exactly");
        meridian.detach();

        // Page two: a 120-degree Orion page, where the detail policy
        // draws the figures and the ecliptic crosses the paper.
        chart = new juranometria.ui.ChartComponent(Atlas.assembler(),
                ENGLISH_PAGE);
        chart.setSize(900, 700);
        chart.setViewState(new ChartViewState(
                new SkyPosition(83.0, 0.0), 120.0, 4.0));
        host = new juranometria.ui.ChartModuleHost(chart,
                new juranometria.chart.SelectionModel(), request -> { });
        juranometria.ecliptic.EclipticModule ecliptic =
                host.attach(new juranometria.ecliptic.EclipticModule());
        ecliptic.showing(true);

        canonical = paint(chart);
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .CONSTELLATION_FIGURES);
        int figureInk = differingPixels(canonical, paint(chart));
        require(figureInk > 100, "the constellation figures rise: "
                + figureInk + " pixels, their stars and names"
                + " untouched by contract");
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .CONSTELLATION_FIGURES);
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .ECLIPTIC);
        int eclipticInk = differingPixels(canonical, paint(chart));
        require(eclipticInk > 50, "the ecliptic rises with its"
                + " landmarks: " + eclipticInk + " pixels");
        chart.clearEmphasis();
        require(differingPixels(canonical, paint(chart)) == 0,
                "and Normal settles this page byte-exactly too");
        ecliptic.detach();

        System.out.println("emphasis OK (grid " + gridInk
                + ", meridian " + meridianInk + ", figures "
                + figureInk + ", ecliptic " + eclipticInk
                + " px raised on real pages; Normal settles"
                + " byte-exactly; nothing persisted)");
    }

    /**
     * The Controller's Emphasis group (#525), inside the image: on the
     * combinations journey's page, one visit raises the ecliptic and the
     * meridian and lowers the grid; the toolbar's popup, built from the
     * same chart, agrees; a section collapsed and reopened changes no
     * setting; the boxes speak both languages with no access letter.
     */
    private static void emphasisControlsJourney() throws Exception {
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
        juranometria.ui.EmphasisControls[] group = new juranometria.ui.EmphasisControls[1];
        juranometria.ui.companion.CompanionTabs[] tabs =
                new juranometria.ui.companion.CompanionTabs[1];
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-emphasis-controls-" + System.nanoTime());
        juranometria.ui.language.InterfaceText en =
                juranometria.ui.language.InterfaceText.forLanguage("en");
        try {
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
                chart[0].setSize(900, 700);
                chart[0].setViewState(new ChartViewState(new SkyPosition(83.0, 0.0), 42.0, 6.0));
                host[0] = new juranometria.ui.ChartModuleHost(chart[0],
                        new juranometria.chart.SelectionModel(), r -> { });
                juranometria.meridian.MeridianModule meridian = host[0].attach(
                        new juranometria.meridian.MeridianModule(new juranometria.sky.Observer(
                                80.0, -58.7, java.time.Instant.parse("2026-03-20T21:33:00Z"))));
                meridian.showing(true, true, false);
                host[0].attach(new juranometria.ecliptic.EclipticModule()).showing(true);
                chart[0].toggleEmphasis(juranometria.render.ChartStructure.EQUATORIAL_GRID);
                group[0] = new juranometria.ui.EmphasisControls(chart[0], en);
                tabs[0] = new juranometria.ui.companion.CompanionTabs(en,
                        juranometria.ui.companion.CompanionStore.forNode(scratch));
                tabs[0].addSection("emphasis", en.say("emphasis.title"),
                        group[0].inController(), true);
            });
            java.util.Set<juranometria.render.ChartStructure> before = chart[0].emphasizedSet();
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                tabs[0].sections().get(0).heading().doClick();
                tabs[0].sections().get(0).heading().doClick();
            });
            require(chart[0].emphasizedSet().equals(before),
                    "opening and collapsing the group changes no setting");
            require(group[0].box(juranometria.render.ChartStructure.EQUATORIAL_GRID).isSelected(),
                    "the group shows the grid the chart already raised");
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                group[0].choose(juranometria.render.ChartStructure.ECLIPTIC);
                group[0].choose(juranometria.render.ChartStructure.MERIDIAN);
                group[0].choose(juranometria.render.ChartStructure.EQUATORIAL_GRID);
            });
            require(chart[0].emphasizedSet().equals(java.util.Set.of(
                            juranometria.render.ChartStructure.MERIDIAN,
                            juranometria.render.ChartStructure.ECLIPTIC)),
                    "one visit: ecliptic and meridian up, grid down: " + chart[0].emphasizedSet());
            javax.swing.JPopupMenu popup = juranometria.ui.ChartActions.emphasisMenu(chart[0], en);
            int checked = 0;
            for (java.awt.Component item : popup.getComponents()) {
                if (item instanceof javax.swing.JCheckBoxMenuItem box && box.isSelected()) {
                    checked++;
                }
            }
            require(checked == 2, "the toolbar's popup agrees: " + checked + " checked");
            javax.swing.SwingUtilities.invokeAndWait(() -> chart[0].toggleEmphasis(
                    juranometria.render.ChartStructure.HORIZON));
            require(group[0].box(juranometria.render.ChartStructure.HORIZON).isSelected(),
                    "a change from the popup's side shows in the group at once");
            juranometria.ui.language.InterfaceText nb =
                    juranometria.ui.language.InterfaceText.forLanguage("nb-NO");
            juranometria.ui.EmphasisControls[] norsk = new juranometria.ui.EmphasisControls[1];
            javax.swing.SwingUtilities.invokeAndWait(() ->
                    norsk[0] = new juranometria.ui.EmphasisControls(chart[0], nb));
            for (juranometria.render.ChartStructure s : juranometria.render.ChartStructure.values()) {
                javax.swing.JCheckBox box = norsk[0].box(s);
                require(nb.say("emphasis." + s.token()).equals(box.getText())
                                && box.getMnemonic() == 0
                                && box.getAccessibleContext().getAccessibleDescription() != null,
                        "the Norwegian box for " + s.token() + ": " + box.getText());
            }
            javax.swing.SwingUtilities.invokeAndWait(group[0]::settle);
            require(chart[0].emphasizedSet().isEmpty(), "Normal settles the whole set");
            System.out.println("emphasis controls OK (one visit raises the ecliptic and the"
                    + " meridian and lowers the grid; the toolbar's popup agrees both ways;"
                    + " opening and collapsing change nothing; seven boxes in English and"
                    + " Norwegian, no access letters; Normal settles; nothing persisted)");
        } finally {
            javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
            scratch.removeNode();
        }
    }

    /**
     * The Solar System labels as one emphasis class (#526): on a wide
     * page with the Sun, the Moon and Venus drawn under the horizon's
     * module, raising the class changes ink only inside the names'
     * boxes - the placements are the canonical page's, a refused name
     * stays refused, the discs keep their ink - and settles with
     * Normal; the class is offered only while a body is drawn; the
     * menu names it in both languages.
     */
    private static void solarSystemLabelsJourney() throws Exception {
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(59.91, 10.75,
                java.time.Instant.parse("2026-03-20T21:33:00Z"));
        juranometria.chart.SkyPosition sun = ((juranometria.solar.SolarSystemService
                .SunObservation) solar.observe(juranometria.solar.SolarSystemService.Body.SUN,
                oslo)).astrometricJ2000();
        juranometria.ui.ChartComponent[] chart = new juranometria.ui.ChartComponent[1];
        juranometria.ui.ChartModuleHost[] host = new juranometria.ui.ChartModuleHost[1];
        juranometria.solarchart.SolarSystemModule[] module =
                new juranometria.solarchart.SolarSystemModule[1];
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            chart[0] = new juranometria.ui.ChartComponent(Atlas.assembler(), ENGLISH_PAGE);
            chart[0].setSize(900, 700);
            chart[0].setViewState(new ChartViewState(sun, 120.0, 8.0, null, null));
            host[0] = new juranometria.ui.ChartModuleHost(chart[0],
                    new juranometria.chart.SelectionModel(), r -> { });
        });
        try {
            require(!chart[0].emphasisAvailable(juranometria.render.ChartStructure
                    .SOLAR_SYSTEM_LABELS), "no body drawn: the class is not offered");
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                juranometria.meridian.MeridianModule meridian = host[0].attach(
                        new juranometria.meridian.MeridianModule(oslo));
                meridian.showing(true, true, false);
                module[0] = juranometria.ui.solar.SunChartSession.begin(host[0], () -> oslo,
                        () -> solar, meridian::horizonShowing);
                module[0].sunShowing(true);
                module[0].moonShowing(true);
                module[0].venusShowing(true);
            });
            javax.swing.SwingUtilities.invokeAndWait(() -> { });
            require(chart[0].emphasisAvailable(juranometria.render.ChartStructure
                    .SOLAR_SYSTEM_LABELS), "bodies drawn: the class can be raised");
            java.awt.image.BufferedImage canonical = paint(chart[0]);
            java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> before =
                    chart[0].renderedBodies();
            int placed = 0;
            boolean below = false;
            for (juranometria.ui.ReferenceInk.BodyPlacement b : before) {
                placed += b.box() == null ? 0 : 1;
                below |= b.belowHorizon() && b.box() != null;
            }
            require(before.size() == 3 && placed >= 2 && below,
                    "the Sun, the Moon and Venus drawn, names placed, one below the horizon: "
                            + before);
            chart[0].toggleEmphasis(juranometria.render.ChartStructure.SOLAR_SYSTEM_LABELS);
            java.awt.image.BufferedImage raised = paint(chart[0]);
            java.util.List<juranometria.ui.ReferenceInk.BodyPlacement> after =
                    chart[0].renderedBodies();
            require(after.size() == before.size(), "the same bodies");
            for (int i = 0; i < before.size(); i++) {
                require(before.get(i).identity().equals(after.get(i).identity())
                                && java.util.Objects.equals(before.get(i).box(), after.get(i).box())
                                && before.get(i).name().equals(after.get(i).name())
                                && before.get(i).centre().equals(after.get(i).centre()),
                        "placements are the canonical page's: " + after.get(i));
            }
            int inside = 0;
            int outside = 0;
            for (int y = 0; y < canonical.getHeight(); y++) {
                for (int x = 0; x < canonical.getWidth(); x++) {
                    if (canonical.getRGB(x, y) == raised.getRGB(x, y)) {
                        continue;
                    }
                    boolean inBox = false;
                    for (juranometria.ui.ReferenceInk.BodyPlacement b : before) {
                        if (b.box() != null && new java.awt.geom.Rectangle2D.Double(
                                b.box().getX() - 1, b.box().getY() - 1, b.box().getWidth() + 2,
                                b.box().getHeight() + 2).contains(x + 0.5, y + 0.5)) {
                            inBox = true;
                            break;
                        }
                    }
                    if (inBox) {
                        inside++;
                    } else {
                        outside++;
                    }
                }
            }
            require(inside > 20 && outside == 0, "the names rise in the deep red and nothing"
                    + " else moves: " + inside + " px inside the names' boxes, " + outside
                    + " outside");
            // Independent of the lines: the meridian joins, the grid does not.
            chart[0].toggleEmphasis(juranometria.render.ChartStructure.MERIDIAN);
            require(chart[0].emphasizedSet().equals(java.util.Set.of(
                            juranometria.render.ChartStructure.MERIDIAN,
                            juranometria.render.ChartStructure.SOLAR_SYSTEM_LABELS)),
                    "labels and meridian raised, the grid not: " + chart[0].emphasizedSet());
            for (String[] language : new String[][] {{"en", "Solar System labels"},
                    {"nb-NO", "Solsystemetiketter"}}) {
                javax.swing.JPopupMenu menu = juranometria.ui.ChartActions.emphasisMenu(chart[0],
                        juranometria.ui.language.InterfaceText.forLanguage(language[0]));
                javax.swing.JCheckBoxMenuItem last = (javax.swing.JCheckBoxMenuItem)
                        menu.getComponent(menu.getComponentCount() - 1);
                require(language[1].equals(last.getText()) && last.isSelected(),
                        "the menu names the class in " + language[0] + ": " + last.getText());
            }
            chart[0].clearEmphasis();
            require(differingPixels(canonical, paint(chart[0])) == 0,
                    "Normal settles the page byte-exactly");
            javax.swing.SwingUtilities.invokeAndWait(() -> module[0].sunShowing(false));
            javax.swing.SwingUtilities.invokeAndWait(() -> module[0].moonShowing(false));
            javax.swing.SwingUtilities.invokeAndWait(() -> module[0].venusShowing(false));
            javax.swing.SwingUtilities.invokeAndWait(() -> { });
            require(!chart[0].emphasisAvailable(juranometria.render.ChartStructure
                    .SOLAR_SYSTEM_LABELS), "every body hidden: the class is no longer offered");
            System.out.println("solar system labels OK (one choice raises the Sun's, the Moon's"
                    + " and Venus's names in the deep red on a 120\u00b0 page under the"
                    + " horizon, " + inside + " px inside the names' boxes and none outside,"
                    + " placements unchanged, a below-horizon name quieted; independent of"
                    + " the meridian and the grid; named in both languages; Normal settles"
                    + " byte-exactly; offered only while a body is drawn)");
        } finally {
            javax.swing.SwingUtilities.invokeAndWait(host[0]::detachAll);
        }
    }

    /**
     * The combinations journey (the multiple-emphasis follow-up to
     * #361), walking the owner's scripted list mechanically: grid
     * alone, horizon with meridian, grid with figures, then all six
     * at once; pan and zoom with the combination active; hiding one
     * active structure clears only it; selection independent;
     * export checked and unchecked in all three formats with the
     * enum-ordered token join; a chart-language switch relabelling
     * the sky under an untouched set; and Normal settling the page
     * byte-exactly at the end of it all.
     */
    private static void combinedEmphasisJourney() throws Exception {
        // One page where all six structures are available: a wide
        // orion field draws grid, boundaries and figures, the
        // meridian module contributes its meridian and horizon with
        // the cardinal marks, and the ecliptic module its ecliptic.
        juranometria.ui.ChartComponent chart =
                new juranometria.ui.ChartComponent(Atlas.assembler(),
                        ENGLISH_PAGE);
        chart.setSize(900, 700);
        chart.setViewState(new ChartViewState(
                new SkyPosition(83.0, 0.0), 42.0, 6.0));
        juranometria.ui.ChartModuleHost host =
                new juranometria.ui.ChartModuleHost(chart,
                        new juranometria.chart.SelectionModel(),
                        request -> { });
        // An observer whose local meridian stands at the page's
        // right ascension and whose horizon runs through its
        // declinations, so both lines - and their crossing - are
        // visibly on the page being judged.
        juranometria.meridian.MeridianModule meridian =
                host.attach(new juranometria.meridian.MeridianModule(
                        new juranometria.sky.Observer(80.0, -58.7,
                                java.time.Instant.parse(
                                        "2026-03-20T21:33:00Z"))));
        meridian.showing(true, true, false);
        juranometria.ecliptic.EclipticModule ecliptic =
                host.attach(new juranometria.ecliptic.EclipticModule());
        ecliptic.showing(true);
        for (juranometria.render.ChartStructure structure
                : juranometria.render.ChartStructure.lineStructures()) {
            require(chart.emphasisAvailable(structure),
                    "the journey page must offer " + structure.token());
        }
        require(!chart.emphasisAvailable(juranometria.render.ChartStructure
                        .SOLAR_SYSTEM_LABELS),
                "and no body is drawn here, so the label class (#526) is not offered");
        java.awt.image.BufferedImage canonical = paint(chart);

        // 1. Grid alone; horizon + meridian; grid + figures.
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .EQUATORIAL_GRID);
        int gridInk = differingPixels(canonical, paint(chart));
        require(gridInk > 100, "the grid rises alone: " + gridInk);
        chart.clearEmphasis();
        chart.toggleEmphasis(juranometria.render.ChartStructure.HORIZON);
        chart.toggleEmphasis(juranometria.render.ChartStructure.MERIDIAN);
        require(chart.emphasizedSet().equals(java.util.Set.of(
                        juranometria.render.ChartStructure.HORIZON,
                        juranometria.render.ChartStructure.MERIDIAN)),
                "horizon and meridian rise together");
        int skyInk = differingPixels(canonical, paint(chart));
        require(skyInk > 100, "and their ink rises with them: "
                + skyInk);
        chart.clearEmphasis();
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .EQUATORIAL_GRID);
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .CONSTELLATION_FIGURES);
        int pairInk = differingPixels(canonical, paint(chart));
        require(pairInk > gridInk, "grid with figures raises more ink"
                + " than the grid alone: " + pairInk + " over "
                + gridInk);

        // 2. All six at once.
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .MERIDIAN);
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .ECLIPTIC);
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .HORIZON);
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .CONSTELLATION_BOUNDARIES);
        require(chart.emphasizedSet().size() == 6,
                "all six structures are raised at once");
        int allInk = differingPixels(canonical, paint(chart));
        require(allInk > pairInk, "all six raise more ink than the"
                + " pair: " + allInk + " over " + pairInk);

        // 3. Pan and zoom while the combination stays active; the
        // page stays wide enough for every layer, so nothing leaves.
        chart.setViewState(new ChartViewState(
                new SkyPosition(88.0, 4.0), 36.0, 6.0));
        require(chart.emphasizedSet().size() == 6,
                "panning and zooming keep the whole combination");

        // 4. Selection is independent both ways - on a member the
        // page really draws, so the ring's ink is on the page and
        // the independence is not vacuously true.
        SkyPosition pageCentre = chart.viewState().centre();
        String starId = chart.currentScene().stars().stream()
                .filter(star -> Math.abs(star.position().decDegrees()
                        - pageCentre.decDegrees()) < 8.0
                        && Math.abs(((star.position().raDegrees()
                                - pageCentre.raDegrees() + 540.0) % 360.0)
                                - 180.0) < 8.0)
                .min(java.util.Comparator.comparingDouble(
                        juranometria.chart.Star::magnitude))
                .orElseThrow().id();
        java.awt.image.BufferedImage plain = paint(chart);
        chart.setWorkingSelection(java.util.List.of(starId), starId);
        require(chart.emphasizedSet().size() == 6,
                "selecting changes no emphasis");
        java.awt.image.BufferedImage selected = paint(chart);
        require(differingPixels(plain, selected) > 8,
                "the reader's ring reaches the emphasized page");
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .EQUATORIAL_GRID);
        chart.toggleEmphasis(juranometria.render.ChartStructure
                .EQUATORIAL_GRID);
        require(differingPixels(selected, paint(chart)) == 0,
                "and an emphasis round trip leaves the reader's"
                        + " marks byte-exactly where they were");
        chart.setWorkingSelection(java.util.List.of(), null);

        // 5. Export, checked and unchecked, in all three formats.
        String joined = juranometria.render.ChartStructure
                .joinedTokens(chart.emphasizedSet()).orElseThrow();
        require(joined.equals("meridian+ecliptic+equatorial-grid"
                        + "+horizon+constellation-boundaries"
                        + "+constellation-figures"),
                "the six tokens join in the enum's one order: "
                        + joined);
        var emphasizedSheet = juranometria.sheet.ChartSheet.record(
                chart.assembler()::assemble, chart.viewState(),
                chart.chartOptions(),
                juranometria.ui.SheetInk.reference(chart,
                        chart.emphasizedSet()),
                juranometria.render.ChartRenderer.ReferenceLayer.NONE,
                juranometria.sheet.PaperSize.A4, ENGLISH_PAGE,
                chart.emphasizedSet());
        var canonicalSheet = juranometria.sheet.ChartSheet.record(
                chart.assembler()::assemble, chart.viewState(),
                chart.chartOptions(),
                juranometria.ui.SheetInk.reference(chart, null),
                juranometria.render.ChartRenderer.ReferenceLayer.NONE,
                juranometria.sheet.PaperSize.A4, ENGLISH_PAGE,
                java.util.Set.of());
        require(joined.equals(emphasizedSheet.metadata().emphasis()),
                "the recording names the whole set");
        require(canonicalSheet.metadata().emphasis() == null,
                "and the unchecked recording names none of it");
        for (juranometria.sheet.SheetFormat format
                : juranometria.sheet.SheetFormat.values()) {
            byte[] checkedBytes = juranometria.sheet.SheetWriters
                    .write(emphasizedSheet, format, 300);
            byte[] uncheckedBytes = juranometria.sheet.SheetWriters
                    .write(canonicalSheet, format, 300);
            require(!java.util.Arrays.equals(checkedBytes,
                            uncheckedBytes),
                    format + ": the checked export differs from the"
                            + " canonical sheet");
            String body = new String(checkedBytes,
                    java.nio.charset.StandardCharsets.ISO_8859_1);
            require(body.contains(joined), format
                    + ": the checked export carries the whole joined"
                    + " token");
            require(!new String(uncheckedBytes,
                            java.nio.charset.StandardCharsets.ISO_8859_1)
                            .contains("emphasis:"),
                    format + ": the unchecked export carries no"
                            + " emphasis record");
        }

        // 6. A chart-language switch relabels the sky around an
        // untouched combination.
        String other = Atlas.languages().chartLanguages().stream()
                .filter(tag -> !tag.startsWith("en"))
                .findFirst().orElseThrow(() -> new IllegalStateException(
                        "the packaged image ships more than English"));
        chart.setAssembler(Atlas.assemblerNamedIn(other));
        require(chart.emphasizedSet().size() == 6,
                "switching the chart language keeps the combination");
        chart.setAssembler(Atlas.assembler());
        require(chart.emphasizedSet().size() == 6,
                "and switching back keeps it too");

        // 7. Hiding one active structure clears only it.
        meridian.showing(false, true, false);
        // The six line structures were raised; the label class (#526) is
        // not offered on this page, which draws no body.
        java.util.EnumSet<juranometria.render.ChartStructure> remaining =
                java.util.EnumSet.copyOf(juranometria.render.ChartStructure.lineStructures());
        remaining.remove(juranometria.render.ChartStructure.MERIDIAN);
        require(chart.emphasizedSet().equals(remaining),
                "hiding the meridian settles only the meridian");
        meridian.showing(true, true, false);

        // 8. Normal settles the page byte-exactly.
        chart.setViewState(new ChartViewState(
                new SkyPosition(83.0, 0.0), 42.0, 6.0));
        java.awt.image.BufferedImage before = paint(chart);
        chart.clearEmphasis();
        java.awt.image.BufferedImage settled = paint(chart);
        require(differingPixels(before, settled) > 0,
                "the combination was really on the page");
        require(differingPixels(canonical, settled) == 0,
                "and Normal settles the page byte-exactly");
        meridian.detach();
        ecliptic.detach();

        System.out.println("combined emphasis OK (grid " + gridInk
                + ", horizon+meridian " + skyInk + ", grid+figures "
                + pairInk + ", all six " + allInk
                + " px raised; pan, zoom, selection and a language"
                + " switch preserved the set; one hidden structure"
                + " left alone; the export named " + joined
                + " in three formats; Normal settled byte-exactly)");
    }

    /**
     * The cardinal landmark journey (#359 completion): the zenith-
     * centred 180-degree globe the owner opened, with the horizon on,
     * speaks all four directions in English and Norwegian on both
     * grounds - the chart's own description carries exactly what its
     * paint accepted - and says none once the horizon is off. On the
     * event thread, as the application draws.
     */
    private static void cardinalLandmarkJourney() {
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(
                59.913, 10.752,
                java.time.Instant.parse("2026-03-20T21:33:00Z"));
        juranometria.sky.LocalSky sky =
                new juranometria.sky.LocalSky(oslo);
        int spoken = 0;
        for (String language : java.util.List.of("en", "nb-NO")) {
            juranometria.project.PageWords words =
                    juranometria.ui.language.PageText.in(
                            juranometria.ui.language.InterfaceText
                                    .forLanguage(language));
            for (juranometria.render.ChartPalette ground
                    : juranometria.render.ChartPalette.values()) {
                juranometria.ui.ChartComponent chart =
                        new juranometria.ui.ChartComponent(
                                Atlas.assembler(), words);
                chart.setSize(900, 700);
                chart.setChartOptions(juranometria.render.ChartOptions
                        .DEFAULTS.withPalette(ground));
                juranometria.ui.ChartModuleHost host =
                        new juranometria.ui.ChartModuleHost(chart,
                                new juranometria.chart.SelectionModel(),
                                request -> { });
                juranometria.meridian.MeridianModule module = host.attach(
                        new juranometria.meridian.MeridianModule(oslo));
                module.showing(false, true, false);
                chart.setViewState(new ChartViewState(sky.zenith(),
                        180.0, ChartViewState.defaultMagnitudeFor(180.0)));
                paint(chart);
                String said = chart.getAccessibleContext()
                        .getAccessibleDescription();
                for (juranometria.chart.Cardinal direction
                        : juranometria.chart.Cardinal.values()) {
                    require(said.contains(words.directionSpoken(direction)),
                            language + " on " + ground.storedAs()
                                    + ": the zenith globe speaks "
                                    + words.directionSpoken(direction));
                    spoken++;
                }
                module.showing(false, false, false);
                paint(chart);
                String quiet = chart.getAccessibleContext()
                        .getAccessibleDescription();
                for (juranometria.chart.Cardinal direction
                        : juranometria.chart.Cardinal.values()) {
                    require(!quiet.contains(
                                    words.directionSpoken(direction)),
                            language + ": horizon off, no "
                                    + direction);
                }
                module.detach();
            }
        }
        System.out.println("cardinal landmarks OK (" + spoken
                + " directions spoken on the zenith globe across two"
                + " languages and both grounds; none with the horizon"
                + " off)");
    }

    /**
     * The pan-regression journey (fix/horizon-pan-regression, owner
     * ruling): drag repeatedly across the horizon, through the page
     * centre and near Polaris, and hold three things every frame -
     * the horizon never crosses Polaris, the reference lines stay
     * glued to their sky (every drawn point unprojects onto its own
     * circle at altitude zero), and nothing throws on the paint
     * path. The drags are the controller's own atomic pans, which is
     * what a mouse drag reduces to.
     */
    private static void horizonPanJourney() throws Exception {
        juranometria.chart.SkyPosition polaris =
                new juranometria.chart.SkyPosition(37.954, 89.264);
        juranometria.sky.Observer oslo = new juranometria.sky.Observer(
                59.9, 10.7,
                java.time.Instant.parse("2026-03-20T21:33:00Z"));
        juranometria.chart.SkyPosition pole =
                new juranometria.sky.LocalSky(oslo).zenith();

        juranometria.ui.ChartComponent chart =
                new juranometria.ui.ChartComponent(Atlas.assembler(),
                        ENGLISH_PAGE);
        chart.setSize(920, 920);
        // Start where a far-half fold would land on Polaris' pixel:
        // the page the defect was seen on.
        juranometria.chart.SkyPosition start =
                new juranometria.chart.SkyPosition(152.686364,
                        30.171839);
        chart.setViewState(new ChartViewState(start, 180.0, 4.0));
        juranometria.ui.ChartModuleHost host =
                new juranometria.ui.ChartModuleHost(chart,
                        new SelectionModel(), request -> { });
        juranometria.meridian.MeridianModule module = host.attach(
                new juranometria.meridian.MeridianModule(oslo));
        module.showing(true, true, true);

        juranometria.ui.ChartViewController controller =
                new juranometria.ui.ChartViewController(
                        Atlas.assembler()::fits);
        controller.onChange(chart::setViewState);
        controller.recenter(start, 180.0);

        double worstAltitude = 0.0;
        double nearestPolaris = Double.MAX_VALUE;
        int frames = 0;
        // Four drag directions, each carrying the page across the
        // horizon and (for the first) the pole-to-centre angle
        // through ninety - the degeneracy every drag over the page
        // centre crosses.
        double[][] pulls = {{1.2e-4, 0.0}, {-1.2e-4, 0.0},
                {0.0, 1.2e-4}, {6.0e-5, 6.0e-5}};
        for (double[] pull : pulls) {
            var viewport = chart.currentScene().viewport();
            juranometria.project.PlanePoint plane0 =
                    juranometria.project.PanSolver.planeFromPixel(
                            viewport, new juranometria.project
                                    .PixelPoint(460.0, 300.0));
            juranometria.chart.SkyPosition grabbed =
                    juranometria.project.PanSolver.skyAt(viewport,
                            plane0).orElseThrow();
            for (int step = 1; step <= 60; step++) {
                controller.pan(grabbed,
                        new juranometria.project.PlanePoint(
                                plane0.xiEast() + step * pull[0],
                                plane0.etaNorth() + step * pull[1]));
                frames++;
                try {
                    paint(chart);
                } catch (RuntimeException thrown) {
                    require(false, "a drag frame threw on the paint"
                            + " path: " + thrown.getMessage());
                }
                var scene = chart.currentScene();
                var projection = juranometria.project.Projections
                        .forViewport(scene.viewport());
                var mapping = new juranometria.project.ViewportMapping(
                        scene.viewport(), projection);
                var region = mapping.regionFor(scene.viewport(),
                        projection);
                var polarisPx = projection.project(polaris)
                        .map(mapping::toPixel).orElse(null);
                var centrePx = mapping.toPixel(
                        new juranometria.project.PlanePoint(0, 0));
                double scale = mapping.pixelsPerPlaneUnit();
                for (var run : juranometria.project.GreatCirclePage
                        .clip(projection, mapping, region, pole)) {
                    for (int s = 0; s <= 120; s++) {
                        var at = run.at(s / 120.0);
                        if (polarisPx != null) {
                            nearestPolaris = Math.min(nearestPolaris,
                                    Math.hypot(at.x() - polarisPx.x(),
                                            at.y() - polarisPx.y()));
                        }
                        var un = projection.unproject(
                                new juranometria.project.PlanePoint(
                                        (centrePx.x() - at.x()) / scale,
                                        (centrePx.y() - at.y())
                                                / scale));
                        if (un.isPresent()) {
                            worstAltitude = Math.max(worstAltitude,
                                    Math.abs(90.0 - pole
                                            .separationDegrees(
                                                    un.get())));
                        }
                    }
                }
            }
        }
        require(nearestPolaris > 8.0,
                "the horizon never crosses Polaris: nearest approach "
                        + String.format(java.util.Locale.ROOT, "%.1f",
                                nearestPolaris) + " px across "
                        + frames + " dragged frames");
        require(worstAltitude < 0.05,
                "and stays glued to its own sky: worst drawn-point"
                        + " altitude " + String.format(
                                java.util.Locale.ROOT, "%.4f",
                                worstAltitude) + " degrees");
        module.detach();
        System.out.println("horizon pan OK (" + frames + " dragged"
                + " frames across the page centre and past Polaris;"
                + " nearest approach " + String.format(
                        java.util.Locale.ROOT, "%.1f", nearestPolaris)
                + " px, worst altitude " + String.format(
                        java.util.Locale.ROOT, "%.4f", worstAltitude)
                + " deg, no exceptions)");
    }

    private static java.awt.image.BufferedImage paint(
            juranometria.ui.ChartComponent chart) {
        java.awt.image.BufferedImage image =
                new java.awt.image.BufferedImage(chart.getWidth(),
                        chart.getHeight(),
                        java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = image.createGraphics();
        try {
            chart.paint(g);
        } finally {
            g.dispose();
        }
        return image;
    }

    private static int differingPixels(java.awt.image.BufferedImage a,
                                       java.awt.image.BufferedImage b) {
        int differing = 0;
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    differing++;
                }
            }
        }
        return differing;
    }

    /** Whether new ink appeared within this many pixels of a point. */
    /** How many pixels changed in a box about a point. */
    private static int inkCount(BufferedImage with, BufferedImage without,
                                int x, int y, int radius) {
        int count = 0;
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                int px = x + dx;
                int py = y + dy;
                if (px >= 0 && py >= 0 && px < with.getWidth()
                        && py < with.getHeight()
                        && with.getRGB(px, py) != without.getRGB(px, py)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static boolean inkNear(java.awt.image.BufferedImage marked,
                                   java.awt.image.BufferedImage unmarked,
                                   int x, int y, int radius) {
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                int px = x + dx;
                int py = y + dy;
                if (px < 0 || py < 0 || px >= marked.getWidth()
                        || py >= marked.getHeight()) {
                    continue;
                }
                if (marked.getRGB(px, py) != unmarked.getRGB(px, py)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** One interface descriptor, as the image actually ships it. */
    private static String packagedManifest(String tag) throws Exception {
        String path = "/resources/interface-language/" + tag
                + ".manifest";
        try (java.io.InputStream in =
                     PackagedAcceptanceMain.class
                             .getResourceAsStream(path)) {
            require(in != null, "the packaged image carries " + path
                    + ". A language is available because its"
                    + " descriptor is installed; if this is missing,"
                    + " discovery answered from something else");
            return new String(in.readAllBytes(),
                    java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    /**
     * The toolkit's own words, inside the image (#350).
     *
     * <p>Every sentence in the export dialogs was already the
     * atlas's; the buttons and labels around them came from Swing's
     * bundle, resolved against {@code Locale.getDefault()} - the
     * operating system, not the reader's choice. The JDK ships no
     * Norwegian bundle at all, so a Norwegian reader answered a
     * Norwegian question with <strong>Yes</strong> on every machine,
     * and on a German desktop got German.
     *
     * <p>The image is where that can actually be asked. A unit test
     * reads the pack off the build directory; only the packaged
     * runtime answers whether the forty-one values shipped, and
     * whether the runtime it was linked against still resolves them.
     * The default locale is set to <strong>Germany</strong> first,
     * because English compared against English proves nothing - the
     * JDK has a real German bundle, so anything not genuinely
     * overridden comes back German and is visible.
     *
     * <p>Real components, walked, not a table read back: the
     * confirmation a reader answers, the message that reports what
     * happened, and the <strong>save</strong> chooser the export
     * shows. Both channels of the up-folder button are required,
     * because a pointer and a screen reader are told different words
     * and one can ship without the other.
     *
     * <p>This proves the <em>adapter</em> inside the image. It does
     * not prove that startup installs it - the ordered pair after a
     * look and feel change is the fresh-JVM startup journey's claim,
     * and this journey installs the words itself.
     */
    private static void toolkitChromeJourney() throws Exception {
        java.util.Locale was = java.util.Locale.getDefault();
        javax.swing.LookAndFeel wasLookAndFeel =
                javax.swing.UIManager.getLookAndFeel();
        javax.swing.UIDefaults defaults =
                javax.swing.UIManager.getDefaults();
        java.util.Map<String, Object> before =
                new java.util.LinkedHashMap<>();
        for (String key : juranometria.ui.language.SwingText
                .toolkitKeys()) {
            // Absence is a value here: none of these are in the
            // table to begin with - Swing resolves them through a
            // ResourceBundle - so a restore that wrote back an empty
            // string would leave the image different from how it
            // was found.
            before.put(key, defaults.get(key));
        }
        try {
            java.util.Locale.setDefault(java.util.Locale.GERMANY);
            juranometria.app.UiTheme.apply(false);
            juranometria.ui.language.SwingText norsk =
                    juranometria.ui.language.SwingText.in(
                            juranometria.ui.language.InterfaceText
                                    .forLanguage("nb-NO"));
            norsk.installInto(javax.swing.UIManager.getDefaults());

            require(norsk.words().size() == 41,
                    "the packaged pack carries all forty-one toolkit"
                            + " values: " + norsk.words().size());

            java.util.Set<String> said = new java.util.LinkedHashSet<>();
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                collect(new javax.swing.JOptionPane("Erstatt?",
                        javax.swing.JOptionPane.WARNING_MESSAGE,
                        javax.swing.JOptionPane.YES_NO_OPTION), said);
                collect(new javax.swing.JOptionPane("Skrevet.",
                        javax.swing.JOptionPane.INFORMATION_MESSAGE,
                        javax.swing.JOptionPane.DEFAULT_OPTION), said);
                javax.swing.JFileChooser chooser =
                        new javax.swing.JFileChooser();
                chooser.setDialogType(
                        javax.swing.JFileChooser.SAVE_DIALOG);
                collect(chooser, said);
            });

            for (String expected : java.util.List.of(
                    "shown: Nei", "shown: Avbryt", "shown: Lagre i:",
                    "shown: Lagre", "hovered: Opp ett nivå",
                    "spoken: Opp")) {
                require(said.contains(expected),
                        "the packaged image says \"" + expected
                                + "\" on a real component under a"
                                + " German default locale. It said: "
                                + said);
            }
            for (String german : java.util.List.of("shown: Nein",
                    "shown: Abbrechen", "shown: Speichern",
                    "shown: Speichern in:")) {
                require(!said.contains(german),
                        "and nothing German survives where the atlas"
                                + " has spoken: " + german);
            }
            System.out.println("toolkit chrome OK (41 packaged values,"
                    + " confirm/message/save chooser walked under a"
                    + " German default locale, " + said.size()
                    + " words met, both up-folder channels Norwegian)");
        } finally {
            for (java.util.Map.Entry<String, Object> entry
                    : before.entrySet()) {
                defaults.put(entry.getKey(), entry.getValue());
            }
            // A look and feel is JVM-global and the journeys after
            // this one draw real pages, so what was installed goes
            // back. Both halves are needed and neither is enough:
            // reinstalling rebuilds the defaults table and clears
            // the forty-one by itself, but only if the look and feel
            // actually differs, and putting the entries back leaves
            // the reader journeys under this one's look and feel.
            if (wasLookAndFeel != null) {
                javax.swing.UIManager.setLookAndFeel(wasLookAndFeel);
            }
            java.util.Locale.setDefault(was);
        }
    }

    /**
     * What a reader meets on one real component, by channel.
     *
     * <p>No window: the look and feel's delegate builds a pane's
     * buttons and a chooser's labels when the component is
     * constructed, which is the moment these values are read. The
     * image is accepted headless, and a holder frame would fail
     * there for a reason that has nothing to do with the words.
     */
    private static void collect(java.awt.Container probe,
                                java.util.Set<String> said) {
        walkChrome(probe, said);
    }

    private static void walkChrome(java.awt.Container from,
                                   java.util.Set<String> said) {
        for (java.awt.Component child : from.getComponents()) {
            if (child instanceof javax.swing.AbstractButton button) {
                addChrome(said, "shown", button.getText());
                addChrome(said, "hovered", button.getToolTipText());
                if (button.getAccessibleContext() != null) {
                    addChrome(said, "spoken", button
                            .getAccessibleContext().getAccessibleName());
                }
            }
            if (child instanceof javax.swing.JLabel label) {
                addChrome(said, "shown", label.getText());
            }
            if (child instanceof javax.swing.JComponent widget) {
                addChrome(said, "hovered", widget.getToolTipText());
            }
            if (child instanceof java.awt.Container nested) {
                walkChrome(nested, said);
            }
        }
    }

    private static void addChrome(java.util.Set<String> said,
                                  String channel, String text) {
        if (text == null || text.isBlank()
                || text.chars().noneMatch(Character::isLetter)) {
            return;
        }
        said.add(channel + ": " + text.replaceAll("<[^>]*>", " ")
                .replaceAll("\\s+", " ").trim());
    }

    private static void readerJourney() throws Exception {
        ChartRenderer renderer = new ChartRenderer(StarSizePolicy.DEFAULT, ENGLISH_PAGE);
        ChartViewController navigation =
                new ChartViewController(Atlas.assembler()::fits);

        // The default page: M31, 8 degrees, stars to V 8.0.
        ChartViewState home = navigation.state();
        require(home.fieldWidthDegrees() == 8.0
                        && home.limitingMagnitude() == 8.0
                        && home.targetLabel().contains("M31"),
                "the default page is the reviewed one: "
                        + home.targetLabel() + " at "
                        + home.fieldWidthDegrees() + " degrees");
        BufferedImage homePage = page(renderer, navigation,
                ChartOptions.DEFAULTS);
        int homeInk = ink(homePage);
        require(homeInk > 1000, "the default page draws a sky: "
                + homeInk + " inked pixels");

        // Search, across forms and both hemispheres: a traditional
        // name, a Bayer designation, a Flamsteed number, deep-sky
        // objects north and south, and coordinates in both notations.
        String[][] queries = {
                {"betelgeuse", "Betelgeuse"},
                {"alpha crucis", "Acrux"},
                {"61 Cyg", "61 Cyg"},
                {"M42", "M 42"},
                {"NGC 253", "Sculptor"},
                {"0:42:44 +41:16:09", "0h"},
                {"83.82 -5.39", "5h"},
        };
        for (String[] query : queries) {
            var results = Atlas.search().search(query[0]);
            require(!results.isEmpty(),
                    "search finds '" + query[0] + "'");
            var found = results.get(0);
            require(found.regionTitle().contains(query[1]),
                    "'" + query[0] + "' finds " + query[1] + ": "
                            + found.regionTitle());
            navigation.recenter(found.position(), found.regionTitle(),
                    found.identity());
            require(ink(page(renderer, navigation, ChartOptions.DEFAULTS))
                            > 200,
                    "and its page draws: " + found.regionTitle());
        }
        System.out.println("search journey OK (" + queries.length
                + " forms, both hemispheres, each page rendered)");

        // Zoom: the promised sequence, walked by the same calls the
        // toolbar and keyboard make, with the target surviving.
        while (navigation.state().fieldWidthDegrees() > 1.0) {
            navigation.zoomIn();
        }
        require(navigation.state().fieldWidthDegrees() == 1.0,
                "zoom reaches the 1-degree page");
        while (navigation.state().fieldWidthDegrees() < 42.0) {
            navigation.zoomOut();
        }
        require(navigation.state().fieldWidthDegrees() == 42.0
                        && navigation.state().targetIdentity() != null,
                "and the 42-degree sheet page, target intact");
        // The widened page is a real page in the packaged image, not
        // only a reachable number: it draws, and it draws more sky
        // than the released widest did (Sprint 29, issue #284).
        int sheetInk = ink(page(renderer, navigation, ChartOptions.DEFAULTS));
        navigation.zoomIn();
        require(navigation.state().fieldWidthDegrees() == 36.0,
                "and steps back to the released widest");
        int releasedInk = ink(page(renderer, navigation, ChartOptions.DEFAULTS));
        require(sheetInk > 200 && releasedInk > 200,
                "both widest pages draw: " + sheetInk + " and "
                        + releasedInk);
        navigation.zoomOut();

        // Pointer zoom, where the reader points. Chosen in open
        // sky at a field where the step is ACCEPTED, and required
        // to be accepted (sprint review: a refusal used to satisfy
        // this leg by skipping it).
        navigation.recenter(new SkyPosition(83.8, -5.4), 18.0);
        var viewport = new ChartViewport(navigation.state().centre(),
                navigation.state().fieldWidthDegrees(), 900, 700,
                navigation.state().projection());
        var pointer = PanSolver.planeFromPixel(viewport,
                new PixelPoint(700, 250));
        var under = PanSolver.skyFromPlane(viewport, pointer);
        var outcome = navigation.zoomAt(pointer, true, viewport.widthPx(),
                viewport.heightPx());
        require(outcome == ChartViewController.PointerZoomOutcome.ACCEPTED,
                "a pointer zoom in open sky is accepted: " + outcome);
        require(navigation.state().fieldWidthDegrees() == 12.0,
                "and steps 18 to 12 degrees: "
                        + navigation.state().fieldWidthDegrees());
        var after = new ChartViewport(navigation.state().centre(),
                navigation.state().fieldWidthDegrees(), 900, 700,
                navigation.state().projection());
        var stillUnder = PanSolver.skyFromPlane(after,
                PanSolver.planeFromPixel(after, new PixelPoint(700, 250)));
        double adrift = under.separationDegrees(stillUnder);
        require(adrift < 1.0e-9,
                "and the sky stays under the pointer exactly: "
                        + adrift + " degrees adrift");
        System.out.println("navigation journey OK (field sequence"
                + " walked to both bounds, pointer zoom accepted and"
                + " anchored to " + String.format("%.1e", adrift)
                + " degrees)");

        // Grab-to-pan across the RA wrap, WITH a live target, so the
        // atomic clearing is a real transition rather than a
        // restatement of null (sprint review).
        var eastOfZero = Atlas.search().search("alpheratz").get(0);
        navigation.recenter(eastOfZero.position(),
                eastOfZero.regionTitle(), eastOfZero.identity());
        while (navigation.state().fieldWidthDegrees() > 18.0) {
            navigation.zoomIn();
        }
        while (navigation.state().fieldWidthDegrees() < 18.0) {
            navigation.zoomOut();
        }
        require(navigation.state().targetIdentity() != null,
                "the wrap begins on a searched target: "
                        + navigation.state().targetLabel());
        double raBefore = navigation.state().centre().raDegrees();
        require(raBefore < 20.0,
                "just east of RA 0, so a westward drag must cross it: "
                        + raBefore);
        var wrap = new ChartViewport(navigation.state().centre(),
                navigation.state().fieldWidthDegrees(), 900, 700,
                navigation.state().projection());
        require(navigation.pan(
                        PanSolver.skyFromPlane(wrap,
                                PanSolver.planeFromPixel(wrap,
                                        new PixelPoint(700, 350))),
                        PanSolver.planeFromPixel(wrap,
                                new PixelPoint(200, 350))),
                "the chart pans");
        double raAfter = navigation.state().centre().raDegrees();
        require(raAfter > 340.0 && raAfter < 360.0,
                "and crosses RA 0 rather than drifting: " + raBefore
                        + " to " + raAfter);
        require(navigation.state().targetIdentity() == null
                        && navigation.state().targetLabel() == null,
                "the first real pan clears the target and its label"
                        + " together, atomically: identity "
                        + navigation.state().targetIdentity()
                        + ", label " + navigation.state().targetLabel());
        require(Atlas.assembler()
                        .assemble(navigation.state(), 900, 700).title()
                        .matches("\\d+h.*"),
                "so the page titles itself by coordinates instead");

        // Near the pole, both halves of the honest contract: a
        // modest grab follows the hand, and one that would carry
        // past the pole is refused without moving anything.
        navigation.recenter(new SkyPosition(0.0, 85.0), 18.0);
        SkyPosition atPole = navigation.state().centre();
        var polar = new ChartViewport(atPole, 18.0, 900, 700);
        require(navigation.pan(
                        PanSolver.skyFromPlane(polar,
                                PanSolver.planeFromPixel(polar,
                                        new PixelPoint(450, 300))),
                        PanSolver.planeFromPixel(polar,
                                new PixelPoint(450, 380))),
                "a modest grab near the pole follows the hand");
        double poleward = navigation.state().centre().decDegrees();
        require(poleward > 85.5 && poleward < 90.0,
                "moving poleward and staying on the sky: " + poleward);

        navigation.recenter(new SkyPosition(0.0, 85.0), 18.0);
        SkyPosition unmoved = navigation.state().centre();
        var overPole = new ChartViewport(unmoved, 18.0, 900, 700);
        require(!navigation.pan(
                        PanSolver.skyFromPlane(overPole,
                                PanSolver.planeFromPixel(overPole,
                                        new PixelPoint(450, 250))),
                        PanSolver.planeFromPixel(overPole,
                                new PixelPoint(450, 500))),
                "a grab that would carry past the pole is refused");
        require(navigation.state().centre().equals(unmoved),
                "and refusing moves nothing at all: "
                        + navigation.state().centre());
        System.out.println("pan journey OK (crossed RA 0 from "
                + String.format("%.1f", raBefore) + " to "
                + String.format("%.1f", raAfter)
                + ", target cleared; near the pole followed to dec "
                + String.format("%.1f", poleward)
                + " and refused an over-pole grab without drift)");

        // Magnitude, between its promised bounds.
        for (int step = 0; step < 8; step++) {
            navigation.decreaseMagnitudeLimit();
        }
        require(navigation.state().limitingMagnitude() == 4.0,
                "the magnitude limit stops at V 4.0");
        for (int step = 0; step < 8; step++) {
            navigation.increaseMagnitudeLimit();
        }
        require(navigation.state().limitingMagnitude() == 8.0,
                "and at V 8.0");

        // Layers: turning ink off must remove ink, and the
        // identifier layers must be separable.
        navigation.reset();
        ChartOptions bare = new ChartOptions(false, false, false, false,
                false, false, false, false, false);
        int bareInk = ink(page(renderer, navigation, bare));
        require(bareInk < homeInk,
                "every layer off draws less than every layer on: "
                        + bareInk + " < " + homeInk);
        ChartOptions namesOnly = new ChartOptions(true, true, true, true,
                true, true, false, false, true);
        require(ink(page(renderer, navigation, namesOnly)) != homeInk,
                "and the identifier layers are separable");
        System.out.println("chart options journey OK (layers off "
                + bareInk + " ink, all on " + homeInk + ")");

        // The black sky (issue #246): the same page on the other
        // ground must differ for the intended palette pixels while
        // its geometry - the set of non-ground pixels - and the
        // reader's state stay put. The 99.9% bound is the study's
        // measured worst case (155 edge-rounding pixels of 630,000)
        // with room, and a broken palette misses it by miles.
        ChartViewState placeBefore = navigation.state();
        BufferedImage paperPage = page(renderer, navigation,
                ChartOptions.DEFAULTS);
        BufferedImage darkPage = page(renderer, navigation,
                ChartOptions.DEFAULTS.withPalette(
                        juranometria.render.ChartPalette.BLACK_SKY));
        require(!java.util.Arrays.equals(bytes(paperPage),
                        bytes(darkPage)),
                "the black sky draws different ink");
        int paperGround = juranometria.render.ChartPalette.WHITE_PAPER
                .ground().getRGB();
        int darkGround = juranometria.render.ChartPalette.BLACK_SKY
                .ground().getRGB();
        int maskAgree = 0;
        int total = paperPage.getWidth() * paperPage.getHeight();
        for (int y = 0; y < paperPage.getHeight(); y++) {
            for (int x = 0; x < paperPage.getWidth(); x++) {
                if ((paperPage.getRGB(x, y) != paperGround)
                        == (darkPage.getRGB(x, y) != darkGround)) {
                    maskAgree++;
                }
            }
        }
        require(maskAgree >= total * 0.999,
                "the black sky changes ink, never geometry: "
                        + (total - maskAgree) + " mask pixels differ");
        // The commonest pixel, not the centre one: the default page
        // centres on M31, whose pale wash is exactly what sits at
        // the middle - the sky is what dominates the page.
        java.util.Map<Integer, Integer> darkCensus =
                new java.util.HashMap<>();
        for (int y = 0; y < darkPage.getHeight(); y++) {
            for (int x = 0; x < darkPage.getWidth(); x++) {
                darkCensus.merge(darkPage.getRGB(x, y), 1,
                        Integer::sum);
            }
        }
        require(darkCensus.entrySet().stream()
                        .max(java.util.Map.Entry.comparingByValue())
                        .orElseThrow().getKey() == darkGround,
                "the dark page's sky is the black ground");
        require(navigation.state() == placeBefore,
                "and rendering the other ground moved nothing");
        System.out.println("black sky journey OK (mask agreement "
                + (total - maskAgree) + " px short of exact on "
                + total + ", ground black, place untouched)");

        // Persistence and the documented upgrade, through the
        // bundled runtime's own preference backend, on a scratch
        // node so the reader's settings are never involved.
        Preferences scratch = Preferences.userRoot()
                .node("juranometria-packaged-" + System.nanoTime());
        try {
            ChartOptionsStore store = ChartOptionsStore.forNode(scratch);
            store.save(namesOnly);
            scratch.flush();
            require(ChartOptionsStore.forNode(scratch).load()
                            .equals(namesOnly),
                    "a restart reads back the reader's choices");

            Preferences legacy = Preferences.userRoot()
                    .node("juranometria-legacy-" + System.nanoTime());
            try {
                legacy.put("chart.starLabels", "false");
                legacy.flush();
                ChartOptions upgraded =
                        ChartOptionsStore.forNode(legacy).load();
                require(!upgraded.starNames() && !upgraded.bayerLetters()
                                && !upgraded.flamsteedNumbers()
                                && upgraded.equatorialGrid(),
                        "an older store upgrades as documented: one"
                                + " star-text choice governs all three"
                                + " identifier layers, and a key that"
                                + " release never wrote takes its"
                                + " default");
            } finally {
                legacy.removeNode();
            }
        } finally {
            scratch.removeNode();
        }
        System.out.println("persistence and upgrade journey OK"
                + " (through the bundled preference backend)");

        // Point and identify, inside the packaged application
        // (Sprint 19): the reader asks the page what a mark is, and
        // is answered from the catalogue the image carries - no
        // network, no query beyond the page already assembled.
        navigation.reset();
        ChartScene homeScene = Atlas.assembler()
                .assemble(navigation.state(), 900, 700);
        ChartHitTest hitTest = new ChartHitTest(renderer);
        ChartRenderer.DrawnMark aMark = renderer
                .drawnMarks(homeScene, ChartOptions.DEFAULTS).stream()
                .filter(mark -> mark.star() != null)
                .filter(mark -> mark.centre().x() > 100
                        && mark.centre().x() < 800
                        && mark.centre().y() > 100
                        && mark.centre().y() < 600)
                .findFirst().orElseThrow(() -> new IllegalStateException(
                        "the default page draws no reachable star"));
        ChartHitTest.Hit hit = hitTest.at(homeScene, ChartOptions.DEFAULTS,
                aMark.centre().x(), aMark.centre().y());
        require(hit != null && !hit.isEmptySky(),
                "pointing at a drawn star finds it");
        SelectionModel selectionModel = new SelectionModel();
        java.util.List<String> heard = new java.util.ArrayList<>();
        selectionModel.onChange(change -> heard.add(
                change.selection() instanceof Selection.Object object
                        ? object.catalogueId() : "none"));
        selectionModel.select(hit.candidates().get(0));
        require(SelectionDetails.star(homeScene, selectionModel.selection())
                        .isPresent(),
                "and the page can say what it is without a catalogue"
                        + " query");
        require(heard.size() == 2 && heard.get(1).equals(
                        aMark.star().id()),
                "with the shared selection telling its consumers"
                        + " exactly once: " + heard);
        ChartHitTest.Hit chrome = hitTest.at(homeScene,
                ChartOptions.DEFAULTS, -5, 300);
        require(chrome == null, "and the surround is not sky");
        System.out.println("point-and-identify OK (" + aMark.star().id()
                + " identified from the packaged catalogue)");

        // Chart furniture, inside the packaged application (Sprint
        // 20): both options draw through the packaged renderer, and
        // the key's circles come from the same size policy the
        // packaged star pass uses.
        navigation.reset();
        ChartScene furnished = Atlas.assembler()
                .assemble(navigation.state(), 900, 700);
        ChartOptions released = ChartOptions.DEFAULTS;
        require(released.titleBlock() && !released.magnitudeKey(),
                "the packaged release ships the title block on and the"
                        + " magnitude key off");
        int withTitle = ink(page(renderer, navigation, released));
        ChartOptions bareChart = new ChartOptions(released.deepSkyObjects(),
                released.deepSkyLabels(), released.constellationFigures(),
                released.constellationBoundaries(),
                released.constellationNames(), released.starNames(),
                released.bayerLetters(), released.flamsteedNumbers(),
                released.equatorialGrid(), false, false);
        require(ink(page(renderer, navigation, bareChart)) < withTitle,
                "switching the title block off removes ink");
        ChartOptions keyed = new ChartOptions(released.deepSkyObjects(),
                released.deepSkyLabels(), released.constellationFigures(),
                released.constellationBoundaries(),
                released.constellationNames(), released.starNames(),
                released.bayerLetters(), released.flamsteedNumbers(),
                released.equatorialGrid(), true, true);
        require(ink(page(renderer, navigation, keyed)) > withTitle,
                "and switching the magnitude key on adds it");
        double[] keySamples = ChartRenderer.magnitudeKeySamples(
                furnished.limitingMagnitude());
        require(keySamples.length == 3
                        && keySamples[2] == furnished.limitingMagnitude(),
                "the packaged key names this page's own limit: "
                        + java.util.Arrays.toString(keySamples));
        System.out.println("chart furniture OK (title block and"
                + " magnitude key drawn by the packaged renderer,"
                + " key samples " + java.util.Arrays.toString(keySamples)
                + ")");

        // The chart languages, inside the packaged image (Sprint 33,
        // issue #348). build/classes is an intermediate; this is what
        // a reader actually receives, so the packaged boundary is
        // asserted here rather than observed once during development.
        // A packaging change that dropped the pack, or that swept
        // test data into the image, would otherwise reach a reader
        // before anything said so.
        juranometria.geo.SkyNames packaged =
                juranometria.geo.SkyNames.discover();
        require(packaged.chartLanguages().contains("nb-NO"),
                "the packaged image carries the Norwegian chart"
                        + " language: " + packaged.chartLanguages());
        require(!packaged.chartLanguages()
                        .contains("x-juranometria-test"),
                "and carries no test fixture language: "
                        + packaged.chartLanguages());
        require(PackagedAcceptanceMain.class.getResourceAsStream(
                        "/resources/sky-language/nb-NO.manifest") != null,
                "the packed names travel with their provenance, not"
                        + " with provenance left behind in a source"
                        + " tree no reader has");
        require(PackagedAcceptanceMain.class.getResourceAsStream(
                        "/resources/sky-language/"
                                + "x-juranometria-test.tsv") == null,
                "and no fixture data is packaged");
        java.util.Map<String, String> packedLatin =
                new java.util.TreeMap<>();
        for (juranometria.geo.Constellation each
                : juranometria.geo.ConstellationGeography.load()
                        .constellations()) {
            packedLatin.put(each.id(), each.latinName());
        }
        require("Serpens".equals(packedLatin.get("Ser"))
                        && "Corona Australis".equals(
                                packedLatin.get("CrA")),
                "the packaged catalogue carries the corrected IAU"
                        + " names: Ser=" + packedLatin.get("Ser")
                        + ", CrA=" + packedLatin.get("CrA"));
        java.util.Map<String, String> packedNorse =
                packaged.namesFor("nb-NO", packedLatin);
        require(packedNorse.size() == packedLatin.size()
                        && "Skytten".equals(packedNorse.get("Sgr")),
                "and names the whole sky in Norwegian through the"
                        + " packaged classpath: " + packedNorse.size()
                        + " names, Sgr=" + packedNorse.get("Sgr"));
        require(new java.util.ArrayList<>(packedNorse.keySet())
                        .equals(new java.util.ArrayList<>(
                                packedLatin.keySet())),
                "keyed and ordered by identity, unchanged by the"
                        + " language");
        System.out.println("chart languages OK (packaged image offers "
                + packaged.chartLanguages() + ", names "
                + packedNorse.size() + " constellations through its own"
                + " classpath, carries their provenance, and packs no"
                + " test fixture)");

        // The Solar System pack, inside the packaged image (issue
        // #399): the ephemeris excerpt and the leap-second file load
        // through the image's own classpath, verify their checksums,
        // and compute the Sun for a known instant to the exact-era
        // target - the value JPL Horizons gave for the same request.
        juranometria.solar.SolarSystemService solar =
                juranometria.solar.SolarSystemService.load();
        juranometria.solar.SolarSystemService.SunObservation sunSample =
                (juranometria.solar.SolarSystemService.SunObservation)
                        solar.observe(juranometria.solar.SolarSystemService
                                .Body.SUN, new juranometria.sky.Observer(
                                        59.91, 10.75, java.time.Instant.parse(
                                                "2026-06-21T10:00:00Z")));
        double sunOff = sunSample.astrometricJ2000().separationDegrees(
                new juranometria.chart.SkyPosition(89.670160928, 23.433999183))
                * 3600.0;
        require(sunOff < 0.1, "the packaged Sun agrees with Horizons for"
                + " Oslo, 2026-06-21 10:00 UTC, within 0.1 arcsecond: "
                + sunOff);
        require(sunSample.timeConfidence()
                        == juranometria.solar.time.TimeScales.Confidence.EXACT,
                "and that instant is inside the pinned exact-time interval");
        require(PackagedAcceptanceMain.class.getResourceAsStream(
                        "/resources/solar-system/NOTICE-solar-system.md") != null
                        && PackagedAcceptanceMain.class.getResourceAsStream(
                                "/resources/solar-system/PROVENANCE.md") != null,
                "the pack's notice and provenance travel with it");
        // And the Moon (issue #407), from the same pack, for the same
        // instant at sea level - the value Horizons gave for that
        // request - within the same exact-era reading of the sky, plus
        // the parallax cost of Place and Time's UT1 = UTC rule.
        juranometria.solar.SolarSystemService.MoonObservation moonSample =
                (juranometria.solar.SolarSystemService.MoonObservation)
                        solar.observe(juranometria.solar.SolarSystemService
                                .Body.MOON, new juranometria.sky.Observer(
                                        59.91, 10.75, java.time.Instant.parse(
                                                "2026-06-21T10:00:00Z")));
        double moonOff = moonSample.astrometricJ2000().separationDegrees(
                new juranometria.chart.SkyPosition(173.976203549, -0.110981655))
                * 3600.0;
        require(moonOff < 0.3, "the packaged Moon agrees with Horizons for"
                + " Oslo, 2026-06-21 10:00 UTC, within 0.3 arcsecond: "
                + moonOff);
        require(moonSample.phase() == juranometria.solar.SolarSystemService
                        .Phase.WAXING_CRESCENT,
                "and that morning's Moon is a waxing crescent, as it was: "
                        + moonSample.phase());
        require("2".equals(juranometria.solar.SolarSystemPack.load().manifest()
                        .get("pack.version")),
                "the packaged pack is v2, the one with the Moon");
        // The Jovian pack (issue #473), inside the packaged image: both
        // kernels load through the image's own classpath and verify
        // their checksums; Jupiter for the same Oslo instant agrees
        // with Horizons' astrometric row for that request
        // (docs/studies/jovian-system/horizons/named-jupiter-oslo.txt,
        // 2026-Jun-21 10:00, R.A. 119.942516379, DEC 21.025417122) to
        // the exact-era target; and the named triple transit of
        // 2026-12-11 22:45 UTC reads as ruled: Io, Europa and Callisto
        // in front, Ganymede clear.
        juranometria.solar.JovianSystemService jovian =
                juranometria.solar.JovianSystemService.load();
        juranometria.solar.JovianSystemService.JupiterObservation jupiterSample =
                jovian.observeJupiter(new juranometria.sky.Observer(59.91, 10.75,
                        java.time.Instant.parse("2026-06-21T10:00:00Z")));
        double jupiterOff = jupiterSample.astrometricJ2000().separationDegrees(
                new juranometria.chart.SkyPosition(119.942516379, 21.025417122))
                * 3600.0;
        require(jupiterOff < 0.05, "the packaged Jupiter agrees with Horizons for"
                + " Oslo, 2026-06-21 10:00 UTC, within 0.05 arcsecond: " + jupiterOff);
        juranometria.solar.JovianSystemService.Configuration triple =
                jovian.observeMoons(new juranometria.sky.Observer(59.91, 10.75,
                        java.time.Instant.parse("2026-12-11T22:45:00Z")));
        for (juranometria.solar.JovianSystemService.Moon moon : java.util.List.of(
                juranometria.solar.JovianSystemService.Moon.IO,
                juranometria.solar.JovianSystemService.Moon.EUROPA,
                juranometria.solar.JovianSystemService.Moon.CALLISTO)) {
            require(triple.moon(moon).state() == juranometria.solar.JovianSystemService
                    .VisibilityState.IN_FRONT_OF_JUPITER, moon + " is in front of Jupiter"
                    + " at 22:45 UTC on 2026-12-11: " + triple.moon(moon).state());
        }
        require(triple.moon(juranometria.solar.JovianSystemService.Moon.GANYMEDE).state()
                        == juranometria.solar.JovianSystemService.VisibilityState.CLEAR_OF_JUPITER,
                "and Ganymede is clear");
        require(PackagedAcceptanceMain.class.getResourceAsStream(
                        "/resources/jovian-system/NOTICE-jovian-system.md") != null
                        && PackagedAcceptanceMain.class.getResourceAsStream(
                                "/resources/jovian-system/PROVENANCE.md") != null,
                "the Jovian pack's notice and provenance travel with it");
        // The planets pack (issue #501), inside the packaged image: Venus's
        // kernel loads through the image's own classpath and verifies its
        // checksum; Venus for Oslo at the 2026 greatest eastern elongation
        // agrees with Horizons' astrometric row for that request
        // (docs/studies/venus/horizons/named-oslo-299.txt, 2026-Aug-15
        // 06:00, R.A. 186.752756659, DEC -4.447125032) to the exact-era
        // target, near half lit in the evening sky; and the 2012 transit
        // reads in front of the Sun.
        juranometria.solar.VenusService venusService = juranometria.solar.VenusService.load();
        juranometria.solar.VenusService.VenusObservation venusSample = venusService.observe(
                new juranometria.sky.Observer(59.91, 10.75, VENUS_SAMPLE_INSTANT));
        double venusOff = venusSample.astrometricJ2000().separationDegrees(
                new juranometria.chart.SkyPosition(VENUS_SAMPLE_RA, VENUS_SAMPLE_DEC)) * 3600.0;
        require(venusOff < 0.05, "the packaged Venus agrees with Horizons for Oslo,"
                + " 2026-08-15 06:00 UTC, within 0.05 arcsecond: " + venusOff);
        require(venusSample.phase() == juranometria.solar.VenusService.Phase.NEAR_HALF_LIT
                        && venusSample.side() == juranometria.solar.SolarSystemService.Side.EAST_OF_SUN,
                "at its greatest eastern elongation Venus is near half lit in the evening sky: "
                        + venusSample.phase() + ", " + venusSample.side());
        require(venusService.observe(new juranometria.sky.Observer(59.91, 10.75,
                        java.time.Instant.parse("2012-06-06T01:00:00Z"))).phase()
                        == juranometria.solar.VenusService.Phase.IN_FRONT_OF_SUN,
                "the 2012 transit reads in front of the Sun");
        // Mercury (issue #529), the same way from its own file of the pack:
        // Oslo at the 2026 greatest eastern elongation agrees with Horizons'
        // astrometric row (docs/studies/mercury/horizons/elongations-oslo-199.txt,
        // 2026-Feb-19 18:00, R.A. 349.258401325, DEC -3.334449558) to the
        // exact-era target, near half lit in the evening sky; and the 2019
        // transit reads in front of the Sun from Oslo.
        juranometria.solar.MercuryService mercuryService =
                juranometria.solar.MercuryService.load();
        juranometria.solar.MercuryService.MercuryObservation mercurySample =
                mercuryService.observe(new juranometria.sky.Observer(59.91, 10.75,
                        MERCURY_SAMPLE_INSTANT));
        double mercuryOff = mercurySample.astrometricJ2000().separationDegrees(
                new juranometria.chart.SkyPosition(MERCURY_SAMPLE_RA, MERCURY_SAMPLE_DEC))
                * 3600.0;
        require(mercuryOff < 0.05, "the packaged Mercury agrees with Horizons for Oslo,"
                + " 2026-02-19 18:00 UTC, within 0.05 arcsecond: " + mercuryOff);
        require(mercurySample.phase() == juranometria.solar.MercuryService.Phase.NEAR_HALF_LIT
                        && mercurySample.side()
                                == juranometria.solar.SolarSystemService.Side.EAST_OF_SUN,
                "at its greatest eastern elongation Mercury is near half lit in the evening"
                        + " sky: " + mercurySample.phase() + ", " + mercurySample.side());
        require(mercuryService.observe(new juranometria.sky.Observer(59.91, 10.75,
                        java.time.Instant.parse("2019-11-11T15:20:00Z"))).phase()
                        == juranometria.solar.MercuryService.Phase.IN_FRONT_OF_SUN,
                "the 2019 transit reads in front of the Sun");
        require(PackagedAcceptanceMain.class.getResourceAsStream(
                        "/resources/planets/NOTICE-planets.md") != null
                        && PackagedAcceptanceMain.class.getResourceAsStream(
                                "/resources/planets/PROVENANCE.md") != null,
                "the planets pack's notice and provenance travel with it");
        System.out.println("planets pack OK (DE440 Venus, Mercury and Mars excerpts v"
                + juranometria.solar.PlanetsPack.load().manifest().get("pack.version")
                + ", Venus at Oslo within "
                + String.format(java.util.Locale.ROOT, "%.4f", venusOff)
                + " arcsecond of Horizons; near half lit in the evening sky on 2026-08-15;"
                + " the 2012 transit in front of the Sun; Mercury at Oslo within "
                + String.format(java.util.Locale.ROOT, "%.4f", mercuryOff)
                + " arcsecond of Horizons; near half lit in the evening sky on 2026-02-19;"
                + " the 2019 transit in front of the Sun)");
        // The Saturn System pack (issue #575), inside the packaged image: both
        // kernels load through the image's own classpath and verify their
        // checksums; Saturn for Oslo at the named sample row agrees with
        // Horizons' astrometric row (docs/studies/saturn-system/horizons/
        // named-saturn-oslo.txt, 2026-Jun-21 10:00, R.A. 13.179527229,
        // DEC 3.104845694) to the ruled 0.01 arcsecond; and at the card's
        // instant the rings open to the south face, the lit one, with Tethys
        // behind Saturn in its shadow and the other six moons clear.
        juranometria.solar.SaturnSystemService saturnService =
                juranometria.solar.SaturnSystemService.load();
        double saturnOff = saturnService.observeSaturn(new juranometria.sky.Observer(59.91, 10.75,
                        SATURN_SAMPLE_INSTANT)).astrometricJ2000().separationDegrees(
                new juranometria.chart.SkyPosition(SATURN_SAMPLE_RA, SATURN_SAMPLE_DEC)) * 3600.0;
        require(saturnOff < 0.01, "the packaged Saturn agrees with Horizons for Oslo,"
                + " 2026-06-21 10:00 UTC, within 0.01 arcsecond: " + saturnOff);
        juranometria.solar.SaturnSystemService.Configuration saturnCard = saturnService.observeMoons(
                new juranometria.sky.Observer(59.91, 10.75, SATURN_CARD_INSTANT));
        require(saturnCard.saturn().ringOpeningDegrees() < 0.0 && !saturnCard.saturn().unlitFaceSeen(),
                "on 2026-10-05 the rings open to their lit south face: "
                        + saturnCard.saturn().ringOpeningDegrees() + ", "
                        + saturnCard.saturn().sunRingOpeningDegrees());
        for (juranometria.solar.SaturnSystemService.MoonPlace moon : saturnCard.moons()) {
            juranometria.solar.SaturnSystemService.VisibilityState expected =
                    moon.moon() == juranometria.solar.SaturnSystemService.Moon.TETHYS
                            ? juranometria.solar.SaturnSystemService.VisibilityState.BEHIND_SATURN_IN_ITS_SHADOW
                            : juranometria.solar.SaturnSystemService.VisibilityState.CLEAR_OF_SATURN;
            require(moon.state() == expected, "on 2026-10-05 at Oslo " + moon.moon() + " is "
                    + expected + ": " + moon.state());
        }
        require(PackagedAcceptanceMain.class.getResourceAsStream(
                        "/resources/saturn-system/NOTICE-saturn-system.md") != null
                        && PackagedAcceptanceMain.class.getResourceAsStream(
                                "/resources/saturn-system/PROVENANCE.md") != null,
                "the Saturn System pack's notice and provenance travel with it");
        System.out.println("saturn system pack OK (SAT441 excerpts v"
                + saturnService.pack().manifest().get("pack.version") + ", Saturn at Oslo within "
                + String.format(java.util.Locale.ROOT, "%.4f", saturnOff)
                + " arcsecond of Horizons; on 2026-10-05 the rings open "
                + String.format(java.util.Locale.ROOT, "%.2f", -saturnCard.saturn().ringOpeningDegrees())
                + " degrees to the lit south face, Tethys behind Saturn in its shadow, six moons clear)");
        // Mars and its moons (issue #602), inside the packaged image: the
        // planets pack's third kernel and the Mars System pack load through
        // the image's own classpath and verify their checksums; Mars for Oslo
        // at the study's "today" agrees with Horizons' astrometric row to the
        // ruled 0.01 arcsecond; Phobos is behind Mars and in its shadow where
        // Horizons codes it U; and the moons' exclusive end refuses the last
        // civil seconds of 2049 by name (#601, M-7a with the amendment).
        juranometria.solar.MarsService marsService = juranometria.solar.MarsService.load();
        double marsOff = marsService.observe(new juranometria.sky.Observer(59.91, 10.75,
                        MARS_SAMPLE_INSTANT)).astrometricJ2000().separationDegrees(
                new juranometria.chart.SkyPosition(MARS_SAMPLE_RA, MARS_SAMPLE_DEC)) * 3600.0;
        require(marsOff < 0.01, "the packaged Mars agrees with Horizons for Oslo,"
                + " 2026-10-25 12:00 UTC, within 0.01 arcsecond: " + marsOff);
        juranometria.solar.MarsService.VisibilityState phobosState = marsService
                .observeMoonsGeocentric(PHOBOS_ECLIPSE_INSTANT)
                .moon(juranometria.solar.MarsService.Moon.PHOBOS).state();
        require(phobosState == juranometria.solar.MarsService.VisibilityState.BEHIND_MARS_IN_ITS_SHADOW,
                "on 2018-07-26 12:30 UTC Phobos is behind Mars in its shadow: " + phobosState);
        require(marsService.moonsAnswerAt(java.time.Instant.parse("2049-12-31T23:58:00Z"))
                        && !marsService.moonsAnswerAt(java.time.Instant.parse("2049-12-31T23:59:30Z")),
                "the moons answer to the exclusive 2050-01-01 TDB boundary and not past it");
        require(PackagedAcceptanceMain.class.getResourceAsStream(
                        "/resources/mars-system/NOTICE-mars-system.md") != null
                        && PackagedAcceptanceMain.class.getResourceAsStream(
                                "/resources/mars-system/PROVENANCE.md") != null,
                "the Mars System pack's notice and provenance travel with it");
        System.out.println("mars system pack OK (MAR099 excerpt v"
                + juranometria.solar.MarsSystemPack.load().manifest().get("pack.version")
                + ", Mars at Oslo within "
                + String.format(java.util.Locale.ROOT, "%.4f", marsOff)
                + " arcsecond of Horizons; Phobos behind Mars in its shadow on 2018-07-26;"
                + " the moons refused from the TDB boundary on 2049-12-31)");
        // Uranus and its moons (issue #634), inside the packaged image: the
        // Uranus System pack loads through the image's own classpath and
        // verifies its checksums; Uranus for Oslo at the study's "today"
        // agrees with Horizons' astrometric row to the ruled 0.01 arcsecond
        // (#633, U-1a: the DE442 barycentre); Miranda is behind Uranus in its
        // shadow where Horizons codes it U; and the moons refuse before 2000
        // while Uranus answers (U-6a).
        juranometria.solar.UranusService uranusService = juranometria.solar.UranusService.load();
        double uranusOff = uranusService.observe(new juranometria.sky.Observer(59.91, 10.75,
                        URANUS_SAMPLE_INSTANT)).astrometricJ2000().separationDegrees(
                new juranometria.chart.SkyPosition(URANUS_SAMPLE_RA, URANUS_SAMPLE_DEC)) * 3600.0;
        require(uranusOff < 0.01, "the packaged Uranus agrees with Horizons for Oslo,"
                + " 2026-10-27 12:00 UTC, within 0.01 arcsecond: " + uranusOff);
        juranometria.solar.UranusService.MoonPlace miranda = uranusService
                .observeMoons(new juranometria.sky.Observer(59.91, 10.75, MIRANDA_ECLIPSE_INSTANT))
                .moon(juranometria.solar.UranusService.Moon.MIRANDA);
        require(miranda.sphericalDiscRelation() == juranometria.solar.UranusService.DiscRelation.BEHIND
                        && miranda.sphericalShadowRelation()
                                == juranometria.solar.UranusService.ShadowRelation.IN_SHADOW,
                "on 2005-03-19 00:00 UTC at Oslo Miranda is behind Uranus in its shadow: "
                        + miranda.sphericalDiscRelation() + ", " + miranda.sphericalShadowRelation());
        require(!uranusService.moonsAnswerAt(java.time.Instant.parse("1999-12-31T23:59:59Z"))
                        && uranusService.observe(new juranometria.sky.Observer(59.91, 10.75,
                                java.time.Instant.parse("1999-12-31T23:59:59Z"))).distanceKm() > 0.0,
                "before 2000 the moons refuse and Uranus answers");
        require(PackagedAcceptanceMain.class.getResourceAsStream(
                        "/resources/uranus-system/NOTICE-uranus-system.md") != null
                        && PackagedAcceptanceMain.class.getResourceAsStream(
                                "/resources/uranus-system/PROVENANCE.md") != null,
                "the Uranus System pack's notice and provenance travel with it");
        System.out.println("uranus system pack OK (URA182.21 and DE442 excerpts v"
                + juranometria.solar.UranusSystemPack.load().manifest().get("pack.version")
                + ", Uranus at Oslo within "
                + String.format(java.util.Locale.ROOT, "%.4f", uranusOff)
                + " arcsecond of Horizons; Miranda behind Uranus in its shadow on 2005-03-19;"
                + " the moons refused before 2000, Uranus answering)");
        // Neptune, Triton and Nereid (issue #655), inside the packaged image:
        // the Neptune System pack loads through the image's own classpath and
        // verifies its checksums; Neptune for Oslo at the study's "today"
        // agrees with Horizons' astrometric row to the ruled 0.01 arcsecond
        // (#654, N-1a: the DE442 barycentre); Triton is behind Neptune in its
        // shadow where Horizons codes it U; and the moons refuse before 2000
        // while Neptune answers (N-6a).
        juranometria.solar.NeptuneService neptuneService = juranometria.solar.NeptuneService.load();
        double neptuneOff = neptuneService.observe(new juranometria.sky.Observer(59.91, 10.75,
                        NEPTUNE_SAMPLE_INSTANT)).astrometricJ2000().separationDegrees(
                new juranometria.chart.SkyPosition(NEPTUNE_SAMPLE_RA, NEPTUNE_SAMPLE_DEC)) * 3600.0;
        require(neptuneOff < 0.01, "the packaged Neptune agrees with Horizons for Oslo,"
                + " 2026-10-29 12:00 UTC, within 0.01 arcsecond: " + neptuneOff);
        juranometria.solar.NeptuneService.MoonPlace triton = neptuneService
                .observeMoons(new juranometria.sky.Observer(59.91, 10.75, TRITON_ECLIPSE_INSTANT))
                .moon(juranometria.solar.NeptuneService.Moon.TRITON);
        require(triton.sphericalDiscRelation() == juranometria.solar.NeptuneService.DiscRelation.BEHIND
                        && triton.sphericalShadowRelation()
                                == juranometria.solar.NeptuneService.ShadowRelation.IN_SHADOW,
                "on 2044-09-26 00:00 UTC at Oslo Triton is behind Neptune in its shadow: "
                        + triton.sphericalDiscRelation() + ", " + triton.sphericalShadowRelation());
        require(!neptuneService.moonsAnswerAt(java.time.Instant.parse("1999-12-31T23:59:59Z"))
                        && neptuneService.observe(new juranometria.sky.Observer(59.91, 10.75,
                                java.time.Instant.parse("1999-12-31T23:59:59Z"))).distanceKm() > 0.0,
                "before 2000 the moons refuse and Neptune answers");
        require(PackagedAcceptanceMain.class.getResourceAsStream(
                        "/resources/neptune-system/NOTICE-neptune-system.md") != null
                        && PackagedAcceptanceMain.class.getResourceAsStream(
                                "/resources/neptune-system/PROVENANCE.md") != null,
                "the Neptune System pack's notice and provenance travel with it");
        // The meteor-shower pack (#716), inside the packaged image: the nine
        // showers of the named edition under the IMO's credit, its notice
        // beside it, and the one clock time the calendar prints - the
        // Quadrantid maximum "shortly after 03h UT" on 4 January 2027 (IMO
        // Meteor Shower Calendar 2027, p. 3; restated once from
        // MeteorShowerAccuracyTest) - found where the packaged Sun reaches the
        // listed solar longitude.
        juranometria.meteor.MeteorShowerPack meteorPack = juranometria.meteor.MeteorShowerPack.load();
        juranometria.meteor.MeteorShowers meteorShowers = new juranometria.meteor.MeteorShowers(
                meteorPack, solar::solarLongitudeJ2000Degrees);
        require(meteorShowers.showers().size() == 9
                        && "IMO Meteor Shower Calendar 2027".equals(meteorPack.edition())
                        && "Source: International Meteor Organization (IMO) \u2013 www.imo.net"
                                .equals(meteorPack.credit()),
                "the meteor-shower pack holds nine showers of the named edition under the IMO's credit: "
                        + meteorShowers.showers().size() + ", " + meteorPack.edition() + ", "
                        + meteorPack.credit());
        java.time.Instant quadrantidMaximum = meteorShowers.nominalMaximumAtOrAfter(
                meteorShowers.shower("QUA").orElseThrow(),
                java.time.Instant.parse("2027-01-01T00:00:00Z")).orElseThrow();
        require(quadrantidMaximum.isAfter(java.time.Instant.parse("2027-01-04T03:00:00Z"))
                        && quadrantidMaximum.isBefore(java.time.Instant.parse("2027-01-04T04:00:00Z")),
                "the Quadrantids' nominal maximum of 2027 falls shortly after 03h UT on 4 January: "
                        + quadrantidMaximum);
        require(PackagedAcceptanceMain.class.getResourceAsStream(
                        "/resources/meteor-showers/NOTICE-meteor-showers.md") != null,
                "the meteor-shower pack's notice travels with it");
        System.out.println("meteor shower pack OK (" + meteorPack.edition()
                + ", nine showers; the Quadrantids' nominal maximum of 2027 at "
                + quadrantidMaximum.truncatedTo(java.time.temporal.ChronoUnit.MINUTES) + ")");
        System.out.println("neptune system pack OK (NEP098 and DE442 excerpts v"
                + juranometria.solar.NeptuneSystemPack.load().manifest().get("pack.version")
                + ", Neptune at Oslo within "
                + String.format(java.util.Locale.ROOT, "%.4f", neptuneOff)
                + " arcsecond of Horizons; Triton behind Neptune in its shadow on 2044-09-26;"
                + " the moons refused before 2000, Neptune answering)");
        System.out.println("jovian system pack OK (JUP365 excerpts v"
                + jovian.pack().manifest().get("pack.version") + ", Jupiter at Oslo within "
                + String.format(java.util.Locale.ROOT, "%.4f", jupiterOff)
                + " arcsecond of Horizons; the 2026-12-11 22:45 UTC triple transit reads"
                + " Io, Europa and Callisto in front, Ganymede clear)");
        System.out.println("solar system pack OK (DE440 excerpt v2 "
                + solar.timeScales().exactFrom() + " exact until "
                + solar.timeScales().exactUntil() + ", Sun at Oslo within "
                + String.format(java.util.Locale.ROOT, "%.4f", sunOff)
                + " arcsecond of Horizons, Moon within "
                + String.format(java.util.Locale.ROOT, "%.4f", moonOff) + ")");

        // The five deep-sky families, inside the packaged image: each
        // one hides its own marks and nobody else's, the master
        // governs all five, and the family flags round-trip through
        // the packaged preference store (Sprint 21, issue #185).
        // No one page draws all five, so two do: Sagittarius carries
        // the clusters, nebulae and planetaries, Orion the galaxies.
        // Each family is then hidden on the page that actually draws
        // it, because hiding what was not there proves nothing.
        java.util.List<ChartScene> pages = java.util.List.of(
                Atlas.assembler().assemble(new ChartViewState(
                        new SkyPosition(271.0, -24.0), 18.0, 8.0, null,
                        null), 900, 700),
                Atlas.assembler().assemble(new ChartViewState(
                        new SkyPosition(83.8, 0.0), 18.0, 8.0, null, null),
                        900, 700));
        java.util.List<String> hidden = new java.util.ArrayList<>();
        for (juranometria.render.SymbolFamily family
                : juranometria.render.SymbolFamily.values()) {
            ChartScene crowded = pages.get(0);
            for (ChartScene page : pages) {
                if (marksByFamily(renderer, page, released)
                        .getOrDefault(family.name(), 0)
                        > marksByFamily(renderer, crowded, released)
                                .getOrDefault(family.name(), 0)) {
                    crowded = page;
                }
            }
            java.util.Map<String, Integer> withAll =
                    marksByFamily(renderer, crowded, released);
            java.util.Map<String, Integer> without = marksByFamily(renderer,
                    crowded, released.withFamily(family, false));
            // The searched target is exempt and stays drawn, so what
            // must go is every OTHER mark of that family. These two
            // pages were reached by moving to a place and carry no
            // target, so nothing here is exempt and the expected
            // count is zero; the exemption itself is proved below, on
            // a page a search put a target on.
            int survivors = without.getOrDefault(family.name(), 0);
            int exempt = targetOf(renderer, crowded,
                    released.withFamily(family, false), family);
            require(survivors == exempt,
                    family + " switched off left " + survivors
                            + " marks where only " + exempt
                            + " target was exempt");
            for (juranometria.render.SymbolFamily other
                    : juranometria.render.SymbolFamily.values()) {
                if (other != family) {
                    require(withAll.getOrDefault(other.name(), 0)
                                    == without.getOrDefault(other.name(), 0),
                            "switching off " + family + " changed "
                                    + other);
                }
            }
            require(withAll.getOrDefault(family.name(), 0) > 0,
                    "the page must draw " + family + " before hiding"
                            + " it can prove anything");
            hidden.add(family.canonicalName() + " "
                    + withAll.getOrDefault(family.name(), 0) + "\u2192"
                    + survivors);
        }
        Preferences familyNode = Preferences.userRoot()
                .node("juranometria-acceptance-families");
        try {
            ChartOptionsStore familyStore =
                    ChartOptionsStore.forNode(familyNode);
            ChartOptions chosen = released.withFamily(
                    juranometria.render.SymbolFamily.NEBULAE, false);
            familyStore.save(chosen);
            require(ChartOptionsStore.forNode(familyNode).load()
                            .equals(chosen),
                    "a family choice round-trips through the packaged"
                            + " preference store");
            // A store from before the families existed upgrades into
            // the chart it already had.
            familyNode.remove("chart.galaxies");
            familyNode.remove("chart.openClusters");
            familyNode.remove("chart.globularClusters");
            familyNode.remove("chart.nebulae");
            familyNode.remove("chart.planetaryNebulae");
            ChartOptions upgraded =
                    ChartOptionsStore.forNode(familyNode).load();
            for (juranometria.render.SymbolFamily family
                    : juranometria.render.SymbolFamily.values()) {
                require(upgraded.family(family),
                        "a 1.2.0 store upgrades with " + family + " on");
            }
        } finally {
            familyNode.removeNode();
        }
        // A hidden family really changes the page the packaged
        // renderer draws, not merely a list it publishes.
        juranometria.render.SymbolFamily hiddenFamily =
                juranometria.render.SymbolFamily.NEBULAE;
        ChartScene nebulous = pages.get(0);
        byte[] withNebulae = bytes(renderer.renderToImage(nebulous,
                released));
        byte[] withoutNebulae = bytes(renderer.renderToImage(nebulous,
                released.withFamily(hiddenFamily, false)));
        require(!java.util.Arrays.equals(withNebulae, withoutNebulae),
                "hiding a family changes the packaged page's pixels");
        require(ink(renderer.renderToImage(nebulous,
                        released.withFamily(hiddenFamily, false)))
                        < ink(renderer.renderToImage(nebulous, released)),
                "and takes ink away rather than adding it");

        // The searched symbol-less type, through the packaged search:
        // found, recentred, titled, and given no invented mark.
        juranometria.chart.DeepSkyObject symbolless =
                nebulous.deepSkyObjects().stream()
                .filter(dso -> !ChartRenderer.hasSymbol(dso))
                .findFirst().orElseThrow(() -> new IllegalStateException(
                        "no symbol-less object on the study page"));
        java.util.List<juranometria.search.SearchResult> found =
                Atlas.search().search(symbolless.id());
        require(found.size() == 1,
                "the packaged search finds a symbol-less object"
                        + " unambiguously: " + symbolless.id() + " gave "
                        + found.size() + " results");
        // The result is driven into navigation through the production
        // policy the search field itself uses, rather than the
        // expected page being rebuilt here from the object already in
        // hand - which would have passed even if choosing a result
        // recentred on the wrong place or lost the identity between
        // search and navigation (sprint review, P1).
        juranometria.ui.ChartViewController searched =
                new juranometria.ui.ChartViewController(
                        Atlas.assembler()::fits);
        require(juranometria.ui.SearchNavigation.apply(found.get(0),
                        Atlas.assembler(), searched, null)
                        != juranometria.ui.SearchNavigation.Outcome.NO_FIT,
                "and the packaged coverage reaches it");
        ChartViewState reached = searched.state();
        require(Math.abs(reached.centre().raDegrees()
                        - symbolless.position().raDegrees()) < 1e-6
                        && Math.abs(reached.centre().decDegrees()
                                - symbolless.position().decDegrees()) < 1e-6,
                "the search recentred on it: " + reached.centre());
        require(symbolless.id().equals(reached.targetIdentity()),
                "carrying its identity from search into navigation: "
                        + reached.targetIdentity());
        require(found.get(0).regionTitle().equals(reached.targetLabel()),
                "and titling the page by the name the search gave: "
                        + reached.targetLabel());
        ChartScene centred = Atlas.assembler().assemble(reached, 900, 700);
        require(renderer.drawnMarks(centred, released).stream()
                        .noneMatch(mark -> mark.deepSky() != null
                                && mark.deepSky().id()
                                        .equals(symbolless.id())),
                "and the packaged renderer invents no mark for it");

        // And the exemption, on a page that carries a target because
        // the reader asked for one. This used to be proved on the
        // home page, whose own galaxy stayed drawn with galaxies
        // hidden - but opening at Andromeda is not a reader asking
        // for M31, and a page's subject is true however the switches
        // stand (#341). The privilege belongs to the search, so the
        // search is what is driven here, through the same production
        // policy the search field uses.
        ChartOptions noGalaxies = released.withFamily(
                juranometria.render.SymbolFamily.GALAXIES, false);
        var foundGalaxy = Atlas.search().search(ANDROMEDA_ID);
        require(!foundGalaxy.isEmpty(),
                "the packaged search finds " + ANDROMEDA_ID);
        juranometria.ui.ChartViewController asked =
                new juranometria.ui.ChartViewController(
                        Atlas.assembler()::fits);
        require(juranometria.ui.SearchNavigation.apply(foundGalaxy.get(0),
                        Atlas.assembler(), asked, null)
                        != juranometria.ui.SearchNavigation.Outcome.NO_FIT,
                "and the packaged coverage reaches it");
        ChartScene searchedFor = Atlas.assembler()
                .assemble(asked.state(), 900, 700);
        require(ANDROMEDA_ID.equals(searchedFor.targetIdentity()),
                "the search carried its identity onto the page: "
                        + searchedFor.targetIdentity());
        require(targetOf(renderer, searchedFor, released,
                        juranometria.render.SymbolFamily.GALAXIES) == 1,
                "the page draws it before hiding galaxies can prove"
                        + " anything");
        require(targetOf(renderer, searchedFor, noGalaxies,
                        juranometria.render.SymbolFamily.GALAXIES) == 1,
                "the searched target survives its family being hidden");

        // The other direction, which is the defect #341 removes: the
        // page a reader opens at claims nothing, so the same galaxy
        // in the same place obeys the switches they saved.
        require(furnished.targetIdentity() == null,
                "the opening page claims no target: "
                        + furnished.targetIdentity());
        require(renderer.drawnMarks(furnished, released).stream()
                        .anyMatch(mark -> mark.deepSky() != null
                                && ANDROMEDA_ID.equals(
                                        mark.deepSky().id())),
                "it draws Andromeda with galaxies on, so hiding them"
                        + " can prove something");
        require(renderer.drawnMarks(furnished, noGalaxies).stream()
                        .noneMatch(mark -> mark.deepSky() != null
                                && ANDROMEDA_ID.equals(
                                        mark.deepSky().id())),
                "and a reader who hid galaxies is shown none of them"
                        + " on the page they open at");
        System.out.println("deep-sky families OK (" + String.join(", ",
                hidden) + ", each leaving the others untouched; a"
                + " hidden family changes the drawn page; a searched"
                + " target still drawn with its own family hidden,"
                + " where the same galaxy on the unasked-for opening"
                + " page is not; symbol-less " + symbolless.id()
                + " found, centred and titled with no invented mark)");

        // Home: the journey ends on the page it started from,
        // rendered identically.
        navigation.reset();
        require(java.util.Arrays.equals(
                        bytes(page(renderer, navigation,
                                ChartOptions.DEFAULTS)),
                        bytes(homePage)),
                "Home returns to the reviewed default page, pixel for"
                        + " pixel");
        System.out.println("reader journey OK (ends on the reviewed"
                + " default page)");

        exportJourney(navigation);
        exportOnPaperJourney();
        bookmarkFieldsJourney();
        folderTableJourney();
        observedObjectsJourney();
    }

    /**
     * Folder-defined bookmark fields (Sprint 63, issue #752), through the
     * library as the application opens it, in a folder of its own: a
     * library without fields is written as format 1; the first field makes
     * it format 2; text entered for a link, an exposure and a filter comes
     * back after a restart, keeps its labels when the folder that gave the
     * fields is deleted, and an export restored gives the same document
     * byte for byte. Only a web address may be opened, and nothing is.
     * Whether a platform's browser opens is for a hand to try: this run has
     * no display, and Java offers no browser without one.
     */
    private static void bookmarkFieldsJourney() throws Exception {
        java.nio.file.Path folder = java.nio.file.Files.createTempDirectory(
                "juranometria-fields-acceptance");
        try {
            java.nio.file.Path document = folder.resolve("bookmarks.json");
            juranometria.bookmark.BookmarkLibrary library =
                    juranometria.bookmark.DocumentBookmarkLibrary.open(
                            folder, AppInfo.version());
            String root = juranometria.bookmark.BookmarkLibrary.ROOT;
            String imaging = library.addFolder(root, 0, "Imaging");
            require(java.nio.file.Files.readString(document)
                            .contains("\"version\": 1,"),
                    "a library without fields is kept in format 1");
            java.util.List<juranometria.bookmark.BookmarkLibrary.FieldDraft>
                    drafts = new java.util.ArrayList<>();
            String[][] wanted = {{"Image link", "link"},
                    {"Exposure", "text"}, {"Filter", "text"}};
            for (String[] field : wanted) {
                drafts.add(new juranometria.bookmark.BookmarkLibrary
                        .FieldDraft(java.util.Optional.empty(), field[0],
                                field[1]));
            }
            library.updateFolder(imaging, "Imaging", root, drafts, library.version(imaging));
            require(java.nio.file.Files.readString(document)
                            .contains("\"version\": 2,"),
                    "the first field makes the library format 2");
            String[] entered = {"https://example.org/ngc-6888.jpg",
                    "180 \u00d7 120 s", "H\u03b1 + OIII"};
            java.util.List<juranometria.bookmark.FieldValue> values =
                    new java.util.ArrayList<>();
            java.util.List<juranometria.bookmark.FieldDefinition> fields =
                    fieldsOf(library, imaging);
            for (int i = 0; i < entered.length; i++) {
                values.add(new juranometria.bookmark.FieldValue(
                        fields.get(i).id(), entered[i]));
            }
            String id = library.add(imaging, 0,
                    new juranometria.bookmark.BookmarkLibrary.Draft(
                            "Crescent Nebula",
                            new juranometria.bookmark.SavedView(303.027292,
                                    38.354944, 2),
                            java.util.List.of(), java.util.Optional.empty(),
                            java.util.Optional.empty(),
                            java.util.Optional.empty(),
                            java.util.Optional.empty(), values));
            String saved = java.nio.file.Files.readString(document);

            juranometria.bookmark.BookmarkLibrary again =
                    juranometria.bookmark.DocumentBookmarkLibrary.open(
                            folder, AppInfo.version());
            require(valuesOf(again, id).equals(values),
                    "the next start reads the entered text: "
                            + valuesOf(again, id));
            java.nio.file.Path export = folder.resolve("export.json");
            again.exportTo(export);
            again.removeFolder(imaging, juranometria.bookmark
                    .BookmarkLibrary.Contents.KEEP);
            for (int i = 0; i < entered.length; i++) {
                juranometria.bookmark.FieldValue kept =
                        valuesOf(again, id).get(i);
                require(kept.value().equals(entered[i])
                                && kept.last().orElseThrow().name()
                                        .equals(wanted[i][0]),
                        "the text stays, with its label, when the folder"
                                + " goes: " + kept);
            }
            again.restoreFrom(export);
            require(java.nio.file.Files.readString(document).equals(saved),
                    "an export restored is the same document");

            require(juranometria.ui.bookmark.Links.address(entered[0])
                            .isPresent()
                            && juranometria.ui.bookmark.Links
                                    .address("file:///tmp/a.jpg").isEmpty(),
                    "only a web address may be opened");
            System.out.println("bookmark fields OK (format 1 until the first"
                    + " field, then 2; link, exposure and filter read back,"
                    + " kept with their labels when the folder went, and"
                    + " restored byte for byte; no link opened)");
        } finally {
            try (var files = java.nio.file.Files.walk(folder)) {
                for (java.nio.file.Path p : files.sorted(
                        java.util.Comparator.reverseOrder()).toList()) {
                    java.nio.file.Files.deleteIfExists(p);
                }
            }
        }
    }

    /**
     * Objects inside an observation (Sprint 65, issue #766, ruled on #765),
     * through the library as the application opens it, in a folder of its
     * own: a bookmark without a place refuses an object and the library
     * stays format 2; the first object makes it format 3; an object comes
     * back after a restart, reads its time, its place and the fields it has
     * no text for from its observation, and sees a correction of the
     * observation's time; the folder table lists objects only when asked;
     * the library stays format 3 when the last object is removed; and an
     * export made before the first object restores format 2.
     */
    private static void observedObjectsJourney() throws Exception {
        java.nio.file.Path folder = java.nio.file.Files.createTempDirectory(
                "juranometria-objects-acceptance");
        try {
            java.nio.file.Path document = folder.resolve("bookmarks.json");
            juranometria.bookmark.BookmarkLibrary library =
                    juranometria.bookmark.DocumentBookmarkLibrary.open(
                            folder, AppInfo.version());
            String root = juranometria.bookmark.BookmarkLibrary.ROOT;
            String imaging = library.addFolder(root, 0, "Imaging");
            library.updateFolder(imaging, "Imaging", root, java.util.List.of(
                    new juranometria.bookmark.BookmarkLibrary.FieldDraft(
                            java.util.Optional.empty(), "Image link", "link"),
                    new juranometria.bookmark.BookmarkLibrary.FieldDraft(
                            java.util.Optional.empty(), "Notes on object",
                            "text")), library.version(imaging));
            String link = fieldsOf(library, imaging).get(0).id();
            String notes = fieldsOf(library, imaging).get(1).id();
            juranometria.bookmark.Subject cluster =
                    new juranometria.bookmark.Subject(
                            juranometria.bookmark.Subject.Kind.DEEP_SKY,
                            "NGC 6205");
            juranometria.bookmark.Subject galaxy =
                    new juranometria.bookmark.Subject(
                            juranometria.bookmark.Subject.Kind.DEEP_SKY,
                            "NGC 6207");
            java.util.Optional<juranometria.bookmark.ChartTime> when =
                    java.util.Optional.of(new juranometria.bookmark.ChartTime(
                            java.time.Instant.parse("2027-05-14T22:30:00Z"),
                            juranometria.bookmark.ChartTime.Purpose
                                    .OBSERVATION));
            juranometria.bookmark.Place place =
                    new juranometria.bookmark.Place(59.913, 10.752);
            java.util.List<juranometria.bookmark.FieldValue> photo =
                    java.util.List.of(new juranometria.bookmark.FieldValue(
                            link, "https://example.org/m13-wide.jpg"));
            juranometria.bookmark.SavedView wide =
                    new juranometria.bookmark.SavedView(250.423458,
                            36.461306, 2);
            String observation = library.add(imaging, 0,
                    new juranometria.bookmark.BookmarkLibrary.Draft(
                            "M 13, wide field", wide,
                            java.util.List.of(cluster),
                            java.util.Optional.of(cluster), when,
                            java.util.Optional.of(place),
                            java.util.Optional.empty(), photo));
            String placeless = library.add(imaging, 1,
                    new juranometria.bookmark.BookmarkLibrary.Draft(
                            "Andromeda, wide", wide, java.util.List.of(),
                            java.util.Optional.empty(), when,
                            java.util.Optional.empty(),
                            java.util.Optional.empty(), java.util.List.of()));
            java.nio.file.Path export = folder.resolve("before-objects.json");
            library.exportTo(export);
            String before = java.nio.file.Files.readString(document);
            juranometria.bookmark.BookmarkLibrary.ObjectDraft little =
                    new juranometria.bookmark.BookmarkLibrary.ObjectDraft(
                            "The little galaxy",
                            new juranometria.bookmark.SavedView(250.765625,
                                    36.832417, 1),
                            java.util.Optional.of(galaxy),
                            java.util.Optional.empty(),
                            java.util.List.of(
                                    new juranometria.bookmark.FieldValue(
                                            notes, "spindle")));
            boolean refused = false;
            try {
                library.addObject(placeless, 0, little);
            } catch (IllegalArgumentException | IllegalStateException no) {
                refused = true;
            }
            require(refused && java.nio.file.Files.readString(document)
                            .equals(before) && before.contains(
                                    "\"version\": 2,"),
                    "a bookmark without a place holds no object, and the"
                            + " library stays format 2");
            String object = library.addObject(observation, 0, little);
            require(java.nio.file.Files.readString(document)
                            .contains("\"version\": 3,"),
                    "the first object makes the library format 3");

            juranometria.bookmark.BookmarkLibrary again =
                    juranometria.bookmark.DocumentBookmarkLibrary.open(
                            folder, AppInfo.version());
            juranometria.bookmark.Library.Held held = heldOf(again, object);
            juranometria.bookmark.Node.Bookmark opens =
                    held.object().opening(held.observation());
            require(opens.time().equals(when)
                            && opens.place().equals(
                                    java.util.Optional.of(place))
                            && opens.primary().equals(
                                    java.util.Optional.of(galaxy))
                            && opens.subjects().equals(
                                    java.util.List.of(galaxy))
                            && opens.view().equals(little.view()),
                    "the next start reads the object at its observation's"
                            + " time and place, in its own view, with its"
                            + " own target: " + opens);
            require(held.object().shown(held.observation()).equals(
                            java.util.List.of(little.values().get(0),
                                    photo.get(0))),
                    "the object shows its own text and the observation's"
                            + " link: "
                            + held.object().shown(held.observation()));
            java.util.Optional<juranometria.bookmark.ChartTime> later =
                    java.util.Optional.of(new juranometria.bookmark.ChartTime(
                            java.time.Instant.parse("2027-05-14T23:05:00Z"),
                            juranometria.bookmark.ChartTime.Purpose
                                    .OBSERVATION));
            again.update(observation,
                    new juranometria.bookmark.BookmarkLibrary.Draft(
                            "M 13, wide field", wide,
                            java.util.List.of(cluster),
                            java.util.Optional.of(cluster), later,
                            java.util.Optional.of(place),
                            java.util.Optional.empty(), photo), again.version(observation));
            held = heldOf(again, object);
            require(held.object().opening(held.observation()).time()
                            .equals(later),
                    "a corrected observation time is the object's too");

            String[] rows = new String[2];
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                juranometria.ui.bookmark.BookmarksPanel tab =
                        new juranometria.ui.bookmark.BookmarksPanel(
                                juranometria.ui.language.InterfaceText
                                        .forLanguage("en"), again,
                                new juranometria.ui.bookmark.BookmarksPanel
                                        .Host() {
                                    @Override
                                    public juranometria.ui.bookmark
                                            .BookmarkOpener.Report open(
                                            juranometria.bookmark.Node
                                                    .Bookmark bookmark) {
                                        throw new IllegalStateException(
                                                "a row opens nothing");
                                    }

                                    @Override
                                    public juranometria.ui.bookmark
                                            .BookmarkCapture.Proposal now() {
                                        throw new IllegalStateException();
                                    }
                                }, juranometria.bookmark.Subject::id);
                rows[0] = juranometria.ui.bookmark.FolderTable
                        .textForStudy(tab.tableForStudy(imaging, null));
                rows[1] = juranometria.ui.bookmark.FolderTable
                        .textForStudy(tab.tableWithObjectsForStudy(imaging,
                                null));
            });
            String head = "\tTime (UTC)\tTime is\tFolder\tMain object"
                    + "\tImage link\tNotes on object\n";
            String m13 = "\t2027-05-14 23:05\tObservation\t\tNGC 6205"
                    + "\thttps://example.org/m13-wide.jpg\t\n";
            String andromeda = "Andromeda, wide\t2027-05-14 22:30"
                    + "\tObservation\t\t\t\t\n";
            require(rows[0].equals("Title" + head + "M 13, wide field" + m13
                            + andromeda),
                    "the folder table is one row to a bookmark until asked: "
                            + rows[0]);
            require(rows[1].equals("Title\tIn observation" + head
                            + "M 13, wide field\t" + m13
                            + "The little galaxy\tM 13, wide field"
                            + "\t2027-05-14 23:05\tObservation\t\tNGC 6207"
                            + "\thttps://example.org/m13-wide.jpg\tspindle\n"
                            + "Andromeda, wide\t\t2027-05-14 22:30"
                            + "\tObservation\t\t\t\t\n"),
                    "asked, the table lists the object beneath its"
                            + " observation: " + rows[1]);

            again.removeObject(object);
            require(java.nio.file.Files.readString(document)
                            .contains("\"version\": 3,"),
                    "the library stays format 3 after its last object");
            again.restoreFrom(export);
            require(java.nio.file.Files.readString(document).equals(before),
                    "an export made before the first object restores the"
                            + " earlier document");
            System.out.println("observed objects OK (no object without a"
                    + " place; format 3 from the first object and after"
                    + " the last; an object read back at its observation's"
                    + " time and place, with the observation's link and a"
                    + " corrected time; a table row only when asked; the"
                    + " earlier export restored format 2)");
        } finally {
            try (var files = java.nio.file.Files.walk(folder)) {
                for (java.nio.file.Path p : files.sorted(
                        java.util.Comparator.reverseOrder()).toList()) {
                    java.nio.file.Files.deleteIfExists(p);
                }
            }
        }
    }

    private static juranometria.bookmark.Library.Held heldOf(
            juranometria.bookmark.BookmarkLibrary library, String id) {
        return ((juranometria.bookmark.LibraryState.Available)
                library.state()).library().object(id).orElseThrow();
    }

    /**
     * The folder table (Sprint 64, issue #758, ruled on #757), over the
     * library as the application opens it, in a folder of its own: every
     * bookmark of the folder and the folders inside it is a row, newest
     * saved time first and the untimed last; the folder's fields are
     * columns and an inner folder's field is not until asked for; the
     * time is shown to the minute; and making the table, choosing a row
     * and reading what it would copy open nothing and leave the document
     * byte for byte as it was.
     */
    private static void folderTableJourney() throws Exception {
        java.nio.file.Path folder = java.nio.file.Files.createTempDirectory(
                "juranometria-table-acceptance");
        try {
            juranometria.bookmark.BookmarkLibrary library =
                    juranometria.bookmark.DocumentBookmarkLibrary.open(
                            folder, AppInfo.version());
            String root = juranometria.bookmark.BookmarkLibrary.ROOT;
            String imaging = library.addFolder(root, 0, "Imaging");
            library.updateFolder(imaging, "Imaging", root, java.util.List.of(
                    new juranometria.bookmark.BookmarkLibrary.FieldDraft(
                            java.util.Optional.empty(), "Exposure", "text")), library.version(imaging));
            String mosaics = library.addFolder(imaging, 0, "Mosaics");
            library.updateFolder(mosaics, "Mosaics", imaging,
                    java.util.List.of(new juranometria.bookmark
                            .BookmarkLibrary.FieldDraft(
                                    java.util.Optional.empty(), "Panel",
                                    "text")), library.version(mosaics));
            String exposure = fieldsOf(library, imaging).get(0).id();
            String panel = fieldsOf(library, mosaics).get(0).id();
            String[][] wanted = {
                    {imaging, "Andromeda", "2026-11-02T20:56:10Z", "240"},
                    {mosaics, "Veil", "2026-10-18T21:05:00Z", "90"},
                    {imaging, "Heart", null, ""},
                    {imaging, "Triangulum", "2026-12-12T18:40:50Z", "20"}};
            String chosen = null;
            for (String[] w : wanted) {
                java.util.List<juranometria.bookmark.FieldValue> values =
                        new java.util.ArrayList<>();
                if (!w[3].isEmpty()) {
                    values.add(new juranometria.bookmark.FieldValue(
                            exposure, w[3]));
                }
                if (w[0].equals(mosaics)) {
                    values.add(new juranometria.bookmark.FieldValue(panel,
                            "1 of 4"));
                }
                chosen = library.add(w[0], Integer.MAX_VALUE,
                        new juranometria.bookmark.BookmarkLibrary.Draft(w[1],
                                new juranometria.bookmark.SavedView(10.7,
                                        41.3, 8),
                                java.util.List.of(),
                                java.util.Optional.empty(),
                                w[2] == null ? java.util.Optional.empty()
                                        : java.util.Optional.of(
                                                new juranometria.bookmark
                                                        .ChartTime(
                                                        java.time.Instant
                                                                .parse(w[2]),
                                                        juranometria.bookmark
                                                                .ChartTime
                                                                .Purpose
                                                                .OBSERVATION)),
                                java.util.Optional.empty(),
                                java.util.Optional.empty(), values));
            }
            String before = java.nio.file.Files.readString(
                    folder.resolve("bookmarks.json"));
            java.util.List<String> opened = new java.util.ArrayList<>();
            String[] copied = new String[1];
            String row = chosen;
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                juranometria.ui.bookmark.BookmarksPanel tab =
                        new juranometria.ui.bookmark.BookmarksPanel(
                                juranometria.ui.language.InterfaceText
                                        .forLanguage("en"), library,
                                new juranometria.ui.bookmark.BookmarksPanel
                                        .Host() {
                                    @Override
                                    public juranometria.ui.bookmark
                                            .BookmarkOpener.Report open(
                                            juranometria.bookmark.Node
                                                    .Bookmark bookmark) {
                                        opened.add(bookmark.title());
                                        throw new IllegalStateException(
                                                "a row opens nothing");
                                    }

                                    @Override
                                    public juranometria.ui.bookmark
                                            .BookmarkCapture.Proposal now() {
                                        throw new IllegalStateException();
                                    }
                                }, juranometria.bookmark.Subject::id);
                copied[0] = juranometria.ui.bookmark.FolderTable
                        .textForStudy(tab.tableForStudy(imaging, row));
            });
            String expected = "Title\tTime (UTC)\tTime is\tFolder"
                    + "\tMain object\tExposure\n"
                    + "Triangulum\t2026-12-12 18:40\tObservation\t\t\t20\n"
                    + "Andromeda\t2026-11-02 20:56\tObservation\t\t\t240\n"
                    + "Veil\t2026-10-18 21:05\tObservation\tMosaics\t\t90\n"
                    + "Heart\t\t\t\t\t\n";
            require(expected.equals(copied[0]),
                    "the folder table shows the subtree, newest first,"
                            + " untimed last: " + copied[0]);
            require(opened.isEmpty(), "choosing a row opens nothing");
            require(java.nio.file.Files.readString(
                            folder.resolve("bookmarks.json")).equals(before),
                    "the table leaves the library as it was");
            System.out.println("folder table OK (four rows across the"
                    + " subtree, newest first and the untimed last; the"
                    + " folder's field a column and the inner folder's not;"
                    + " nothing opened, the library byte for byte as it"
                    + " was)");
        } finally {
            try (var files = java.nio.file.Files.walk(folder)) {
                for (java.nio.file.Path p : files.sorted(
                        java.util.Comparator.reverseOrder()).toList()) {
                    java.nio.file.Files.deleteIfExists(p);
                }
            }
        }
    }

    private static juranometria.bookmark.Library shown(
            juranometria.bookmark.BookmarkLibrary library) {
        require(library.state()
                        instanceof juranometria.bookmark.LibraryState.Available,
                "the bookmark library is usable: " + library.state());
        return ((juranometria.bookmark.LibraryState.Available)
                library.state()).library();
    }

    private static java.util.List<juranometria.bookmark.FieldDefinition>
            fieldsOf(juranometria.bookmark.BookmarkLibrary library,
                    String folderId) {
        return ((juranometria.bookmark.Node.Folder) shown(library)
                .find(folderId).orElseThrow()).fields();
    }

    private static java.util.List<juranometria.bookmark.FieldValue>
            valuesOf(juranometria.bookmark.BookmarkLibrary library,
                    String bookmarkId) {
        return ((juranometria.bookmark.Node.Bookmark) shown(library)
                .find(bookmarkId).orElseThrow()).values();
    }

    /**
     * The two export repairs of the platform road, held in the image
     * on the machine's own fonts (Sprint 62, issues #739 and #740,
     * handover #736).
     *
     * <p>Both defects were found on a Windows PC and shipped in 7.0.0
     * because nothing looked for them there: the suite runs on one
     * operating system, and how wide a line of words is belongs to
     * the machine's sans-serif face. This runs inside every native
     * image, so each platform answers for its own face.
     *
     * <p>First, the title block's frame holds its three lines on a
     * sheet, in English and Norwegian: as the outlines the PDF writer
     * draws, and as the pixels of the PNG, where the frame's inner
     * edge must be bare of ink. Second, choosing a format in Export
     * Sheet never changes the room the dialog needs, in either
     * language, so nothing is clipped by a choice made after it opened.
     */
    private static void exportOnPaperJourney() throws Exception {
        // The view of the Windows audit that found #740: Hercules at
        // a 36 degree field.
        juranometria.chart.ChartViewState hercules =
                new juranometria.chart.ChartViewState(
                        new juranometria.chart.SkyPosition(246.2, 15.9),
                        36.0, 4.0, "Hercules", null);
        juranometria.sheet.PaperSize paper =
                juranometria.sheet.PaperSize.A4;
        final int padding = 8;
        final int dpi = 150;
        java.util.List<String> held = new java.util.ArrayList<>();
        for (String language : new String[] {"en", "nb-NO"}) {
            juranometria.ui.language.PageText words =
                    juranometria.ui.language.PageText.in(
                            juranometria.ui.language.InterfaceText
                                    .forLanguage(language));
            juranometria.sheet.SheetRecording sheet =
                    juranometria.sheet.ChartSheet.record(
                            Atlas.assembler()::assemble, hercules,
                            ChartOptions.DEFAULTS,
                            ChartRenderer.ReferenceLayer.NONE, paper,
                            words);
            java.awt.Rectangle frame;
            java.awt.Graphics onPaper = sheet.recorder().create();
            try {
                java.awt.FontMetrics metrics = onPaper.getFontMetrics(
                        new java.awt.Font(java.awt.Font.SANS_SERIF,
                                java.awt.Font.PLAIN, 11));
                require(juranometria.render.PaperText.onPaper(metrics),
                        "a sheet's metrics say they are a sheet's");
                frame = new ChartRenderer(StarSizePolicy.DEFAULT, words)
                        .titleBlockLayout(metrics, sheet.scene());
            } finally {
                onPaper.dispose();
            }
            require(frame != null,
                    language + ": the sheet carries a title block");
            final java.awt.Rectangle block = frame;
            require(sheet.recorder().operations().stream()
                            .filter(juranometria.sheet.SheetRecorder
                                    .Drawn.class::isInstance)
                            .map(juranometria.sheet.SheetRecorder
                                    .Drawn.class::cast)
                            .anyMatch(drawn -> !drawn.filled()
                                    && drawn.shape().getBounds()
                                            .equals(block)),
                    language + ": the reported frame " + block
                            + " is the one on the sheet");

            // As outlines: what the PDF writer draws.
            java.util.List<juranometria.sheet.SheetRecorder.Text> lines =
                    sheet.recorder().operations().stream()
                            .filter(juranometria.sheet.SheetRecorder
                                    .Text.class::isInstance)
                            .map(juranometria.sheet.SheetRecorder
                                    .Text.class::cast)
                            .filter(text -> block.contains(
                                    text.x(), text.y()))
                            .toList();
            require(lines.size() == 3, language
                    + ": the title block's three lines, found "
                    + lines.size());
            double longest = 0;
            for (juranometria.sheet.SheetRecorder.Text line : lines) {
                double right = line.x()
                        + juranometria.render.PaperText.width(
                                line.font(), line.text());
                require(right <= block.getMaxX() - padding,
                        language + ": \"" + line.text() + "\" ends at "
                                + right + " as outlines, and the frame's"
                                + " padding begins at "
                                + (block.getMaxX() - padding));
                longest = Math.max(longest, right - line.x());
            }

            // As pixels: the PNG a reader shares. Inside the frame's
            // right edge, clear of its one-point stroke, a strip three
            // points wide runs the height of the block; words that
            // overran would ink it.
            BufferedImage png = javax.imageio.ImageIO.read(
                    new java.io.ByteArrayInputStream(
                            juranometria.sheet.PngSheetWriter.write(
                                    sheet, dpi)));
            double scale = dpi / 72.0;
            int ground = sheet.options().palette().ground().getRGB()
                    & 0xffffff;
            int left = (int) Math.ceil((paper.marginPoints()
                    + block.getMaxX() - 5) * scale);
            int right = (int) Math.floor((paper.marginPoints()
                    + block.getMaxX() - 2) * scale);
            int top = (int) Math.ceil((paper.marginPoints()
                    + block.y + 2) * scale);
            int bottom = (int) Math.floor((paper.marginPoints()
                    + block.getMaxY() - 2) * scale);
            require(right > left && bottom > top,
                    language + ": the strip inside the frame is on the"
                            + " picture");
            for (int y = top; y <= bottom; y++) {
                for (int x = left; x <= right; x++) {
                    require((png.getRGB(x, y) & 0xffffff) == ground,
                            language + ": the PNG has ink at " + x + ","
                                    + y + ", inside the title block's"
                                    + " right edge, where no word may"
                                    + " reach");
                }
            }
            // And the strip is where the frame is: its stroke is inked
            // just beyond it.
            int strokeX = (int) Math.round((paper.marginPoints()
                    + block.getMaxX()) * scale);
            require((png.getRGB(strokeX, (top + bottom) / 2) & 0xffffff)
                            != ground,
                    language + ": the frame's right edge is drawn at "
                            + strokeX + " on the PNG");
            held.add(language + " " + block.width + " units for "
                    + String.format(java.util.Locale.ROOT, "%.1f",
                            longest));

            // The dialog: one size, whatever format is chosen.
            juranometria.ui.language.InterfaceText text =
                    juranometria.ui.language.InterfaceText
                            .forLanguage(language);
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                for (juranometria.sheet.SheetFormat opensOn
                        : juranometria.sheet.SheetFormat.values()) {
                    javax.swing.JComponent content =
                            ExportSheetDialog.content(
                                    new ExportSheet.Request(opensOn,
                                            paper, 300, false, false),
                                    request -> { }, () -> { }, text);
                    javax.swing.JComboBox<?> format = formatBox(content);
                    require(format != null,
                            "Export Sheet has its format box");
                    java.awt.Dimension packed =
                            content.getPreferredSize();
                    for (juranometria.sheet.SheetFormat chosen
                            : juranometria.sheet.SheetFormat.values()) {
                        format.setSelectedItem(chosen);
                        require(packed.equals(
                                        content.getPreferredSize()),
                                language + ": Export Sheet opened on "
                                        + opensOn + " needs " + packed
                                        + " and, with " + chosen
                                        + " chosen, "
                                        + content.getPreferredSize());
                    }
                }
            });
        }
        System.out.println("export on paper OK (the title block's frame"
                + " holds its lines as outlines and on the PNG: "
                + String.join("; ", held)
                + "; Export Sheet keeps one size for every format, in"
                + " both languages)");
    }

    /** Export Sheet's format box, found by its name. */
    private static javax.swing.JComboBox<?> formatBox(
            java.awt.Container within) {
        for (java.awt.Component child : within.getComponents()) {
            if (child instanceof javax.swing.JComboBox<?> box
                    && ExportSheetDialog.FORMAT_BOX.equals(
                            box.getName())) {
                return box;
            }
            if (child instanceof java.awt.Container inner) {
                javax.swing.JComboBox<?> found = formatBox(inner);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * A chart sheet, written by the packaged application itself
     * (Sprint 29, issue #285).
     *
     * <p>The point of running this inside the native image is that a
     * reader printing for a club evening has no build tools and no
     * system Java. If the export needs either, it does not work, and
     * finding that out here is the whole reason this exists.
     */
    private static void exportJourney(ChartViewController navigation)
            throws Exception {
        java.util.List<String> written = new java.util.ArrayList<>();
        for (juranometria.sheet.SheetFormat format
                : juranometria.sheet.SheetFormat.values()) {
            java.nio.file.Path file = java.nio.file.Files.createTempFile(
                    "juranometria-acceptance-",
                    "." + format.extension());
            try {
                var outcome = juranometria.app.ExportSheet.write(
                        Atlas.assembler()::assemble, navigation.state(),
                        ChartOptions.DEFAULTS,
                        ChartRenderer.ReferenceLayer.NONE,
                        new juranometria.app.ExportSheet.Request(format,
                                juranometria.sheet.PaperSize.A4, 150,
                                false),
                        file.toFile(),
                        // The acceptance writes into a temporary file
                        // it made itself, so replacing it is the
                        // whole point rather than a question.
                        existing -> true,
                        // English, stated: this acceptance asserts
                        // what the packaged application writes, not
                        // which language a reader chose (#350).
                        juranometria.ui.language.InterfaceText
                                .forLanguage("en"));
                require(outcome
                                instanceof ExportSheet.Outcome.Written,
                        "the packaged application writes " + format
                                + ": " + outcome);
                byte[] bytes = java.nio.file.Files.readAllBytes(file);
                require(bytes.length > 5000, format
                        + " carries the chart: " + bytes.length
                        + " bytes");

                String head = new String(bytes, 0, 8,
                        java.nio.charset.StandardCharsets.ISO_8859_1);
                switch (format) {
                    case SVG -> require(head.startsWith("<svg"),
                            "and is an SVG");
                    case PDF -> require(head.startsWith("%PDF-"),
                            "and is a PDF");
                    case PNG -> require((bytes[0] & 0xff) == 0x89
                                    && bytes[1] == 'P',
                            "and is a PNG");
                }
                written.add(format + " " + bytes.length + " bytes");
            } finally {
                java.nio.file.Files.deleteIfExists(file);
            }
        }
        System.out.println("chart sheet export OK (" 
                + String.join(", ", written)
                + ", no build tools involved)");
    }

    /** Whether the page's named target is a mark of this family. */
    private static int targetOf(ChartRenderer renderer, ChartScene scene,
                                ChartOptions options,
                                juranometria.render.SymbolFamily family) {
        if (scene.targetIdentity() == null) {
            return 0;
        }
        for (ChartRenderer.DrawnMark mark
                : renderer.drawnMarks(scene, options)) {
            if (mark.deepSky() != null
                    && scene.targetIdentity().equals(mark.deepSky().id())
                    && juranometria.render.SymbolFamily.of(mark.deepSky())
                            == family) {
                return 1;
            }
        }
        return 0;
    }

    /** The packaged renderer's own marks, counted by family. */
    private static java.util.Map<String, Integer> marksByFamily(
            ChartRenderer renderer, ChartScene scene,
            ChartOptions options) {
        java.util.Map<String, Integer> counts =
                new java.util.HashMap<>();
        for (ChartRenderer.DrawnMark mark
                : renderer.drawnMarks(scene, options)) {
            if (mark.deepSky() == null) {
                continue;
            }
            juranometria.render.SymbolFamily family =
                    juranometria.render.SymbolFamily.of(mark.deepSky());
            require(family != null,
                    "a drawn mark belongs to a family: "
                            + mark.deepSky().id());
            counts.merge(family.name(), 1, Integer::sum);
        }
        return counts;
    }

    /** A page rendered exactly as the window would draw it. */
    private static BufferedImage page(ChartRenderer renderer,
                                      ChartViewController navigation,
                                      ChartOptions options) {
        return renderer.renderToImage(
                Atlas.assembler().assemble(navigation.state(), 900, 700),
                options);
    }

    /** Inked pixels: how much of the page carries chart ink. */
    private static int ink(BufferedImage image) {
        int inked = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) & 0xff) < 140) {
                    inked++;
                }
            }
        }
        return inked;
    }

    private static byte[] bytes(BufferedImage image) throws Exception {
        var out = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    /**
     * Every key of a preference node with its value, in key order: what
     * a journey that must not touch the reader's settings is compared
     * against.
     */
    private static java.util.SortedMap<String, String> preferenceSnapshot(
            Preferences node) throws java.util.prefs.BackingStoreException {
        java.util.SortedMap<String, String> held = new java.util.TreeMap<>();
        for (String key : node.keys()) {
            held.put(key, node.get(key, null));
        }
        return held;
    }

    /** What moved between two snapshots, by key; empty when nothing did. */
    private static String preferenceDifference(
            java.util.SortedMap<String, String> before,
            java.util.SortedMap<String, String> after) {
        java.util.List<String> moved = new java.util.ArrayList<>();
        for (var entry : after.entrySet()) {
            if (!before.containsKey(entry.getKey())) {
                moved.add("added " + entry.getKey());
            } else if (!java.util.Objects.equals(
                    before.get(entry.getKey()), entry.getValue())) {
                moved.add("changed " + entry.getKey());
            }
        }
        for (String key : before.keySet()) {
            if (!after.containsKey(key)) {
                moved.add("removed " + key);
            }
        }
        return String.join(", ", moved);
    }

    private static void require(boolean condition, String what) {
        if (!condition) {
            System.err.println("PACKAGED ACCEPTANCE FAILED: " + what);
            System.exit(1);
        }
    }
}

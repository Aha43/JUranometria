package juranometria.tool;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import juranometria.app.Atlas;
import juranometria.chart.ChartViewState;
import juranometria.chart.StarSizePolicy;
import juranometria.render.ChartOptions;
import juranometria.render.ChartRenderer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * That the maintenance gate is a gate (Sprint 26, issue #241).
 *
 * <p>Three duties. The report and the decision document must agree
 * with the scanner and with each other, so neither can drift from
 * the evidence. Production must be untouched, because a measurement
 * gate that changed the page would be a change wearing a gate's
 * name. And every guard the decision proposes must already catch
 * the failure it names - proven here against deliberately broken
 * fixtures - with the corpus's remaining debt pinned at its exact
 * size, so it can shrink under its named owner but never grow
 * unnoticed.
 */
class TestEvidenceGateTest {

    /** English, stated: a test says which language it renders (#350). */
    private static final juranometria.project.PageWords ENGLISH =
            juranometria.ui.language.PageText.in(
                    juranometria.ui.language.InterfaceText.forLanguage("en"));

    private static final Path REPORT =
            Path.of("docs/studies/test-evidence/measurements.md");
    private static final Path DECISION =
            Path.of("docs/decisions/test-evidence.md");

    // ---- the gate changes nothing -----------------------------------

    @Test
    void theGateChangesNothingTheChartDraws() {
        ChartRenderer renderer = new ChartRenderer(StarSizePolicy.DEFAULT, ENGLISH);
        var scene = Atlas.assembler()
                .assemble(ChartViewState.DEFAULT, 900, 700);
        BufferedImage before = renderer.renderToImage(scene,
                ChartOptions.DEFAULTS);
        // Everything the gate can do, done: the whole tree scanned
        // and classified.
        try {
            TestEvidenceScan.scan(Path.of("test"));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        BufferedImage after = renderer.renderToImage(scene,
                ChartOptions.DEFAULTS);
        assertTrue(identical(before, after),
                "a measurement gate measures, and changes nothing");
    }

    // ---- the report cannot drift ------------------------------------

    @Test
    void theReportAndTheDecisionAgreeWithTheScanner()
            throws IOException {
        List<TestEvidenceScan.File> files =
                TestEvidenceScan.scan(Path.of("test"));
        String report = Files.readString(REPORT);
        String decision = Files.readString(DECISION);

        long touching = files.stream()
                .filter(f -> !f.globalState().isEmpty()).count();
        long shared = count(files, "protected-shared");
        long local = count(files, "protected-locally");
        long flagged = count(files, "UNPROTECTED");
        long display = files.stream()
                .filter(TestEvidenceScan.File::displayDependent).count();

        for (String claim : List.of(
                "**" + touching + " files** touch process-wide state",
                shared + " protected by the shared SwingSession",
                local + " restoring locally",
                flagged + " unprotected",
                "**" + display + " display-dependent files.**")) {
            assertTrue(report.contains(claim),
                    "the report states what the scanner found: "
                            + claim);
        }
        for (String claim : List.of(
                "**" + touching + " files** touch process-wide state",
                "**" + shared + "** use the shared",
                "**" + local + "** restore locally",
                "**" + flagged + " flagged unprotected**",
                "**" + display + " files** depend on a display")) {
            assertTrue(decision.contains(claim),
                    "and the decision quotes it rather than a memory"
                            + " of it: " + claim);
        }
        int reads = files.stream()
                .mapToInt(TestEvidenceScan.File::liveReads).sum();
        int handOffs = files.stream()
                .mapToInt(TestEvidenceScan.File::edtHandOffs).sum();
        assertTrue(report.contains("**" + reads + "**")
                        && report.contains("**" + handOffs + "**"),
                "the traffic counts are the scanner's");
        assertTrue(decision.contains("**" + reads + "\nreads")
                        || decision.contains("**" + reads + " reads")
                        || decision.contains(reads + "\nreads of live"),
                "and the decision carries the same read count: "
                        + reads);
        // BOTH figures, not just the first. This checked the reads
        // and left the hand-offs unchecked, so the decision quoted
        // 700 while the report said 702 and every test passed. A
        // number nothing compares is a number that drifts, and the
        // sentence carrying it goes on looking like evidence (#350).
        assertTrue(decision.contains("**" + handOffs
                        + " explicit hand-offs**"),
                "and the same hand-off count: the report measured "
                        + handOffs + ", and the decision quotes"
                        + " whatever it quotes until something"
                        + " compares them");
    }

    // ---- guard G1: global state is protected ------------------------

    @Test
    void aTouchSplitAcrossTwoLinesIsStillATouch() {
        // The scanner matched its markers against the source as
        // written, so a wrapped call was invisible to it - and one
        // was: a test opened a real preferences node as
        // "Preferences\n.userRoot()" and left it behind on every run
        // (PR #291 round 3). A line break is formatting, not
        // permission.
        TestEvidenceScan.File wrapped = TestEvidenceScan.classify(
                "Fixture.java",
                "class Fixture { void go() {"
                        + " var node = java.util.prefs.Preferences\n"
                        + "        .userRoot().node(\"scratch\"); } }");
        assertTrue(wrapped.globalState().contains("preferences"),
                "a wrapped call reaches process-wide state exactly as"
                        + " an unwrapped one does: "
                        + wrapped.globalState());
        assertTrue(wrapped.stateClass().contains("UNPROTECTED"),
                "and is unprotected when nothing puts it back: "
                        + wrapped.stateClass());

        TestEvidenceScan.File onOneLine = TestEvidenceScan.classify(
                "Fixture.java",
                "class Fixture { void go() {"
                        // Split so that this file, which the same
                        // scanner reads, does not read as a test that
                        // opens preferences itself.
                        + " var node = Preferences.user"
                        + "Root().node(\"scratch\"); } }");
        assertEquals(onOneLine.globalState(), wrapped.globalState(),
                "the two are the same call and are classified the"
                        + " same way");
    }

    @Test
    void aTouchWithNoRestoreIsCaughtAndTheDebtIsPinned()
            throws IOException {
        // The mechanism, proven on fixtures that do the wrong
        // thing on purpose. The needles are split in this source,
        // so the gate test does not scan as its own fixture.
        TestEvidenceScan.File bare = TestEvidenceScan.classify(
                "Fixture.java",
                "class Fixture { void t() throws Exception {"
                        + " javax.swing.UIManager.setLook" + "AndFeel("
                        + "new javax.swing.plaf.metal.MetalLookAndFeel());"
                        + " } }");
        assertEquals("UNPROTECTED", bare.stateClass(),
                "a theme set and never restored is the leak the guard"
                        + " names");

        // The review's exact case: an unrelated finally in the same
        // file must not vouch for a state nobody captured.
        TestEvidenceScan.File unrelatedFinally =
                TestEvidenceScan.classify("Fixture.java",
                        "class Fixture { void t() throws Exception {"
                                + " javax.swing.UIManager.setLook"
                                + "AndFeel(new javax.swing.plaf.metal"
                                + ".MetalLookAndFeel());"
                                + " java.io.InputStream in = open();"
                                + " try { in.read(); } finally {"
                                + " in.close(); } } }");
        assertEquals(List.of("look-and-feel"),
                unrelatedFinally.unprotectedState(),
                "closing a stream is not restoring a theme");

        // And a theme set through a door with no setter in sight -
        // the AppSmokeTest shape, which the first rule missed.
        TestEvidenceScan.File throughTheDoor =
                TestEvidenceScan.classify("Fixture.java",
                        "class Fixture { void t() { UiTheme.app"
                                + "ly(); } }");
        assertEquals("UNPROTECTED", throughTheDoor.stateClass(),
                "UiTheme.app" + "ly installs a look and feel just as"
                        + " surely as the setter does");

        // The corpus, settled by #224 and pinned there: nothing is
        // unprotected, and every JVM-global state flows through the
        // shared guard - the only file restoring one locally is the
        // guard itself, whose body IS the restore. The preference
        // locals are the JUnit-fixture removal shape, kept on
        // purpose because a node's life spans BeforeEach to
        // AfterEach and a body-wrapper cannot hold it.
        List<TestEvidenceScan.File> files =
                TestEvidenceScan.scan(Path.of("test"));
        assertEquals(List.of(),
                files.stream().filter(f -> f.stateClass()
                                .equals("UNPROTECTED"))
                        .map(TestEvidenceScan.File::path).toList(),
                "the gate found five and #224 settled them; the sixth"
                        + " is caught here, at the source, before a"
                        + " stranger's flaky run finds it");
        assertEquals(List.of(),
                files.stream()
                        .filter(f -> f.stateClass()
                                .equals("protected-locally"))
                        .filter(f -> !f.globalState().equals(
                                List.of("preferences")))
                        .map(TestEvidenceScan.File::path).toList(),
                "every non-preference global flows through the shared"
                        + " guard");
        assertEquals(List.of("juranometria/app/SwingSession.java"),
                files.stream()
                        .filter(f -> f.stateClass()
                                .equals("the-shared-guard"))
                        .map(TestEvidenceScan.File::path).toList(),
                "and exactly one file is the guard itself - a second"
                        + " claimant would be a copy wearing its name");
    }

    @Test
    void aDirectWriteToTheRootIsStillCaughtAndTheWitnessIsPinned() {
        // The review's case: exempting by no-.node( shape also
        // exempted a write straight to the root. Shape exemptions
        // are gone; the one read-only witness is exempt by exact
        // name, and a root write classifies as the touch it is.
        TestEvidenceScan.File rootWriter = TestEvidenceScan.classify(
                "Fixture.java",
                "class Fixture { void t() {"
                        + " java.util.prefs.Preferences.user"
                        + "Root().put(\"k\", \"v\"); } }");
        assertTrue(rootWriter.globalState().contains("preferences")
                        && rootWriter.stateClass().equals("UNPROTECTED"),
                "a write to the root itself is a preference touch"
                        + " with no cleanup");
        TestEvidenceScan.File readOnly = TestEvidenceScan.classify(
                "juranometria/app/PrefsExistsProbe.java", "test",
                "class PrefsExistsProbe { void t() throws Exception {"
                        + " java.util.prefs.Preferences.user"
                        + "Root().sync(); } }");
        assertTrue(!readOnly.globalState().contains("preferences"),
                "the pinned witness is exempt by its exact name");
        assertEquals(List.of("juranometria/app/PrefsExistsProbe.java"),
                TestEvidenceScan.READ_ONLY_WITNESSES,
                "and the exemption list is exactly that one name");
    }

    @Test
    void theInstrumentsAreExcludedByExactlyTheirTwoNames() {
        // The ruler is not a thing being measured: the scanner's
        // marker definitions are string literals that read exactly
        // like the behaviour they detect (review). Pinned, so the
        // exemption cannot quietly grow into a dump.
        assertEquals(List.of(
                        "src/juranometria/tool/TestEvidenceScan.java",
                        "src/juranometria/tool/TestEvidenceStudyMain.java"),
                TestEvidenceScan.INSTRUMENTS);
    }

    @Test
    void theEvidenceExecutablesAreScannedAndTheirDebtIsPinned()
            throws IOException {
        // The review's first finding: the study mains and the
        // packaged acceptance modify preferences, fonts and themes
        // and the first scan never looked at them.
        List<TestEvidenceScan.File> executables =
                TestEvidenceScan.scanEvidenceExecutables();
        assertTrue(executables.stream().anyMatch(f -> f.path()
                        .endsWith("PackagedAcceptanceMain.java")),
                "the packaged acceptance is in the inventory");
        assertTrue(executables.stream()
                        .filter(f -> f.path()
                                .endsWith("PackagedAcceptanceMain.java"))
                        .allMatch(f -> f.unprotectedState().isEmpty()),
                "and its preference use is paired: restored under"
                        + " guard, restart node removed");
        List<String> unpaired = executables.stream()
                .filter(f -> !f.unprotectedState().isEmpty())
                .map(TestEvidenceScan.File::path).sorted().toList();
        assertEquals(List.of(
                        "src/juranometria/tool/AboutSheetMain.java",
                        "src/juranometria/tool/ChartKeyboardSheetMain.java",
                        "src/juranometria/tool/ChartOptionsSheetMain.java",
                        "src/juranometria/tool/ControlExplanationStudyMain.java",
                        "src/juranometria/tool/DeepSkyVocabularyMockupMain.java",
                        "src/juranometria/tool/EclipticCandidateStudyMain.java",
                        "src/juranometria/tool/EclipticControlStudyMain.java",
                        "src/juranometria/tool/ExportSheetDialogSheetMain.java",
                        "src/juranometria/tool/InspectorSheetMain.java",
                        "src/juranometria/tool/MenuSheetMain.java",
                        "src/juranometria/tool/MercuryTableSheetMain.java",
                        "src/juranometria/tool/MoonTableSheetMain.java",
                        "src/juranometria/tool/OnThisPageMockupMain.java",
                        "src/juranometria/tool/OnThisPageSheetMain.java",
                        "src/juranometria/tool/PlaceAndTimeControlsMockupMain.java",
                        "src/juranometria/tool/PlaceAndTimeDialogStudyMain.java",
                        "src/juranometria/tool/PlaceAndTimeSheetMain.java",
                        "src/juranometria/tool/SettingsSheetMain.java",
                        "src/juranometria/tool/SunTableSheetMain.java",
                        "src/juranometria/tool/SwingChromeSheetMain.java",
                        "src/juranometria/tool/ToggleShortcutStudyMain.java",
                        "src/juranometria/tool/ToolbarSheetMain.java",
                        "src/juranometria/tool/VenusTableSheetMain.java",
                        "src/juranometria/tool/WorkingSelectionMockupMain.java"),
                unpaired,
                "the twenty-four widget photographers - the twenty-first"
                        + " is #400's Sun table sheet and the twenty-second"
                        + " #408's Moon table sheet, arriving by this"
                        + " decision, the twenty-third #502's Venus table"
                        + " sheet, the Moon's twin, by the same, and the"
                        + " twenty-fourth #530's Mercury table sheet, Venus's"
                        + " twin, by the same - whose font and theme"
                        + " setting dies with the JVM - benign by"
                        + " construction, and pinned so the next one"
                        + " arrives by decision; the fifth arrived by"
                        + " exactly that route (#258's gate), and the"
                        + " sixth and seventh by #271's - the ecliptic"
                        + " control mock-up, and the candidate study,"
                        + " which sets the font only to show that"
                        + " enlarged text does not reach the chart;"
                        + " the eighth by #312's, the toggle-shortcut"
                        + " study, which applies the shipped look and"
                        + " feel because the keystrokes it counts are"
                        + " the ones a text field answers under that"
                        + " look and feel and no other; and the ninth"
                        + " by #311's control audit, which builds every"
                        + " surface the application builds and so needs"
                        + " the look and feel those surfaces are built"
                        + " under; and the tenth by #350's, the"
                        + " Settings sheet, which draws that dialog in"
                        + " each interface language for a person to"
                        + " judge the translation by - and must draw"
                        + " it under the look and feel a reader meets,"
                        + " because whether a longer word fits a"
                        + " control is a question about that look and"
                        + " feel and no other; and the eleventh by"
                        + " #350's Chart Options sheet, which packs"
                        + " that dialog in a real window in each"
                        + " language - a real window because this"
                        + " surface wraps its descriptions against"
                        + " font metrics, and a detached panel"
                        + " pictured one line of each overlapping the"
                        + " row beneath; and the twelfth by #350's"
                        + " Inspector sheet, on the same ground and"
                        + " for the same reason - it draws each"
                        + " selection state in a real window because"
                        + " one of its facts is now broken against"
                        + " font metrics too, and a sentence measured"
                        + " without a window is measured against a"
                        + " width nothing will honour; and the"
                        + " thirteenth by #350's On This Page sheet,"
                        + " which draws that table in each language"
                        + " because it sizes its own columns from its"
                        + " own words - the Chart column from five of"
                        + " them and its header, the Mag column from"
                        + " its silence - and a table measured"
                        + " without a window reports widths nothing"
                        + " honours; and the fourteenth by #350's"
                        + " toolbar sheet, which photographs the bar"
                        + " and its search field as the application"
                        + " composes them - through AtlasChrome,"
                        + " from a stored language choice, because a"
                        + " sheet that asked each component for"
                        + " Norwegian would have photographed a"
                        + " correct toolbar throughout the period the"
                        + " application was handing it English; and"
                        + " the fifteenth by #350's export sheet,"
                        + " which draws that dialog in each language"
                        + " because the explanation under its format"
                        + " control wraps against font metrics; and"
                        + " the sixteenth by #350's menu sheet, which"
                        + " lays out each menu's popup and paints it -"
                        + " a menu keeps its items in a popup rather"
                        + " than as children, so a bar painted alone"
                        + " is a picture of three words; and the"
                        + " seventeenth by #350's Place and Time"
                        + " sheet, which photographs the real packed"
                        + " dialog in each language rather than its"
                        + " content pane, because a window's title"
                        + " and the description a screen reader"
                        + " reads when it opens are channels no walk"
                        + " of a content pane will find - and"
                        + " because it restores the reviewed width"
                        + " the peer takes back from an unshown"
                        + " window, without which it drew a"
                        + " different set of images on each run; and"
                        + " the eighteenth by #350's chart keyboard"
                        + " sheet, which shows the palette in a real"
                        + " window under both themes because the"
                        + " rows waiting on a master are greyed, and"
                        + " a colour the look and feel resolves is"
                        + " right in one theme and wrong in the"
                        + " other; and the nineteenth by #350's About"
                        + " sheet, which opens the real dialog and"
                        + " presses through to the bundled documents"
                        + " with its own button, under both themes -"
                        + " a page of read-only licence text takes"
                        + " its ground and its ink from the look and"
                        + " feel, and is the surface where low"
                        + " contrast would be least noticed; and the"
                        + " twentieth by #350's Swing chrome sheet,"
                        + " which builds a real option pane and a real"
                        + " file chooser under the application's own"
                        + " look and feel with the toolkit's words"
                        + " installed over Swing's - the words a"
                        + " reader answers a question with, which came"
                        + " from the operating system until now");
    }

    // ---- guard G2: nobody opens the reader's real store -------------

    @Test
    void aTestOpeningTheRealPreferenceNodeIsCaughtAndThereAreNone()
            throws IOException {
        assertTrue(TestEvidenceScan.opensRealPreferences(
                        "class Fixture { void t() {"
                                + " java.util.prefs.Preferences.user"
                                + "Root().node(\"juranometr"
                                + "ia\").put(\"k\", \"v\"); } }"),
                "the bare node is the reader's own settings, and the"
                        + " scanner sees it");
        // The review's case: a production factory opens the same
        // store on the caller's behalf, and the literal-node needle
        // walked straight past it.
        assertTrue(TestEvidenceScan.opensRealPreferences(
                        "class Fixture { void t() {"
                                + " var store = ChartOptionsStore.us"
                                + "er(); store.load(); } }"),
                "a store factory is a door to the same settings");
        assertTrue(TestEvidenceScan.opensRealPreferences(
                        "class Fixture { void t() {"
                                + " AppShutdown.re" + "al().run();"
                                + " } }"),
                "and so is the shutdown route the remembered list"
                        + " missed - which is why the set is derived"
                        + " now");

        // The derivation itself, proven on a synthetic production
        // source: a public factory over the literal derives, its
        // private helper does not, and a public method reaching the
        // literal through that helper derives too.
        assertEquals(List.of("Fixture.begin(", "Fixture.open("),
                TestEvidenceScan.doorsIn("Fixture",
                        "class Fixture {"
                                + " public static Fixture open() {"
                                + " return of(Preferences.user"
                                + "Root().node(\"juranometr"
                                + "ia\")); }"
                                + " private static Preferences held() {"
                                + " return Preferences.user" + "Root()"
                                + ".node(\"juranometr" + "ia\"); }"
                                + " public static void begin() {"
                                + " held().put(\"k\", \"v\"); } }")
                        .stream().sorted().toList(),
                "doors are every non-private static route to the"
                        + " literal, direct or through a same-file"
                        + " helper");

        // And the derived set over the real production tree, pinned:
        // a new door arrives as a visible pin change, never a silent
        // gap in a remembered list (review).
        assertEquals(List.of("AppShutdown.re" + "al(",
                        "AppearanceStore.us" + "er(",
                        "ChartChromeStore.us" + "er(",
                        "ChartOptionsStore.us" + "er(",
                        "ChartWindowStore.us" + "er(",
                        "CompanionStore.us" + "er(",
                        "EclipticStore.us" + "er(",
                        "JovianChartStore.us" + "er(",
                        "MarsChartStore.us" + "er(",
                        "MercuryChartStore.us" + "er(",
                        "MoonChartStore.us" + "er(",
                        "NeptuneChartStore.us" + "er(",
                        "PackagedAcceptanceMain.ma" + "in(",
                        "PlaceStore.us" + "er(",
                        "SaturnChartStore.us" + "er(",
                        "SelectedObjectStore.us" + "er(",
                        "SkyLanguageStore.us" + "er(",
                        "SunChartStore.us" + "er(",
                        "UranusChartStore.us" + "er(",
                        "VenusChartStore.us" + "er(",
                        "ZoomLockStore.us" + "er("),
                TestEvidenceScan.realPreferenceDoors(),
                "the twenty-one production entry points to the reader's"
                        + " store - the sixth is #274's, which keeps"
                        + " one key for whether the ecliptic is shown,"
                        + " the seventh is #348's, which keeps the"
                        + " two language keys, the eighth is #415's,"
                        + " which keeps one key for whether the Sun is"
                        + " on the chart, the ninth is #416's, the"
                        + " same for the Moon, the tenth is #428's,"
                        + " whether zoom is locked, the eleventh is"
                        + " #434's, where the companion window was and"
                        + " whether it was open, and the twelfth and"
                        + " thirteenth are #450's, whether the chart"
                        + " window shows its toolbar and where that"
                        + " window was, the fourteenth is #484's,"
                        + " whether Jupiter and its moons are on the"
                        + " chart, the fifteenth is #514's, whether"
                        + " Venus is on the chart, the sixteenth is"
                        + " #542's, whether Mercury is, the seventeenth"
                        + " is #579's, whether Saturn is, the eighteenth"
                        + " is #606's, whether Mars is, the nineteenth"
                        + " is #638's, whether Uranus is, the twentieth"
                        + " is #659's, whether Neptune is, and the twenty-first"
                        + " is #692's, whether the selected-object box is shown."
                        + " Each arrived by this"
                        + " pin changing rather than by a silent gap"
                        + " in a remembered list, which is the whole"
                        + " reason the set is derived");
        int offenders = 0;
        try (var tree = Files.walk(Path.of("test"))) {
            for (Path source : tree
                    .filter(p -> p.toString().endsWith(".java"))
                    .toList()) {
                if (TestEvidenceScan.opensRealPreferences(
                        Files.readString(source))) {
                    offenders++;
                }
            }
        }
        assertEquals(0, offenders,
                "no test edits the reader's settings - the standing"
                        + " state, held from this gate on");
    }

    // ---- guard G3: display premises are stated ----------------------

    @Test
    void pointerEventsWithoutAPremiseAreCaughtAndAdoptionIsPinned()
            throws IOException {
        TestEvidenceScan.File broken = TestEvidenceScan.classify(
                "Fixture.java",
                "class Fixture { void t() {"
                        + " org.junit.jupiter.api.Assumptions"
                        + ".assumeFalse(GraphicsEnvironment.isHead"
                        + "less());"
                        + " c.dispatchEvent(new java.awt.event.MouseEvent("
                        + "c, java.awt.event.MouseEvent.MOUSE_"
                        + "PRESSED, 0, 0, 5, 5, 1, false)); } }");
        assertTrue(broken.displayDependent()
                        && broken.routes().contains("pointer-events")
                        && broken.premises().isEmpty(),
                "a display test clicking with no stated premise is"
                        + " exactly what the guard names");

        List<TestEvidenceScan.File> display = TestEvidenceScan
                .scan(Path.of("test")).stream()
                .filter(TestEvidenceScan.File::displayDependent)
                .toList();
        long focusPremise = display.stream().filter(f ->
                f.premises().contains("focused-window")
                        || f.premises().contains("focus-owner")).count();
        long reachPremise = display.stream().filter(f ->
                f.premises().contains("point-reachable")).count();
        assertEquals(58, display.size(),
                "the display corpus is the twenty the decision names"
                        + " plus the black-sky journey (#246), the"
                        + " #261 pair - the surfaces journey and the"
                        + " table gestures, whose presses go through"
                        + " Swing's own toolkit-asking UI - and"
                        + " #274's menu surface, which shows a real"
                        + " popup because the gate's own control"
                        + " images were arrangement mock-ups and a"
                        + " popup paints nothing until it is shown;"
                        + " and #284's sheet-page journey, which shows"
                        + " the toolbar because a zoom-out control has"
                        + " to be pressed to prove the new step is"
                        + " reachable by pressing it; and #286's"
                        + " export dialog, which is laid out on both"
                        + " grounds and pressed through the shared"
                        + " route helper; and #299's overview page,"
                        + " which presses the zoom controls that enter"
                        + " and leave the wide view and clicks a star"
                        + " of it, because a projection carried"
                        + " through the seam is a claim about what a"
                        + " pointer reaches; and #312's pair - the"
                        + " chart keyboard's journey, which presses"
                        + " the prefix and its letters in a real"
                        + " window beside the reader's own controls,"
                        + " and its lifecycle, which is a claim about"
                        + " listeners a shown palette adds and so"
                        + " cannot be made without showing one, and"
                        + " its acceptance matrix, which drives every"
                        + " switch through the reader's own dialog and"
                        + " menu as well as the palette, and its"
                        + " wiring test, which presses letters at the"
                        + " application's own chart component and"
                        + " watches it repaint; and #311's hover"
                        + " journey, which reads what a reader is"
                        + " shown by resting the pointer on a control"
                        + " in a shown window, since a tooltip read"
                        + " off a field answers for a control no"
                        + " pointer could reach; and #332's closing"
                        + " journey, which walks the field-width"
                        + " ladder by pressing the toolbar's own"
                        + " controls and exports through the real"
                        + " dialog, neither of which can be asked of"
                        + " a page nobody is looking at; and #350's"
                        + " Inspector wrapping, which asks whether a"
                        + " translated sentence fits the column it is"
                        + " drawn in - a question about a laid-out"
                        + " width, and validate() is a no-op on a"
                        + " component that is not displayable, so a"
                        + " panel measured without a window answers"
                        + " with a width nothing will honour; each"
                        + " with its premises stated; and #350's On"
                        + " This Page language test, which reads the"
                        + " headers a realised table builds and the"
                        + " width its count line is given - both of"
                        + " which exist only once a window has laid"
                        + " the panel out; and #350's toolbar"
                        + " language test, which reads a colour the"
                        + " look and feel resolves - written down"
                        + " once it would be right in one theme and"
                        + " wrong in the other, and measured without"
                        + " the application's own theme installed it"
                        + " is the plain label's colour, which is"
                        + " what the first version of that test"
                        + " measured; and #350's search language test,"
                        + " whose result list is a window of its own"
                        + " rather than a child of the field - walked"
                        + " through the field's children it finds the"
                        + " idle state and calls it the surface; and"
                        + " #350's export language test, which reads"
                        + " a label's relation to the control it"
                        + " names and a combo's rendered items, both"
                        + " of which exist only on a built dialog;"
                        + " and the startup journey, which is not a"
                        + " surface test at all: it runs the real"
                        + " JUranometriaMain.start with its five"
                        + " stores injected, and starting the"
                        + " application means making a window. It"
                        + " exists because nothing ran start, and a"
                        + " checkpoint shipped that could not launch"
                        + " - the menu bar had moved down the method"
                        + " and the two lines reading it back stayed"
                        + " above it, which 1445 passing tests went"
                        + " straight over - and which now also opens"
                        + " Place and Time from the composed menu in"
                        + " a stored Norwegian session, because a"
                        + " surface is not translated until the"
                        + " application hands it the language; and"
                        + " #350's frozen-note test, which reads a"
                        + " colour the look and feel resolves, under"
                        + " both themes, because a subdued colour"
                        + " written down once is wrong in the other;"
                        + " and #350's Swing chrome test, which builds"
                        + " a real option pane and a real file chooser"
                        + " because a defaults table proves only what"
                        + " was written, not what a reader is shown -"
                        + " and runs them under a German default"
                        + " locale, since on an English machine \"the"
                        + " atlas installed Norwegian\" and \"the"
                        + " platform happened to agree\" are the same"
                        + " observation; and #380's two size"
                        + " declarations, Place and Time's and Chart"
                        + " Options', which measure a real dialog's"
                        + " packed preference and insets - neither"
                        + " exists until the window has a native"
                        + " peer, and a declaration proved against a"
                        + " panel would be proved against a size no"
                        + " window has; and #428's zoom-lock restart,"
                        + " which starts the real application twice on"
                        + " one preference node - a restart is two"
                        + " starts, and a start makes a window - and"
                        + " hands its wheel events straight to the"
                        + " chart, so it needs neither focus nor"
                        + " reachability; and #434's companion window,"
                        + " an owned window whose whole contract is"
                        + " what showing, hiding and disposing it do -"
                        + " which subscriptions it holds, where it"
                        + " opens, whether it is remembered open - and"
                        + " none of that happens to a window that"
                        + " never has a peer; its one press, a"
                        + " section's heading, is a pointer click with"
                        + " its reachability proven; and #434's companion"
                        + " startup journey, which starts the real"
                        + " application three times on one preference"
                        + " node, because what a start opens with is"
                        + " the claim, and presses the"
                        + " companion's Now with its reachability"
                        + " proven - the press that found it opening a"
                        + " title bar short"
                        + "; and #450's chart controls journey, which"
                        + " starts the real application, shows the"
                        + " companion and presses its Zoom in with its"
                        + " reachability proven, then walks both"
                        + " windows' own focus traversal - whether Tab"
                        + " reaches Emphasis is a question only a"
                        + " realised window answers, and the toolbar's"
                        + " Emphasis was the one control it did not"
                        + " reach (#449)"
                        + "; and #450's toolbar visibility journey, which"
                        + " starts the real application three times on one"
                        + " node - hides the bar by its keystroke, moves"
                        + " the window, and reads what each restart opens"
                        + " with - because what a window"
                        + " remembers about itself is proved only by a"
                        + " window; and #458's Solar System journey,"
                        + " which starts the real application, opens"
                        + " the Controller and presses the section's"
                        + " heading, its Compute and its Show on chart"
                        + " box with their reachability proven - a"
                        + " press that computes nothing until asked is"
                        + " a claim about a shown window - and walks"
                        + " the Controller's own focus traversal to"
                        + " the group's controls; and #259's chart-instant"
                        + " journey, which starts the real application on"
                        + " a counting clock and presses Update to now on"
                        + " every route a reader has - the chart's box by"
                        + " pointer and by Tab and Enter, the Controller's"
                        + " buttons, the chart keyboard's W - with their"
                        + " reachability and focus proven, because one"
                        + " clock read per press is a claim about the"
                        + " running atlas; and #675's Controller strip test,"
                        + " which lays the strip out in a shown window at the"
                        + " Controller's width and an external display's,"
                        + " because which row a group lands on is a claim"
                        + " about the room a window gives it");
        assertTrue(focusPremise >= 14,
                "focus premises spread under #243 and may not"
                        + " retreat: " + focusPremise + " of "
                        + display.size());
        assertTrue(reachPremise >= 13,
                "nor may reachability premises: " + reachPremise);
    }

    @Test
    void theOnlyRawKeyDispatcherIsTheSharedHelperItself()
            throws IOException {
        // The exact pin the review asked for, replacing a rule an
        // unrelated helper call in the same file could still mask:
        // one file in the whole test tree may build and dispatch a
        // raw KeyEvent, and it is the shared helper whose routes
        // carry the premises. A second dispatcher arrives by
        // decision, through this pin, or not at all.
        List<String> dispatchers = new java.util.ArrayList<>();
        try (var tree = Files.walk(Path.of("test"))) {
            for (Path source : tree
                    .filter(f -> f.toString().endsWith(".java"))
                    .sorted().toList()) {
                if (TestEvidenceScan.dispatchesRawKeys(
                        Files.readString(source))) {
                    dispatchers.add(source.toString());
                }
            }
        }
        assertEquals(List.of("test/juranometria/ui/ReaderInput.java"),
                dispatchers,
                "every journey presses through the shared routes -"
                        + " typeAndEnter, shortcut, or shortcutOn");
        // And the raw dispatcher is private (review): a public
        // premise-free press was a bypass wearing the helper's name.
        String helper = Files.readString(
                Path.of("test/juranometria/ui/ReaderInput.java"));
        assertTrue(helper.contains("private static void press("),
                "press is the helper's own business");
        assertTrue(!helper.contains("public static void press("),
                "and no route without a premise is public");
    }

    // ---- guard G4/G5 ratchets ---------------------------------------

    @Test
    void theBackDoorCountsMayShrinkButNeverGrow() throws IOException {
        List<TestEvidenceScan.File> files =
                TestEvidenceScan.scan(Path.of("test"));
        long doClick = files.stream().filter(f ->
                f.routes().contains("back-door-click")).count();
        long postAction = files.stream().filter(f ->
                f.routes().contains("back-door-commit")).count();
        assertTrue(doClick <= 43,
                "doClick files shrank under #243 to menu convention"
                        + " and mechanism tests, and may not grow"
                        + " beyond them - the black-sky journey"
                        + " (#246) added one file whose only doClick"
                        + " is the recorded View-menu convention, the"
                        + " reader surfaces (#261) added two"
                        + " control-mechanism files (the Accumulate"
                        + " toggle, the working-set rows) whose"
                        + " journeys drive the same controls with"
                        + " real pointer events, and the #262 closing"
                        + " journey reaches Settings and Chart"
                        + " Options through the same recorded"
                        + " menu-item convention, and #274's controls"
                        + " journey reaches the Ecliptic item through"
                        + " it too - a checkbox menu item, which is"
                        + " what that convention is for, with the"
                        + " shown popup exercised separately on a"
                        + " display - and #275's closing journey walks"
                        + " the reader to the same item by the same"
                        + " convention; and #286's export dialog is a"
                        + " control-mechanism file of the #261 kind -"
                        + " its buttons are driven headlessly here and"
                        + " pressed for real, through the shared route"
                        + " helper with its premises proven, in the"
                        + " same file; and #287's closing journey"
                        + " reaches the export item by the recorded"
                        + " menu convention; and #299's overview"
                        + " journey reaches the Inspector item by the"
                        + " same one, on its way to pressing Center"
                        + " here on an object it selected by clicking"
                        + " the overview, and #300's closing journey"
                        + " walks that same route to close the sprint;"
                        + " and #312's matrix reaches the View menu's"
                        + " Ecliptic item by the same convention, on"
                        + " its way to comparing that route with the"
                        + " palette's letter, and #312's wiring test"
                        + " reaches it by the same convention to"
                        + " compare what the two routes cost the"
                        + " running atlas; and #315's closing journey"
                        + " reaches Chart Options and the export item"
                        + " by the same convention on its way through"
                        + " the sprint; and #348 added none - its"
                        + " Settings language controls reach the"
                        + " dialog's own confirmation seam directly,"
                        + " where the tokens each selector stores are"
                        + " visible, while the public face journey"
                        + " presses the real OK and proves it arrives"
                        + " there; and #434's PlaceAndTimePanelTest is"
                        + " a headless content test of the dialog"
                        + " content's own kind - one panel class in two"
                        + " hosts, driven the way PlaceAndTimeDialogTest"
                        + " drives the same controls, with no window to"
                        + " press in, while the companion's window test"
                        + " presses for real; and #434's companion startup"
                        + " journey reaches View's Controls and Place and"
                        + " Time items by the recorded menu-item"
                        + " convention, and presses the companion's own"
                        + " control for real; #443's ChartOptionsControlsTest"
                        + " is a headless content test of the dialog"
                        + " content's own kind, driving one controls class"
                        + " in its two hosts, and it takes the place #443's"
                        + " first pull request freed when the globe test"
                        + " stopped pressing Restore Defaults by doClick; and #675"
                        + " added two control-mechanism files of the #261 kind -"
                        + " the toolbar's Place and Time and Controls buttons, and"
                        + " the range fields that follow the view radios - whose"
                        + " controls are driven headlessly there and pressed for"
                        + " real in the companion and Solar System journeys; and"
                        + " #752's BookmarkFieldsEditorTest is a headless content"
                        + " test of the dialog content's own kind, pressing the"
                        + " field rows' buttons where there is no window; and"
                        + " #758's FolderTableTest is the same kind for the folder"
                        + " table's content, pressing Open, the link button and the"
                        + " copy buttons where there is no window. A bound"
                        + " that bends when it is inconvenient is not a bound: " + doClick);
        assertTrue(postAction <= 4,
                "postActionEvent survives only in the named mechanism"
                        + " tests - the dialog content's, and #434's"
                        + " panel test, which commits a field in two"
                        + " hosts the same way: " + postAction);
    }

    @Test
    void theSixEvidenceClassesEachClaimTheRightArtifacts()
            throws IOException {
        // Guard G5, proven on one name from each class. The first
        // draft filed every PNG as inspection imagery - weakening
        // the renderer studies' byte contract - and the SOFA oracle
        // as artwork (review).
        assertEquals("deterministic-report",
                TestEvidenceScan.artifactClass("measurements.md"));
        assertEquals("byte-exact-fixture",
                TestEvidenceScan.artifactClass("reference-vectors.txt"),
                "the SOFA oracle is committed data with provenance,"
                        + " not artwork");
        assertEquals("byte-exact-fixture",
                TestEvidenceScan.artifactClass("reference-vectors.c"));
        assertEquals("byte-exact-fixture",
                TestEvidenceScan.artifactClass("jup365-boundary-1997.bsp"),
                "a kernel kept as a fixture is committed data pinned by"
                        + " digest (#473), never a renderer's drawing");
        assertEquals("byte-exact-fixture",
                TestEvidenceScan.artifactClass("saturn_tables.html"),
                "a published page retained whole as an authority is committed"
                        + " data pinned by digest (#574), never a renderer's drawing");
        assertEquals("byte-exact-fixture",
                TestEvidenceScan.artifactClass("saturn_tables.html.headers"));
        assertEquals("renderer-drawn",
                TestEvidenceScan.artifactClass("m31-08.png"),
                "a chart study keeps its byte-reproducibility"
                        + " contract");
        assertEquals("widget-rendered-inspection",
                TestEvidenceScan.artifactClass("controls-dialog.png"));
        assertEquals("widget-rendered-inspection",
                TestEvidenceScan.artifactClass("sidebar-dense.png"));
        assertEquals("session-photograph",
                TestEvidenceScan.artifactClass("dialog-real-dark.png"));
        assertEquals("captured-evidence",
                TestEvidenceScan.artifactClass(
                        "screenshot-dock-app.png"),
                "an operating-system screenshot is captured"
                        + " evidence, digest-pinned - never filed as"
                        + " artwork a command could regenerate");

        String report = Files.readString(REPORT);
        for (String named : List.of("deterministic-report",
                "byte-exact-fixture", "renderer-drawn",
                "widget-rendered-inspection", "session-photograph",
                "captured-evidence",
                "reference-vectors.txt",
                "scripts/reference-vectors.c",
                "dialog-real.png",
                "screenshot-dock-app.png")) {
            assertTrue(report.contains(named),
                    "the report names it: " + named);
        }
    }

    // ----------------------------------------------------------------

    private static long count(List<TestEvidenceScan.File> files,
                              String stateClass) {
        return files.stream()
                .filter(f -> f.stateClass().equals(stateClass)).count();
    }

    private static boolean identical(BufferedImage a, BufferedImage b) {
        if (a.getWidth() != b.getWidth()
                || a.getHeight() != b.getHeight()) {
            return false;
        }
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }
}

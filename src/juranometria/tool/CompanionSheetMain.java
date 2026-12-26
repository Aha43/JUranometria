package juranometria.tool;

import java.awt.Component;
import java.awt.Container;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import juranometria.meridian.MeridianModule;
import juranometria.sky.Observer;
import juranometria.ui.companion.CompanionStore;
import juranometria.ui.companion.CompanionWindow;
import juranometria.ui.language.InterfaceText;
import juranometria.ui.placeandtime.PlaceAndTimePanel;
import juranometria.ui.placeandtime.PlaceStore;

/**
 * The companion window, in both languages, for owner review (#434).
 *
 * <p>The production window with its one production section, Place and
 * Time, in a real window at the size its own policy states: open in
 * the light and the dark appearance, with the section collapsed, and
 * with an entry refused. The companion report carries what no picture
 * can - what each control is called, hovered and read out.
 *
 * <p>Process-wide state is the photographer's to put back: the
 * contract runs every generator in one process, and an earlier one may
 * leave a default font behind (#362).
 */
public final class CompanionSheetMain {

    /**
     * Application-sized: the companion states its own width and the
     * height its sections ask for, and packing it would photograph a
     * window no reader meets.
     */
    public static final SheetCapture.Kind CAPTURE_KIND =
            SheetCapture.Kind.APPLICATION_SIZED;

    private static Path out = Path.of("docs/studies/interface-language");

    /** One arrangement, and what it shows. */
    private record State(String name, boolean dark, boolean collapsed,
                         String refused, boolean deepSkyOpen,
                         boolean solarSystemOpen, boolean jupiterOpen,
                         boolean emphasisOpen) {
    }

    /** A chart switch that stands still: the section's photograph is not the chart's. */
    private static final class StillSwitch implements juranometria.ui.solar.BodyOnChart {
        private boolean shown;
        private final java.util.List<java.util.function.Consumer<Boolean>> listeners =
                new java.util.ArrayList<>();

        @Override
        public boolean showing() {
            return shown;
        }

        @Override
        public void show(boolean wanted) {
            shown = wanted;
            for (java.util.function.Consumer<Boolean> l : java.util.List.copyOf(listeners)) {
                l.accept(shown);
            }
        }

        @Override
        public void onChange(java.util.function.Consumer<Boolean> listener) {
            listeners.add(listener);
            listener.accept(shown);
        }
    }

    private static juranometria.solar.SolarSystemService loaded;

    /** The service, read once for every photograph. */
    private static synchronized juranometria.solar.SolarSystemService solarSystem() {
        if (loaded == null) {
            loaded = juranometria.solar.SolarSystemService.load();
        }
        return loaded;
    }

    /**
     * Both tabs in every state, as the application holds them since
     * #507: Chart with Chart controls, Emphasis (#525, introduced
     * collapsed; opened in "emphasis-open"), Place and Time and Chart Options
     * (its subject groups as first introduced - Deep sky collapsed, the
     * rest open); Solar System, chosen by "solar-system-open", Sun open
     * with its instant applied, Mercury, Venus, Moon and Jupiter collapsed.
     * "collapsed" collapses Place and Time.
     */
    /** The state that keeps the meridian fixed and runs the clock (#770). */
    private static final String CLOCK = "clock";

    private static final List<State> STATES = List.of(
            new State("open", false, false, null, false, false, false, false),
            new State("dark", true, false, null, false, false, false, false),
            new State("collapsed", false, true, null, false, false, false, false),
            new State("refused", false, false, "91", false, false, false, false),
            new State("deep-sky-open", false, true, null, true, false, false, false),
            new State("solar-system-open", false, true, null, false, true, false, false),
            // #486: Jupiter's group open, the Sun's collapsed, nothing
            // computed - the Jovian module's Show on chart box in place.
            new State("jupiter-open", false, true, null, false, true, true, false),
            // #525: the Emphasis group open on the Chart tab, the grid raised
            // through it - the one authority the toolbar's popup reads too.
            new State("emphasis-open", false, true, null, false, false, false, true),
            // #770: Place and Time open with the meridian kept fixed and
            // Clock mode running - both boxes set and the line under them.
            new State(CLOCK, false, false, null, false, false, false, false));

    private CompanionSheetMain() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && !args[0].isBlank()) {
            out = Path.of(args[0]);
        }
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.err.println("a window needs a display, and a stand-in"
                    + " panel is what the review rejected");
            System.exit(1);
        }
        Files.createDirectories(out);
        javax.swing.LookAndFeel before = UIManager.getLookAndFeel();
        boolean hadFont = UIManager.getDefaults().containsKey("defaultFont");
        Object font = hadFont ? UIManager.get("defaultFont") : null;
        PlaceAndTimeSheetMain.State oslo = PlaceAndTimeSheetMain.STATES.stream()
                .filter(state -> state.name().equals("oslo"))
                .findFirst().orElseThrow();
        StringBuilder said = new StringBuilder("""
                # Every word the companion says

                Issue #434. Generated by
                `juranometria.tool.CompanionSheetMain` from compiled
                application classes and their classpath resources.

                The production companion window on its two tabs (#507):
                Chart, holding its four production sections - the
                chart's controls, the same class the toolbar hosts; the
                Emphasis group (#525), one box per choice of the
                toolbar's Emphasis popup over the same chart; the same
                `PlaceAndTimePanel` the Place and Time dialog holds; and
                Chart Options - and Solar System, holding the
                same controls the Sun, Venus, Moon and Jupiter dialogs
                host as groups of their own, in a real window at the
                size the companion's own policy states. Place and Time is `PlaceAndTimeSheetMain`'s Oslo
                arrangement at its frozen instant.

                %s

                """.formatted(InterfaceLanguageStatus.statement("nb-NO")));
        try {
            SwingUtilities.invokeAndWait(() -> UIManager.put("defaultFont", null));
            for (String language : List.of("en", "nb-NO")) {
                said.append("## ").append(language.equals("en")
                        ? "English" : "Norsk bokmål").append(" (`")
                        .append(language).append("`)\n\n");
                int number = 1;
                for (State state : STATES) {
                    String name = "companion-" + language + "-" + number++
                            + "-" + state.name() + ".png";
                    said.append(sheet(language, state, oslo, out.resolve(name)));
                }
            }
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                UIManager.put("defaultFont", font);
                try {
                    UIManager.setLookAndFeel(before);
                } catch (javax.swing.UnsupportedLookAndFeelException gone) {
                    throw new IllegalStateException(gone);
                }
            });
        }
        Files.writeString(out.resolve("companion-strings.md"),
                said.toString(), StandardCharsets.UTF_8);
        System.out.println("companion sheets: " + 2 * STATES.size() + " images and "
                + out.resolve("companion-strings.md"));
    }

    private static String sheet(String language, State state,
                                PlaceAndTimeSheetMain.State place, Path to)
            throws Exception {
        Preferences node = Preferences.userRoot().node(
                "juranometria-study-companion-sheet-" + System.nanoTime());
        JFrame[] owner = new JFrame[1];
        CompanionWindow[] window = new CompanionWindow[1];
        PlaceAndTimePanel[] panel = new PlaceAndTimePanel[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                juranometria.app.UiTheme.apply(state.dark());
                InterfaceText words = InterfaceText.forLanguage(language);
                MeridianModule module = new MeridianModule(new Observer(
                        place.latitude(), place.eastLongitude(),
                        PlaceAndTimeSheetMain.WHEN));
                module.showing(place.meridian(), place.horizon(),
                        place.zenith());
                PlaceStore store = PlaceStore.forNode(node);
                store.save(place.latitude(), place.eastLongitude());
                owner[0] = new JFrame("study");
                window[0] = new CompanionWindow(owner[0], words,
                        CompanionStore.forNode(node));
                // Chart controls first (#450, ruled on #449), composed
                // through AtlasChrome from a stored language as the
                // toolbar sheet is, so the companion's controls are
                // photographed in the language the application hands
                // them, not one handed straight to them.
                juranometria.ui.language.SkyLanguageStore languages =
                        juranometria.ui.language.SkyLanguageStore.forNode(node);
                languages.save(languages.choice(
                        juranometria.app.Atlas.languages()).withInterface(language));
                juranometria.ui.ChartViewController navigation =
                        new juranometria.ui.ChartViewController(
                                juranometria.app.Atlas.assembler()::fits);
                juranometria.ui.InspectorToggle inspector =
                        new juranometria.ui.InspectorToggle();
                inspector.bind(() -> { }, () -> true);
                juranometria.app.AtlasChrome chrome = juranometria.app.AtlasChrome.of(
                        juranometria.ui.language.SkyLanguageSession.begin(languages,
                                juranometria.app.Atlas.languages()),
                        navigation, juranometria.app.Atlas.search(),
                        juranometria.app.Atlas.assembler(), inspector, "2.0.0",
                        () -> { }, new juranometria.chart.SelectionMode(),
                        new juranometria.ui.ZoomLock());
                juranometria.ui.ChartComponent chart =
                        new juranometria.ui.ChartComponent(
                                juranometria.app.Atlas.assembler(),
                                juranometria.ui.language.PageText.in(words));
                navigation.onChange(chart::setViewState);
                window[0].addSection("chartcontrols",
                        words.say("chartcontrols.title"),
                        chrome.companionControls(chart).inCompanion());
                // Pointer navigation directly after Chart controls (#691,
                // ruled on #690), open the first time, Free chosen.
                window[0].addSection("pointernavigation",
                        words.say("pointer.title"),
                        new juranometria.ui.PointerNavigationPanel(
                                new juranometria.ui.PointerDrag(), words));
                // Place and Time directly after Chart controls, then
                // Emphasis (#525) introduced collapsed over the same chart:
                // the application's order since #675 (stage 3).
                // The two session switches (#770) as the application's
                // Controller holds them, over this window's own chart
                // controls and a ticker that never fires: the photograph
                // is of the frozen instant.
                new juranometria.ui.ChartModuleHost(chart,
                        new juranometria.chart.SelectionModel(),
                        request -> navigation.recenter(request.centre()))
                        .attach(module);
                juranometria.ui.placeandtime.MeridianHold hold =
                        new juranometria.ui.placeandtime.MeridianHold(
                                navigation, module,
                                () -> PlaceAndTimeSheetMain.WHEN,
                                (period, read) -> () -> { }, () -> false);
                panel[0] = new PlaceAndTimePanel(module, store,
                        hold::readClock, words, hold);
                if (state.name().equals(CLOCK)) {
                    hold.fix(true);
                    hold.clock(true);
                    if (!hold.running()) {
                        throw new IllegalStateException(
                                "the clock state did not start the clock");
                    }
                }
                window[0].addSection("placeandtime",
                        words.say("placeandtime.title"), panel[0]);
                juranometria.ui.EmphasisControls emphasis =
                        new juranometria.ui.EmphasisControls(chart, words);
                window[0].addSection("emphasis", words.say("emphasis.title"),
                        emphasis.inController(), true);
                if (state.emphasisOpen()) {
                    emphasis.choose(juranometria.render.ChartStructure.EQUATORIAL_GRID);
                }
                CompanionStore companionStore = CompanionStore.forNode(node);
                // Solar System (#458, ruled on #457): the Sun and Moon
                // groups over sessions of their own and a chart switch
                // standing in for the module's - the photograph is of
                // the groups, not of the chart. Sun open, Moon collapsed;
                // its tab chosen for the state that shows it.
                juranometria.sky.Observer observer = new juranometria.sky.Observer(
                        place.latitude(), place.eastLongitude(),
                        PlaceAndTimeSheetMain.WHEN);
                juranometria.solar.SolarSystemService solar = solarSystem();
                if (state.jupiterOpen()) {
                    companionStore.saveCollapsed(
                            juranometria.ui.solar.SolarSystemSection.ID + ".sun", true);
                    companionStore.saveCollapsed(
                            juranometria.ui.solar.SolarSystemSection.ID + ".jupiter", false);
                }
                juranometria.ui.solar.SolarSystemSection solarSection =
                        new juranometria.ui.solar.SolarSystemSection(
                                new juranometria.ui.solar.SolarTableSession(
                                        () -> observer, solar,
                                        juranometria.ui.solar.SolarTable.sun()),
                                // Mercury's group (#530), between the Sun's
                                // and Venus's, as the application holds it:
                                // introduced collapsed, computing nothing.
                                new juranometria.ui.solar.SolarTableSession(
                                        () -> observer, solar,
                                        juranometria.ui.solar.SolarTable.mercury()),
                                // Venus's group (#502), between Mercury's
                                // and the Moon's, as the application holds
                                // it: introduced collapsed, computing nothing.
                                new juranometria.ui.solar.SolarTableSession(
                                        () -> observer, solar,
                                        juranometria.ui.solar.SolarTable.venus()),
                                new juranometria.ui.solar.SolarTableSession(
                                        () -> observer, solar,
                                        juranometria.ui.solar.SolarTable.moon()),
                                // The Sun's switch, Venus's absent as before,
                                // the Moon's: the photograph is of the groups.
                                new StillSwitch(), null, new StillSwitch(),
                                // Jupiter's group (#474) with the Jovian
                                // module's switch (#484, #486), as the
                                // application's Controller holds it;
                                // introduced collapsed, it computes nothing,
                                // so the pack is never read.
                                new juranometria.ui.solar.JovianTableSession(
                                        () -> observer,
                                        juranometria.solar.JovianSystemService::load),
                                new StillSwitch(), null, words);
                // Saturn's group (#576) after Jupiter's, as the application's
                // Controller holds it: introduced collapsed, it computes
                // nothing, so the pack is never read.
                // Mars's group (#603) between the Moon's and Jupiter's, as the
                // application's Controller holds it: introduced collapsed, it
                // computes nothing, so the packs are never read.
                solarSection.withMars(new juranometria.ui.solar.MarsTableSession(
                        () -> observer, juranometria.solar.MarsService::load), words);
                solarSection.withSaturn(new juranometria.ui.solar.SaturnTableSession(
                        () -> observer, juranometria.solar.SaturnSystemService::load), words);
                // Uranus's group (#635) after Saturn's, as the application's
                // Controller holds it: introduced collapsed, it computes
                // nothing, so the pack is never read.
                solarSection.withUranus(new juranometria.ui.solar.UranusTableSession(
                        () -> observer, juranometria.solar.UranusService::load), words);
                // Neptune's group (#656) after Uranus's, as the application's
                // Controller holds it: introduced collapsed, it computes
                // nothing, so the pack is never read.
                solarSection.withNeptune(new juranometria.ui.solar.NeptuneTableSession(
                        () -> observer, juranometria.solar.NeptuneService::load), words);
                // The tab opens with the chart's instant and Update to now
                // (#259, ruling 9 on #556), as the application holds it.
                solarSection.showChartInstant(() -> observer, listener -> () -> { },
                        () -> { });
                // Since #507 the Solar System is a tab after Chart, its
                // groups standing on it directly; "solar-system-open"
                // chooses that tab.
                window[0].addTab("solarsystem", words.say("companion.tab.solarsystem"),
                        solarSection.inController(companionStore, words));
                // Bookmarks (#681): the permanent third tab, over an empty
                // in-memory library, so the strip reads as the application's.
                window[0].addTab(juranometria.ui.bookmark.BookmarksPanel.TAB,
                        words.say("companion.tab.bookmarks"),
                        new juranometria.ui.bookmark.BookmarksPanel(words,
                                new juranometria.bookmark.InMemoryBookmarkLibrary(
                                        juranometria.bookmark.Library.empty("study")),
                                new juranometria.ui.bookmark.BookmarksPanel.Host() {
                                    @Override
                                    public juranometria.ui.bookmark.BookmarkOpener.Report open(
                                            juranometria.bookmark.Node.Bookmark bookmark) {
                                        throw new IllegalStateException("a photograph opens nothing");
                                    }

                                    @Override
                                    public juranometria.ui.bookmark.BookmarkCapture.Proposal now() {
                                        throw new IllegalStateException("a photograph edits nothing");
                                    }
                                }, juranometria.bookmark.Subject::id));
                if (state.solarSystemOpen()) {
                    window[0].tabs().choose("solarsystem");
                    if (!state.jupiterOpen()) {
                        solarSection.sun().apply();
                    }
                }
                window[0].addSection("chartoptions",
                        words.say("chartoptions.title"),
                        new juranometria.app.ChartOptionsControls(
                                new juranometria.app.ChartOptionsController(
                                        juranometria.app.ChartOptionsStore.forNode(node)),
                                () -> false,
                                // The ecliptic's switch (#675): the Chart group
                                // shows the Ecliptic box a reader gets.
                                juranometria.ui.ecliptic.EclipticSession.of(new juranometria.ecliptic.EclipticModule(), juranometria.ui.ecliptic.EclipticStore.forNode(node)),
                                // The selected-object box's switch (#692).
                                new juranometria.ui.selection.SelectedObjectSwitch(
                                        juranometria.ui.selection.SelectedObjectStore.forNode(node)),
                                words).inCompanion(companionStore,
                                words));
                // The slim row under the tabs (#699): Keep one section open,
                // off as a reader first gets it.
                window[0].setFooter(new juranometria.ui.companion.OneSectionOpen(
                        companionStore).checkBox(words));
                // Sections by name, not by position (#675 reordered them).
                if (state.collapsed()) {
                    section(window[0], "placeandtime").heading().doClick();
                }
                if (state.emphasisOpen()) {
                    section(window[0], "emphasis").heading().doClick();
                }
                if (state.deepSkyOpen()) {
                    deepSkyHeading(section(window[0], "chartoptions")).doClick();
                }
                if (state.refused() != null) {
                    JTextField latitude = (JTextField) named(panel[0],
                            "latitudeField");
                    latitude.setText(state.refused());
                    latitude.postActionEvent();
                }
                window[0].applySizePolicy();
            });
            SwingUtilities.invokeAndWait(() -> { });
            JComponent content = (JComponent) window[0].getContentPane();
            SheetCapture.write(window[0], content,
                    SheetCapture.applicationSized(
                            "CompanionWindow.applySizePolicy",
                            new SheetCapture.ApplicationPolicy() {
                                @Override
                                public java.awt.Dimension declaredContent() {
                                    return window[0].sizePolicyContent();
                                }

                                @Override
                                public void apply() {
                                    window[0].applySizePolicy();
                                }
                            }),
                    to);
            StringBuilder rows = new StringBuilder();
            rows.append("### ").append(state.name()).append("\n\n")
                    .append("![](").append(to.getFileName()).append(")\n\n")
                    .append("| shown | hovered | spoken as | read out |\n")
                    .append("|---|---|---|---|\n")
                    .append("| ").append(cell(window[0].getTitle()))
                    .append(" | — | ")
                    .append(cell(window[0].getAccessibleContext()
                            .getAccessibleName()))
                    .append(" | ")
                    .append(cell(window[0].getAccessibleContext()
                            .getAccessibleDescription()))
                    .append(" |\n")
                    .append(tabRows(window[0].tabs()))
                    .append(describe(content)).append('\n');
            return rows.toString();
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                if (window[0] != null) {
                    window[0].dispose();
                }
                if (owner[0] != null) {
                    owner[0].dispose();
                }
            });
            try {
                node.removeNode();
            } catch (java.util.prefs.BackingStoreException leaving) {
                // An empty node is a blemish, not a failure.
            }
        }
    }

    /**
     * The strip and its tabs (#507): the strip's spoken name and
     * explanation, then each tab's title as shown and as spoken, the
     * chosen one marked - a tab is not a component, so the walk below
     * never meets it.
     */
    private static String tabRows(juranometria.ui.companion.CompanionTabs tabs) {
        StringBuilder rows = new StringBuilder();
        rows.append("| — | — | ")
                .append(cell(tabs.getAccessibleContext().getAccessibleName()))
                .append(" | ")
                .append(cell(tabs.getAccessibleContext().getAccessibleDescription()))
                .append(" |\n");
        for (int i = 0; i < tabs.getTabCount(); i++) {
            rows.append("| ").append(i == tabs.getSelectedIndex() ? "\u25be " : "")
                    .append(cell(tabs.getTitleAt(i)))
                    .append(" | — | ")
                    .append(cell(tabs.getAccessibleContext().getAccessibleChild(i)
                            .getAccessibleContext().getAccessibleName()))
                    .append(" | — |\n");
        }
        return rows.toString();
    }

    /** The Deep sky group's heading inside the Chart Options section. */
    /** The Chart tab's section of that id. */
    private static juranometria.ui.companion.CompanionSection section(
            juranometria.ui.companion.CompanionWindow window, String id) {
        for (juranometria.ui.companion.CompanionSection each : window.sections()) {
            if (("section." + id).equals(each.getName())) {
                return each;
            }
        }
        throw new IllegalStateException("no section " + id);
    }

    private static javax.swing.AbstractButton deepSkyHeading(Component root) {
        return (javax.swing.AbstractButton) named(root,
                "heading.chartoptions.deepsky");
    }

    private static Component named(Component root, String name) {
        if (name.equals(root.getName())) {
            return root;
        }
        if (root instanceof Container container) {
            for (Component child : container.getComponents()) {
                Component found = named(child, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** Every visible control's four texts, in reading order. */
    private static String describe(Component from) {
        StringBuilder rows = new StringBuilder();
        for (Component control : reading(from)) {
            if (!(control instanceof JComponent said) || !control.isVisible()
                    || control instanceof juranometria.ui.companion.CompanionTabs) {
                // The strip and its tabs are the rows above (#507).
                continue;
            }
            String shown = control instanceof AbstractButton button
                    ? button.getText()
                    : control instanceof JLabel label ? label.getText()
                    : control instanceof JTextField field ? field.getText()
                    : null;
            String hovered = said.getToolTipText();
            String name = said.getAccessibleContext() == null ? null
                    : said.getAccessibleContext().getAccessibleName();
            String read = said.getAccessibleContext() == null ? null
                    : said.getAccessibleContext().getAccessibleDescription();
            if (blank(shown) && blank(hovered) && blank(name) && blank(read)) {
                continue;
            }
            rows.append("| ").append(cell(shown))
                    .append(" | ").append(cell(hovered))
                    .append(" | ").append(cell(name))
                    .append(" | ").append(cell(read)).append(" |\n");
        }
        return rows.toString();
    }

    private static List<Component> reading(Component from) {
        List<Component> found = new ArrayList<>();
        if (!(from instanceof Container container) || !from.isVisible()) {
            return found;
        }
        for (Component child : container.getComponents()) {
            if (!child.isVisible()) {
                continue;
            }
            found.add(child);
            found.addAll(reading(child));
        }
        return found;
    }

    private static boolean blank(String text) {
        return text == null || text.isBlank();
    }

    private static String cell(String text) {
        return blank(text) ? "—" : ChartOptionsSheetMain.plainText(text)
                .replace("|", "\\|");
    }
}

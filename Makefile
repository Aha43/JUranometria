APP_NAME   := JUranometria
MAIN_CLASS := juranometria.app.JUranometriaMain
MAIN_JAR   := $(APP_NAME).jar

SRC_DIR      := src
TEST_DIR     := test
LIB_DIR      := lib
TEST_LIB_DIR := lib/test
BUILD_DIR    := build
CLASSES_DIR  := $(BUILD_DIR)/classes
TEST_CLASSES := $(BUILD_DIR)/test-classes
APP_DIR      := $(BUILD_DIR)/app

SOURCES      := $(shell find $(SRC_DIR) -name "*.java")
TEST_SOURCES := $(shell find $(TEST_DIR) -name "*.java" 2>/dev/null)

# The single authoritative dependency pin set, shared with the
# bootstrap script.
include scripts/lib-versions.env

# Java toolchain. The build selects its own JDK rather than trusting
# whichever one leads the shell PATH, which is commonly an older
# release (issue #136). Precedence: an explicit JAVA_HOME, then a
# local Homebrew openjdk@21, then the PATH tools.
#   make JAVA_HOME=/path/to/jdk21 test
REQUIRED_JDK := 21

ifneq ($(origin JAVA_HOME), undefined)
  # An explicit JAVA_HOME is authoritative: its tools are used as
  # given, and a missing or unusable JDK there stops the build with a
  # readable message - never a silent fallback to whatever leads the
  # PATH (PR #138 review).
  JDK_BIN := $(JAVA_HOME)/bin/
else
  BREW_JDK := $(shell brew --prefix openjdk@$(REQUIRED_JDK) 2>/dev/null)
  ifneq ($(BREW_JDK),)
    BREW_JDK_HOME := $(BREW_JDK)/libexec/openjdk.jdk/Contents/Home
    ifneq ($(wildcard $(BREW_JDK_HOME)/bin/javac),)
      JDK_BIN := $(BREW_JDK_HOME)/bin/
    endif
  endif
endif

JAVAC := $(JDK_BIN)javac
JAVA  := $(JDK_BIN)java
JAR   := $(JDK_BIN)jar

REQUIRED_LIBS := 	$(LIB_DIR)/flatlaf-$(FLATLAF_VERSION).jar 	$(LIB_DIR)/flatlaf-extras-$(FLATLAF_VERSION).jar 	$(LIB_DIR)/jsvg-$(JSVG_VERSION).jar
JUNIT_JAR := $(TEST_LIB_DIR)/junit-platform-console-standalone-$(JUNIT_VERSION).jar

.PHONY: all help clean classes ecliptic-longitude-study meteor-shower-study meteor-shower-pages meteor-radiant-study bookmarks-study guide-and-explain-study complete-figures-study whole-sky-study jar app run run-log test classify below-horizon-study globe-study globe-frame-study globe-density-study globe-furniture-study globe-grid-study globe-grid-fade-study globe-limb-study globe-family-study globe-name-study globe-pointing-study globe-module-study globe-export-study globe-drag-study chart-image constellation-study identify-study furniture-study deep-sky-study deep-sky-occlusion-study application-mark-study on-this-page-study wider-field-study chart-sheet-study overview-study overview-ink-study label-study released-text toggle-shortcut-study control-explanation-study sky-language-study evidence-contracts-ci evidence-provenance icons check-libs check-jdk dist app-image

all: app

help:
	@echo "Usage: make <target>"
	@echo ""
	@echo "  all    Build the app (default)"
	@echo "  run    Build and launch the app (also logs to build/run.log)"
	@echo "  run-log  What the last run said, and whether it threw"
	@echo "  test         Compile and run unit tests"
	@echo "  classify     Which CI route the change since BASE (origin/main) takes: narrow or wide (#398)"
	@echo "  chart-image  Write the deterministic reference chart image"
	@echo "  import-allsky     Regenerate the bright-sky all-sky pack from pinned inputs"
	@echo "  regional-study    Render the Sprint 6 regional-zoom candidate charts"
	@echo "  constellation-study  Render the Sprint 7 constellation-geography study"
	@echo "  import-constellations  Regenerate the bundled constellation-geography pack"
	@echo "  import-star-identities  Regenerate the bundled star-identity pack"
	@echo "  import-meteor-showers   Regenerate the bundled meteor-shower pack"
	@echo "  import-solar-system  Regenerate the bundled Solar System ephemeris pack from pinned inputs"
	@echo "  sun-study    Write the first Sun table from the bundled pack (issue #399)"
	@echo "  moon-study   Write the first Moon table from the bundled pack (issue #407)"
	@echo "  solar-cartography-study  Measure the Sun and Moon on the atlas's pages, with mockups (issue #414)"
	@echo "  companion-window-study  Measure Place and Time for a companion window, with mockups (issue #433)"
	@echo "  chart-options-companion-study  Measure Chart Options for the companion, with mockups (issue #442)"
	@echo "  clean-chart-study       Measure the toolbar's controls in the companion and the chart without its toolbar (issue #449)"
	@echo "  solar-system-controls-study  Measure the Sun and Moon tables in the Controller, with mockups (issue #457)"
	@echo "  jovian-system-study  Propose the Jupiter and Galilean-moons table from the kept Horizons fixtures, with mockups and diagrams (issue #472)"
	@echo "  jovian-pack-study    Cut and measure the Jovian excerpt of jup365.bsp against its source (issue #472)"
	@echo "  mars-pack-study      Cut and prove every candidate Mars kernel from mar099s.bsp and de440s.bsp, and measure Mars's centre against its barycentre (issue #601)"
	@echo "  neptune-pack-study   Cut and prove every candidate Neptune kernel from nep098_part-1.bsp and de440s.bsp, and measure Neptune's centre against its barycentre (issue #654)"
	@echo "  uranus-pack-study    Cut and prove every candidate Uranus kernel from ura184_part-3.bsp and de440s.bsp, and measure Uranus's centre against its barycentre (issue #633)"
	@echo "  saturn-system-study  Propose the Saturn table, moons and ring geometry from the kept fixtures, with mockups and diagrams (issue #574)"
	@echo "  venus-system-study   Propose the Venus table and the cartography handoff from the kept Horizons fixtures, with mockups and diagrams (issue #500)"
	@echo "  venus-pack-study venus-system-study     Cut and measure the Venus excerpt of de440s.bsp in both layouts, with the released packs held (issue #500)"
	@echo "  mercury-pack-study   Cut and measure the Mercury kernel the planets-pack builder would add, with the released packs held (issue #528)"
	@echo "  mercury-system-study Propose the Mercury table and the cartography handoff from the kept Horizons fixtures, with mockups and diagrams (issue #528)"
	@echo "  spk-boundary-fixture  Cut the JUP365 segment-split test fixture from jup365.bsp and prove it against its source (issue #473)"
	@echo "  import-jovian-system  Build the Jovian System pack from jup365.bsp and pck00011.tpc, proved against the sources (issue #473)"
	@echo "  venus-table-study    Write the first Venus table from the bundled packs (issue #501)"
	@echo "  venus-accuracy-report  The Venus service against Horizons and Espenak, the report the tests hold (issue #501)"
	@echo "  mercury-table-study  Write the first Mercury table from the bundled packs (issue #529)"
	@echo "  mercury-accuracy-report  The Mercury service against Horizons and Espenak, the report the tests hold (issue #529)"
	@echo "  import-planets       Build the planets pack (one DE440 kernel per planet) from de440s.bsp and pck00011.tpc, proved against the sources (issue #501)"
	@echo "  jovian-accuracy-report  The Jovian service against Horizons, the report the tests hold (issue #473)"
	@echo "  import-saturn-system  Build the Saturn System pack from sat441.bsp, pck00011.tpc and the PDS ring table, proved against the sources (issue #575)"
	@echo "  mars-accuracy-report The Mars service against Horizons and Espenak, by era, beside the targets ruled on #601 (issue #602)"
	@echo "  mars-table-study     The first Mars table: Mars, Phobos and Deimos for the established observers and cases (issue #602)"
	@echo "  import-mars-system    Build the Mars System pack (Phobos, Deimos) from mar099s.bsp and pck00011.tpc, proved against the sources (issue #602)"
	@echo "  import-uranus-system  Build the Uranus System pack (the DE442 barycentre and the five major moons) from ura184_part-3.bsp and pck00011.tpc, proved against the source (issue #634)"
	@echo "  import-neptune-system Build the Neptune System pack (the DE442 barycentre, Triton and Nereid) from nep098_part-1.bsp and pck00011.tpc, proved against the source (issue #655)"
	@echo "  neptune-accuracy-report Measure the Neptune service against the #654 Horizons fixtures and targets (issue #655)"
	@echo "  saturn-accuracy-report  The Saturn service against Horizons and the named cases, the report the tests hold (issue #575)"
	@echo "  saturn-table-study    The first Saturn table: Saturn, the rings and the seven moons for the established observers and cases (issue #575)"
	@echo "  jovian-cartography-study  Measure Jupiter and the moons on the atlas's pages, with mockups (issue #482)"
	@echo "  venus-cartography-study  Measure Venus on the atlas's pages and the fields below 1°, with mockups (issue #512)"
	@echo "  sun-on-the-chart-study  The Sun on production pages through the module (issue #415)"
	@echo "  jupiter-on-the-chart-study  Jupiter and its moons on production pages (issue #486)"
	@echo "  moon-on-the-chart-study The Moon on production pages, and the lunation as a row of phases (issue #416)"
	@echo "  venus-on-the-chart-study Venus on production pages, and the 2026-27 apparition as a row of phases (issue #514)"
	@echo "  solar-system-labels-study The Solar System labels raised as one emphasis class on production pages (issue #526)"
	@echo "  mercury-cartography-study Mercury on the page under rules T and M, and the 0.5 and 0.25 degree candidates (issue #539)"
	@echo "  saturn-cartography-study Saturn, its rings and the seven moons on the atlas's pages, with mock-ups (issue #578)"
	@echo "  saturn-on-the-chart-study  Saturn's figure on production pages (issue #579)"
	@echo "  meridian-ticks-study   The meridian's graduation on production pages, three densities, the bodies invariant (issue #515)"
	@echo "  meridian-readout-study One altitude readout on the meridian at narrow fields, the candidates mocked up (issue #563)"
	@echo "  bookmarks-study   Bookmarks as saved views: schema, round trips, restoration, recovery and sketches (issue #497)"
	@echo "  guide-and-explain-study  Constrained pointer dragging and the selected-object box, measured (issue #690)"
	@echo "  complete-figures-study  Complete constellation figures under an absolute stellar limit, as built (issue #571)"
	@echo "  meteor-shower-study Meteor showers at chart time: sources, radiant rule, dates, the shower night (issue #715; needs imports/raw/meteor-showers)"
	@echo "  meteor-shower-pages A radiant at chart time on the ordinary chart and the whole sky: seam ink and a candidate glyph (issue #715)"
	@echo "  whole-sky-study    The whole sky at one chart time, as built: pages, words, seam, subdue, the journey (issue #687)"
	@echo "  ecliptic-longitude-study  Ecliptic-longitude ticks and a solar-longitude marker, mocked over production pages (issue #719)"
	@echo "  meteor-radiant-study  Meteor showers at chart time, as built: pages, the panel's words, the facts the article cites (issue #716)"
	@echo "  pan-study         Measure the Sprint 8 grab-to-pan geometry and costs"
	@echo "  chart-options-study  Render the Sprint 12 chart-options candidates"
	@echo "  star-identity-study  Measure and render the Sprint 13 star-identity candidates"
	@echo "  zoom-study        Measure the Sprint 14 pointer-centred zoom geometry"
	@echo "  grid-study        Measure and render the Sprint 15 coordinate-grid candidates"
	@echo "  bayer-study       Measure and render the Sprint 17 Bayer-Flamsteed candidates"
	@echo "  overview-study    Measure and render the Sprint 30 overview-projection candidates"
	@echo "  overview-ink-study  Measure overview ink on pages the production renderer drew"
	@echo "  label-study  Measure how labels share a page"
	@echo "  globe-study       Draw the Sprint 32 celestial-globe candidate hemispheres"
	@echo "  globe-frame-study Compare how much of the page the globe disc fills"
	@echo "  globe-density-study Measure how much sky a hemisphere can carry"
	@echo "  globe-furniture-study Measure what each layer costs a hemisphere"
	@echo "  globe-grid-study  Measure the globe grid's gaps by radius"
	@echo "  globe-grid-fade-study How faint the globe grid goes at its limb"
	@echo "  globe-family-study Which object families a hemisphere can carry"
	@echo "  globe-name-study  Whether a hemisphere's names name anything"
	@echo "  globe-pointing-study What a pixel is worth on a globe"
	@echo "  globe-drag-study  What a drag does near the limb"
	@echo "  released-text     List the text every released page draws"
	@echo "  dist              Build and verify the portable fallback ZIP"
	@echo "  app-image         Build and verify this platform's native application image"
	@echo "  clean        Delete build output"

clean:
	rm -rf $(BUILD_DIR)

# Stop with a readable instruction instead of compiler errors when the
# downloaded dependencies are missing (issue #80).
check-libs:
	@missing=0; \
	for jar in $(REQUIRED_LIBS) $(JUNIT_JAR); do \
		if [ ! -f "$$jar" ]; then echo "Missing dependency: $$jar"; missing=1; fi; \
	done; \
	if [ "$$missing" != "0" ]; then \
		echo "Run scripts/download-libs.sh to fetch the pinned dependencies."; \
		exit 1; \
	fi

# Stop with a readable message naming the required and detected
# versions instead of confusing compiler errors when the resolved
# toolchain is older than the recorded minimum (issue #136).
check-jdk:
	@if ! command -v $(JAVAC) >/dev/null 2>&1; then \
		echo "No javac found at: $(JAVAC)"; \
		echo "Install JDK $(REQUIRED_JDK) or later, or set JAVA_HOME."; \
		exit 1; \
	fi; \
	found=$$($(JAVAC) -version 2>&1 | sed -nE 's/^javac ([0-9]+).*/\1/p' | head -n 1); \
	case "$$found" in \
		''|*[!0-9]*) found=0 ;; \
	esac; \
	if [ "$$found" -lt $(REQUIRED_JDK) ]; then \
		echo "JUranometria needs JDK $(REQUIRED_JDK) or later."; \
		echo "  Using: $(JAVAC)"; \
		echo "  Found: $$($(JAVAC) -version 2>&1)"; \
		echo "Install it (brew install openjdk@$(REQUIRED_JDK)) or set JAVA_HOME."; \
		exit 1; \
	fi

classes: check-jdk check-libs
	rm -rf $(CLASSES_DIR)
	mkdir -p $(CLASSES_DIR)
	$(JAVAC) \
		--release 21 \
		-cp "$(LIB_DIR)/*" \
		-d $(CLASSES_DIR) \
		$(SOURCES)
	@if [ -d $(SRC_DIR)/resources ]; then cp -r $(SRC_DIR)/resources $(CLASSES_DIR)/; fi
	cp VERSION $(CLASSES_DIR)/
	@# The language index is DERIVED from the packs present, never
	@# maintained by hand: adding a pack under src/resources/sky-language
	@# is enough, and nothing lists the languages anywhere (#348).
	@$(JAVA) -cp "$(CLASSES_DIR)" juranometria.tool.SkyLanguageIndexMain \
		$(CLASSES_DIR)
	@# The interface index is derived the same way, from its OWN
	@# directory and its own schema. Two indexers, not one with a
	@# flag: the sky's names and the controls' words are settings a
	@# reader chooses separately, and a shared indexer would put the
	@# only thing keeping them apart inside a branch. Unlike the
	@# chart index, this one refuses to be empty - an atlas whose
	@# controls speak no language is a broken build (#348).
	@$(JAVA) -cp "$(CLASSES_DIR)" \
		juranometria.tool.InterfaceLanguageIndexMain $(CLASSES_DIR)

# FlatLaf loads a native library for platform window integration; on
# JDK 24+ (JEP 472) that is a restricted call needing explicit
# permission. The manifest attribute grants it for java -jar; the run
# target passes the launcher flag for the -cp launch. See
# docs/development.md, "Native access".
jar: classes
	mkdir -p $(APP_DIR)
	printf 'Enable-Native-Access: ALL-UNNAMED\nClass-Path: lib/flatlaf-$(FLATLAF_VERSION).jar \n lib/flatlaf-extras-$(FLATLAF_VERSION).jar \n lib/jsvg-$(JSVG_VERSION).jar\n' > $(BUILD_DIR)/manifest-extra.mf
	$(JAR) \
		--create \
		--date=2026-01-01T00:00:00Z \
		--file $(APP_DIR)/$(MAIN_JAR) \
		--manifest $(BUILD_DIR)/manifest-extra.mf \
		--main-class $(MAIN_CLASS) \
		-C $(CLASSES_DIR) .

app: jar
	rm -rf $(APP_DIR)/lib
	mkdir -p $(APP_DIR)/lib
	cp $(LIB_DIR)/*.jar $(APP_DIR)/lib/

# Where a run's own words go, kept as well as shown.
#
# Swing prints an uncaught exception from the event thread to stderr
# and carries on: the window looks fine, the reader notices nothing,
# and the only record scrolls past in a terminal nobody was watching.
# So the run is teed - the terminal still shows everything live, and
# build/run.log keeps it to read afterwards - and the tail of the
# recipe says whether anything was thrown, because a log you have to
# remember to open is a log you find out about too late.
#
# Appended, never truncated, with a dated banner per run: the
# interesting case is usually "it happened that time and not this
# time", which a file overwritten on every launch cannot answer.
RUN_LOG := $(BUILD_DIR)/run.log

# Everything since the last banner. Named once because three recipes
# want it, and awk rather than sed because the sed idiom for it is
# GNU's and this is the target most likely to be run on a Mac.
LAST_RUN = awk '/^==== /{buf=""} {buf = buf $$0 "\n"} \
	END{printf "%s", buf}' $(RUN_LOG)

# The thrown lines of the last run, and nothing else.
THROWN = $(LAST_RUN) | grep -E '(Exception|Error|Throwable)'

run: SHELL := /bin/bash
run: app
	@mkdir -p $(BUILD_DIR)
	@printf '\n==== %s  make run\n' "$$(date '+%Y-%m-%d %H:%M:%S')" \
		>> $(RUN_LOG)
	@echo "  this run is also being written to $(RUN_LOG)"
	@set -o pipefail; $(JAVA) \
		--enable-native-access=ALL-UNNAMED \
		-cp "$(APP_DIR)/$(MAIN_JAR):$(APP_DIR)/lib/*" \
		$(MAIN_CLASS) 2>&1 | tee -a $(RUN_LOG); \
		status=$$?; \
		thrown=$$($(THROWN) -c || true); \
		if [ "$$thrown" -gt 0 ]; then \
			echo ""; \
			echo "  $$thrown line(s) in this run named an exception."; \
			echo "  The application may have carried on regardless -"; \
			echo "  Swing catches what the event thread throws - so"; \
			echo "  read them even if nothing looked wrong:"; \
			echo ""; \
			$(THROWN) | head -5 | sed 's/^/      /'; \
			echo ""; \
			echo "  All of it: $(RUN_LOG)"; \
		fi; \
		exit $$status

# What the last run said, for when the terminal is gone.
#
# The summary make run prints scrolls away with the window it was in,
# and the question afterwards is always the same one: did that launch
# throw anything, and what. This answers it without launching
# anything, which matters when what is being asked about is a run that
# looked fine.
run-log: SHELL := /bin/bash
run-log:
	@if [ ! -f $(RUN_LOG) ]; then \
		echo "  no run has been logged yet: $(RUN_LOG)"; \
		echo "  make run writes it"; \
		exit 0; \
	fi; \
	printf '  the last run, from %s\n' \
		"$$(grep '^==== ' $(RUN_LOG) | tail -1 | sed 's/^==== //')"; \
	thrown=$$($(THROWN) -c || true); \
	if [ "$$thrown" -eq 0 ]; then \
		echo "  threw nothing."; \
	else \
		echo "  threw $$thrown line(s):"; \
		echo ""; \
		$(THROWN) | sed 's/^/      /'; \
	fi; \
	echo ""; \
	echo "  the whole log: $(RUN_LOG)"

chart-image: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.app.ChartImageMain

import-allsky: classes
	$(JAVA) -cp "$(CLASSES_DIR)" juranometria.tool.AllSkyPackMain

import-constellations: classes
	$(JAVA) -cp "$(CLASSES_DIR)" juranometria.tool.ConstellationPackMain

import-solar-system: classes
	$(JAVA) -cp "$(CLASSES_DIR)" juranometria.tool.SolarSystemPackMain

# The Jovian service against Horizons (issue #473): the accuracy report
# the tests hold, written as a kept record.
jovian-accuracy-report: classes
	mkdir -p docs/studies/jovian-system
	$(JAVA) -Xmx2g -cp "$(CLASSES_DIR)" juranometria.tool.JovianAccuracyReportMain \
		> docs/studies/jovian-system/service-accuracy.md
	@echo "written to docs/studies/jovian-system/service-accuracy.md"

# The Saturn System pack (issue #575): two modified excerpts of sat441.bsp
# proved against their source and against the released de440s.bsp, the
# PCK constants and the PDS ring radii copied into the manifest, the
# released Solar System, Jovian and planets packs proved untouched.
import-saturn-system: classes
	$(JAVA) -Xmx6g -cp "$(CLASSES_DIR)" juranometria.tool.SaturnPackMain

# The Mars service against Horizons and Espenak (issue #602): the accuracy
# report the tests hold.
mars-accuracy-report: classes
	mkdir -p docs/studies/mars-system
	$(JAVA) -Xmx2g -cp "$(CLASSES_DIR)" juranometria.tool.MarsAccuracyReportMain \
		> docs/studies/mars-system/service-accuracy.md

# The first Mars table (issue #602): the service's answers in the ruled
# card and moon columns, for the owner to read before any surface.
mars-table-study: classes
	mkdir -p docs/studies/mars-system
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.MarsTableStudyMain \
		> docs/studies/mars-system/table-measurements.md

# The Mars System pack (issue #602, as ruled on #601): Phobos and Deimos
# from mar099s.bsp, 2000 to the exclusive 2050-01-01 TDB boundary.
import-mars-system: classes
	$(JAVA) -Xmx3g -cp "$(CLASSES_DIR)" juranometria.tool.MarsSystemPackMain

# The Uranus service against Horizons and Espenak (issue #634): the
# accuracy report the tests hold.
uranus-accuracy-report: classes
	mkdir -p docs/studies/uranus-system
	$(JAVA) -Xmx2g -cp "$(CLASSES_DIR)" juranometria.tool.UranusAccuracyReportMain \
		> docs/studies/uranus-system/service-accuracy.md

import-uranus-system: classes
	$(JAVA) -Xmx3g -cp "$(CLASSES_DIR)" juranometria.tool.UranusSystemPackMain

neptune-accuracy-report: classes
	mkdir -p docs/studies/neptune-system
	$(JAVA) -Xmx2g -cp "$(CLASSES_DIR)" juranometria.tool.NeptuneAccuracyReportMain \
		> docs/studies/neptune-system/service-accuracy.md

import-neptune-system: classes
	$(JAVA) -Xmx3g -cp "$(CLASSES_DIR)" juranometria.tool.NeptuneSystemPackMain

# The Saturn service against Horizons and the named cases (issue #575):
# the accuracy report the tests hold, with the first generated table.
saturn-accuracy-report: classes
	mkdir -p docs/studies/saturn-system
	$(JAVA) -Xmx2g -cp "$(CLASSES_DIR)" juranometria.tool.SaturnAccuracyReportMain \
		> docs/studies/saturn-system/service-accuracy.md
	@echo "written to docs/studies/saturn-system/service-accuracy.md"

# The first Saturn table (issue #575): deterministic over the bundled
# packs and the fixtures' named instants; the evidence contract holds it.
saturn-table-study: classes
	mkdir -p docs/studies/saturn-system
	$(JAVA) -Xmx2g -cp "$(CLASSES_DIR)" juranometria.tool.SaturnTableStudyMain \
		> docs/studies/saturn-system/table-measurements.md
	@echo "written to docs/studies/saturn-system/table-measurements.md"

# The Jovian System pack (issue #473): two modified excerpts of jup365.bsp
# proved against their source and against the released de440s.bsp, the
# PCK constants copied into the manifest, the released Solar System pack
# proved untouched.
import-jovian-system: classes
	$(JAVA) -Xmx6g -cp "$(CLASSES_DIR)" juranometria.tool.JovianPackMain

import-planets: classes
	$(JAVA) -Xmx2g -cp "$(CLASSES_DIR)" juranometria.tool.PlanetsPackMain

# The first Venus table (issue #501): the service's answers in the Moon
# table's columns and rounding, for the owner to read before any surface.
venus-table-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.VenusTableStudyMain \
		> docs/studies/venus/table-measurements.md
	@echo "written to docs/studies/venus/table-measurements.md"

# The Venus service against Horizons and Espenak (#501): the kept report the
# tests hold to the targets ruled on #500.
venus-accuracy-report: classes
	$(JAVA) -cp "$(CLASSES_DIR)" juranometria.tool.VenusAccuracyReportMain \
		> docs/studies/venus/service-accuracy.md
	@echo "written to docs/studies/venus/service-accuracy.md"

# The Mercury service against Horizons and Espenak (#529): the same, for Mercury.
mercury-accuracy-report: classes
	$(JAVA) -cp "$(CLASSES_DIR)" juranometria.tool.MercuryAccuracyReportMain \
		> docs/studies/mercury/service-accuracy.md
	@echo "written to docs/studies/mercury/service-accuracy.md"

# The first Mercury table (issue #529): the service's answers in the Moon
# table's columns and rounding, for the owner to read before any surface.
mercury-table-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.MercuryTableStudyMain \
		> docs/studies/mercury/table-measurements.md
	@echo "written to docs/studies/mercury/table-measurements.md"

import-star-identities: classes
	$(JAVA) -cp "$(CLASSES_DIR)" juranometria.tool.StarIdentityPackMain

# The meteor-shower pack (#716), from the pinned raw sources under
# imports/raw/meteor-showers; refuses unless the two keyings agree.
import-meteor-showers: classes
	$(JAVA) -cp "$(CLASSES_DIR)" juranometria.tool.MeteorShowerPackMain

regional-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.RegionalStudyMain

constellation-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.ConstellationStudyMain

pan-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.PanStudyMain

chart-options-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.ChartOptionsStudyMain

star-identity-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.StarIdentityStudyMain

zoom-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.ZoomStudyMain

grid-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.GridStudyMain

bayer-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.BayerStudyMain

# Point-and-identify (docs/decisions/point-and-identify.md, issue
# #168): the measurements go to the committed study document, the
# pictures beside them.
# Chart furniture (docs/decisions/chart-furniture.md, issue #179).
furniture-study: classes
	$(JAVA) -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.FurnitureStudyMain \
		> docs/studies/chart-furniture/measurements.md

identify-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.IdentifyStudyMain \
		> docs/studies/point-and-identify/measurements.md
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.IdentifyMockupMain

# The deep-sky symbol vocabulary (docs/decisions/deep-sky-vocabulary.md,
# issue #184): the catalogue census, the symbol measurements, and the
# tabbed-dialog mock-ups. The mock-ups need a display, and say so
# rather than drawing a headless imitation of a window.
deep-sky-study: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.DeepSkyVocabularyStudyMain \
		> docs/studies/deep-sky-vocabulary/measurements.md

# Overlapping deep-sky symbols (docs/decisions/deep-sky-stacking.md,
# issue #201): which symbols hide which in the bundled pack, what
# storage order buried, and what the stacking rule leaves. Measured
# through the renderer's own published placements.
deep-sky-occlusion-study: classes
	mkdir -p docs/studies/deep-sky-occlusion
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.DeepSkyOcclusionStudyMain \
		> docs/studies/deep-sky-occlusion/measurements.md

# The application mark's coded visual gate (issue #200): four
# candidates from one geometry, exported at every size a desktop
# asks for and measured at the ones that decide it.
application-mark-study: classes
	mkdir -p docs/studies/application-mark
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.ApplicationMarkStudyMain \
		> docs/studies/application-mark/measurements.md

# The application mark's committed containers (issue #202): every
# PNG, the ICO and the ICNS, all written from the one geometry the
# gate chose, in Java, so they are the same bytes on any machine.
icons: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.ApplicationIconMain

# What is on a page (docs/decisions/on-this-page.md, issue #214):
# inventory sizes, why present objects cannot be seen, the ordering,
# and what asking costs.
# The celestial-globe gate's candidate pages (Sprint 32, issue #301).
# Writes hemispheres to build/globe-study for a human to look at; runs
# no tests and no evidence generators.
globe-study: classes
	@echo "  hemispheres"
	@mkdir -p docs/studies/globe-hemispheres
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeStudyMain \
		> docs/studies/globe-hemispheres/measurements.md
	@echo "written to docs/studies/globe-hemispheres/measurements.md"

# The globe frame candidates (#301): the same crowded hemisphere at
# four disc sizes, three furniture states and three containers.
globe-frame-study: classes
	@echo "  globe frames"
	@mkdir -p docs/studies/globe-frame
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeFrameStudyMain \
		> docs/studies/globe-frame/measurements.md
	@echo "written to docs/studies/globe-frame/measurements.md"

# How much sky a hemisphere can carry (#301): ink by band of the
# disc, at every limiting magnitude a reader can choose.
globe-density-study: classes
	@echo "  globe density"
	@mkdir -p docs/studies/globe-density
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeDensityStudyMain \
		> docs/studies/globe-density/measurements.md
	@echo "written to docs/studies/globe-density/measurements.md"

# What each layer costs a hemisphere, and whether the grid needs
# less of itself near the limb (#301).
globe-furniture-study: classes
	@echo "  globe furniture"
	@mkdir -p docs/studies/globe-furniture
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeFurnitureStudyMain \
		> docs/studies/globe-furniture/measurements.md
	@echo "written to docs/studies/globe-furniture/measurements.md"

globe-grid-study: classes
	@echo "  globe grid"
	@mkdir -p docs/studies/globe-grid
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeGridStudyMain \
		> docs/studies/globe-grid/measurements.md
	@echo "written to docs/studies/globe-grid/measurements.md"

# How faint the globe's grid should go at its limb (#301).
globe-grid-fade-study: classes
	@echo "  globe grid fade"
	@mkdir -p docs/studies/globe-grid-fade
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeGridFadeStudyMain \
		> docs/studies/globe-grid-fade/measurements.md
	@echo "written to docs/studies/globe-grid-fade/measurements.md"

# Whether the globe draws its own limb, and how quietly (#331).
globe-limb-study: classes
	@echo "  globe limb"
	@mkdir -p docs/studies/globe-limb
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeLimbStudyMain \
		> docs/studies/globe-limb/measurements.md
	@echo "written to docs/studies/globe-limb/measurements.md"

# Which object families a hemisphere can carry (#301).
globe-family-study: classes
	@echo "  globe families"
	@mkdir -p docs/studies/globe-families
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeFamilyStudyMain \
		> docs/studies/globe-families/measurements.md
	@echo "written to docs/studies/globe-families/measurements.md"

# Whether a hemisphere's names name anything (#301).
globe-name-study: classes
	@echo "  globe names"
	@mkdir -p docs/studies/globe-names
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeNameStudyMain \
		> docs/studies/globe-names/measurements.md
	@echo "written to docs/studies/globe-names/measurements.md"

# What a pixel is worth on a globe (#301).
globe-pointing-study: classes
	@echo "  globe pointing"
	@mkdir -p docs/studies/globe-pointing
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobePointingStudyMain \
		> docs/studies/globe-pointing/measurements.md
	@echo "written to docs/studies/globe-pointing/measurements.md"

# What a drag does near the limb (#330): whether the grabbed sky
# stays under the pointer, how fast the page moves per pixel of hand,
# what the solver says about its own footing, and whether a gesture
# that leaves the disc and returns brings the page back.
globe-drag-study: classes
	@echo "  globe drag"
	@mkdir -p docs/studies/globe-drag
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeDragStudyMain \
		> docs/studies/globe-drag/measurements.md
	@echo "written to docs/studies/globe-drag/measurements.md"

# Whether the modules' lines stop where the sky does, and what a
# globe exports (#301).
globe-module-study: classes
	@echo "  globe modules"
	@mkdir -p docs/studies/globe-modules
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeModuleStudyMain \
		> docs/studies/globe-modules/measurements.md
	@echo "written to docs/studies/globe-modules/measurements.md"

globe-export-study: classes
	@echo "  globe export"
	@mkdir -p docs/studies/globe-export
	@$(JAVA) -Xmx1g -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.globe.GlobeExportStudyMain \
		> docs/studies/globe-export/measurements.md
	@echo "written to docs/studies/globe-export/measurements.md"

chart-sheet-study: classes
	@echo "  chart sheets"
	@$(JAVA) -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.ChartSheetStudyMain > /dev/null
	@echo "written to docs/studies/chart-sheet"

# The Sprint 30 gate (issue #296): the overview candidates drawn over
# real scenes, and what each one costs in shape, scale, domain, curve
# form and page density. Writes docs/studies/overview-projection.
overview-study: classes
	@echo "  overview projections"
	@$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.overview.OverviewStudyMain > /dev/null
	@echo "written to docs/studies/overview-projection"

# The confirmation the overview gate could not give and required of
# #299: the same ink measure over pages the production renderer drew,
# with labels and its own stroke policy.
overview-ink-study: classes
	@echo "  overview ink, on rendered pages"
	@$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.OverviewInkStudyMain > docs/studies/overview-ink/measurements.md
	@echo "written to docs/studies/overview-ink/measurements.md"

# What the overview's magnitude limit was doing to constellation
# figures, and what keeping their stars costs (#307).
label-study: classes
	@echo "  how labels share a page"
	@mkdir -p docs/studies/label-placement
	@$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.labels.LabelStudyMain > docs/studies/label-placement/measurements.md
	@echo "written to docs/studies/label-placement/measurements.md"

control-explanation-study: classes
	@echo "  what every control says about itself"
	@mkdir -p docs/studies/control-explanations
	@$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.ControlExplanationStudyMain > docs/studies/control-explanations/measurements.md

toggle-shortcut-study: classes
	@echo "  a keyboard route to what the chart shows"
	@mkdir -p docs/studies/toggle-shortcuts
	@$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.ToggleShortcutStudyMain > docs/studies/toggle-shortcuts/measurements.md
	@echo "written to docs/studies/toggle-shortcuts/measurements.md"

released-text: classes
	@echo "  the text the released pages draw"
	@$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.ReleasedTextMain > docs/studies/wider-field/released-text.txt
	@echo "written to docs/studies/wider-field/released-text.txt"

wider-field-study: classes
	@echo "  the released pages, hashed"
	@$(JAVA) -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.WiderFieldStudyMain > docs/studies/wider-field/released-pages.txt
	@echo "written to docs/studies/wider-field/released-pages.txt"

on-this-page-study: classes
	mkdir -p docs/studies/on-this-page
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.OnThisPageStudyMain \
		> docs/studies/on-this-page/measurements.md
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.OnThisPageMockupMain

# The public gallery (docs/decisions/gallery.md, issue #252): the
# module slides composed by the production component, and the pages
# derived from the one manifest.
gallery-pages: classes
	mkdir -p docs/studies/gallery
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.GalleryPageMain

gallery: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.GalleryMain

# The publishable site (issue #253): self-contained under
# build/gallery-site, assembled from the manifest and committed
# assets alone. Compiles only the two JDK-pure tool sources it
# needs, so a clean checkout builds it with no dependency download
# - the Pages workflow runs exactly this target.
gallery-site:
	mkdir -p build/site-classes
	$(JAVAC) --release 21 -d build/site-classes \
		src/juranometria/tool/MiniJson.java \
		src/juranometria/tool/GalleryMain.java
	rm -rf build/gallery-site
	$(JAVA) -cp build/site-classes juranometria.tool.GalleryMain \
		site build/gallery-site
	python3 scripts/build-articles.py build/gallery-site

.PHONY: gallery gallery-pages gallery-site

# The working-selection gate (docs/decisions/working-selection.md,
# issue #258): the census of today's two models, the composed
# evidence, and the surface mock-ups.
working-selection-study: classes
	mkdir -p docs/studies/working-selection
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.WorkingSelectionStudyMain \
		> docs/studies/working-selection/measurements.md
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.WorkingSelectionMockupMain

.PHONY: working-selection-study

# The black-sky palette (docs/decisions/black-sky.md, issue #246):
# the derivation executed and verified against the pinned palette,
# the representative pages rendered in both palettes, every pixel
# accounted.
black-sky-study: classes
	mkdir -p docs/studies/black-sky
	$(JAVA) -Djava.awt.headless=true \
		-cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.BlackSkyStudyMain \
		> docs/studies/black-sky/measurements.md

.PHONY: spk-boundary-fixture import-saturn-system saturn-accuracy-report saturn-table-study import-jovian-system import-planets venus-accuracy-report venus-table-study mercury-accuracy-report mercury-table-study jovian-accuracy-report jovian-cartography-study venus-cartography-study evidence-contracts evidence-contracts-interaction test-evidence-study place-and-time-study black-sky-study ecliptic-study sun-study moon-study solar-cartography-study companion-window-study chart-options-companion-study clean-chart-study solar-system-controls-study jovian-system-study jovian-pack-study venus-pack-study sun-on-the-chart-study moon-on-the-chart-study venus-on-the-chart-study mercury-on-the-chart-study jupiter-on-the-chart-study mercury-cartography-study solar-system-labels-study printable-chart-study meridian-ticks-study mercury-pack-study mercury-system-study closer-fields-study chart-instant-study chart-instant-furniture star-identity-density-study all-star-identities saturn-pack-study saturn-system-study saturn-cartography-study saturn-on-the-chart-study mars-pack-study import-mars-system mars-accuracy-report mars-table-study mars-cartography-study mars-on-the-chart-study uranus-pack-study import-uranus-system uranus-accuracy-report uranus-cartography-study uranus-on-the-chart-study neptune-pack-study import-neptune-system neptune-accuracy-report neptune-cartography-study neptune-on-the-chart-study
# The heap is stated rather than inherited from whatever a machine's
# ergonomics chose for it: the CI runner's default quarter-of-RAM is
# not the same number as a developer's.
#
# 1 GiB, and the number is measured rather than guessed (#323). The
# label study dominates this run, and after its page caches stopped
# being held for the whole corpus it completes at every limit down to
# 256m - which is exactly why "the smallest that passes" is the wrong
# rule. What the limits cost it, on one machine:
#
#     4g  345.7 s   1g  348.8 s   768m 347.9 s   512m 353.5 s
#                 384m  358.3 s   320m 365.1 s   256m 588.0 s
#
# 320m is the last affordable value and 256m is a cliff - four extra
# minutes to save 60 MB. 1 GiB sits three times above that practical
# floor, costs under 1%, and leaves room for a runner whose garbage
# collector has a different number of threads than this laptop's.
# Three consecutive runs at this limit: 1.03, 1.03, 1.04 GiB peak.
#
# 2 GiB since #635 (the owner's choice, 2026-10-28). The portable run on
# c936de1b ran out of heap at 1 GiB inside the label study, while the
# label study alone under 1 GiB peaks at 372 MB live and reproduces its
# files: the one process now carries more from the generators before it
# than it did at #323, as the planet reports and studies were added.
# What it retains was measured on main 5bc01c2b (#661): under -Xlog:gc*
# the canonical route kept 1.1-1.5 GiB live at its peak and the portable
# route 1.2-1.7 GiB, the heap committed to its 2 GiB cap from a few
# minutes in, no Full GC (docs/reviews/release-6.0.0-handover.md, 8).
#
# 3 GiB since #718 (the owner's choice, 2026-11-15). Measured on main
# 6fe9503b, after the meteor road, under -Xlog:gc*: the canonical route
# peaked at 1 773 MB with no Full GC, the portable route at
# 1 879 MB with two Full GCs (each finding about 1 355 MB live), on a
# route every road adds generators to: the limit is raised before it is
# met, not after. Under 3 GiB (2bef9109) neither route met a Full GC.
# Those peaks are occupancy after a young pause and rise with the limit
# (2 705 and 2 863 MB under 3 GiB); what the process retains is nearer
# the Full GCs' figure and the per-minute floor, about 1.5 GiB at the
# portable route's worst. The limit is a qualification resource and
# changes nothing the application does. It is separate from the test
# suite's 4 GB and its static holders, which are #708's
# (docs/reviews/release-6.6.0-handover.md, 6.3).
# The three routes run the same instrument and keep the same limit.
evidence-contracts: classes
	$(JAVA) -Xmx3g -cp "$(CLASSES_DIR):$(LIB_DIR)/*" -Djava.awt.headless=true juranometria.tool.EvidenceContractMain

# What CI runs: the same instrument, forbidden to compare a rendering
# here with pixels recorded on another machine. See
# docs/decisions/test-evidence.md.
evidence-contracts-ci: classes
	$(JAVA) -Xmx3g -cp "$(CLASSES_DIR):$(LIB_DIR)/*" -Djava.awt.headless=true juranometria.tool.EvidenceContractMain ci

# The interaction route (#428): the portable contract over the
# generators that own no chart picture; every chart picture is held as
# committed, with its provenance account, and none is drawn.
evidence-contracts-interaction: classes
	$(JAVA) -Xmx3g -cp "$(CLASSES_DIR):$(LIB_DIR)/*" -Djava.awt.headless=true juranometria.tool.EvidenceContractMain interaction

# Run on the machine that promotes reference images, after a reviewed
# regeneration: records when, on what, and from which generator each
# promoted rendering was agreed, and the hash of the agreed bytes.
evidence-provenance: classes
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" -Djava.awt.headless=true juranometria.tool.EvidenceProvenanceMain

test-evidence-study: classes
	mkdir -p docs/studies/test-evidence
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.TestEvidenceStudyMain \
		> docs/studies/test-evidence/measurements.md

# Sprint 35 (#361). Draws the emphasis matrix into
# build/emphasis-study and writes the measurement tables the
# promoted comparison set carries.
emphasis-study: classes
	mkdir -p docs/studies/structure-emphasis
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.EmphasisStudyMain \
		> docs/studies/structure-emphasis/measurements.md

# Sprint 33 (#347). Measured against
# docs/studies/sky-language/norwegian-names.tsv, whose provenance is
# recorded beside it in names.manifest; the report takes its standing
# from that manifest rather than from this comment. Headless, so
# typing this command reproduces the committed bytes.
sky-language-study: classes
	mkdir -p docs/studies/sky-language
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" -Djava.awt.headless=true \
		juranometria.tool.SkyLanguageStudyMain

place-and-time-study: classes
	mkdir -p docs/studies/place-and-time
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.PlaceAndTimeStudyMain \
		> docs/studies/place-and-time/measurements.md
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.PlaceAndTimeInkStudyMain
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.PlaceAndTimeControlsMockupMain
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.PlaceAndTimeDialogStudyMain

# The printable chart and the modest wider field
# (docs/decisions/printable-chart.md, issue #283): what each degree
# past 36 costs, the candidate pages drawn by the production
# renderer. The gate's own SVG, PDF and PNG prototypes were retired
# in #286, when production gained writers of its own; the sheets now
# live in docs/studies/chart-sheet, made by make chart-sheet-study.
printable-chart-study: classes
	mkdir -p docs/studies/printable-chart
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.PrintableChartStudyMain \
		> docs/studies/printable-chart/measurements.md
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.WiderFieldPageMain

# The first Sun table (issue #399): numbers from the bundled pack,
# in the columns and rounding the contract froze, for the owner to
# read before any application surface exists.
sun-study: classes
	mkdir -p docs/studies/solar-system
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.SunTableStudyMain \
		> docs/studies/solar-system/measurements.md
	@echo "written to docs/studies/solar-system/measurements.md"

# The first Moon table (issue #407): the same, for the Moon, in the
# columns and rounding the #406 ruling froze.
moon-study: classes
	mkdir -p docs/studies/solar-system
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.MoonTableStudyMain \
		> docs/studies/solar-system/moon-measurements.md
	@echo "written to docs/studies/solar-system/moon-measurements.md"

# The Sun-Moon cartography contract, measured (issue #414): true-scale
# discs on every page, how north turns, and candidate marks drawn over
# production pages as mockups. Needs a display, like the gallery.
solar-cartography-study: classes
	mkdir -p docs/studies/solar-cartography
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.SolarCartographyStudyMain \
		> docs/studies/solar-cartography/measurements.md
	@echo "written to docs/studies/solar-cartography/measurements.md"

# The companion window (issue #433): the production Place and Time
# content in a study-only shell, its widths on this machine, and the
# placement at four screen sizes. Off screen; no display needed.
companion-window-study: classes
	mkdir -p docs/studies/companion-window
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.CompanionWindowStudyMain \
		> docs/studies/companion-window/measurements.md
	@echo "written to docs/studies/companion-window/measurements.md"

# Chart Options in the companion (issue #442): the production controls
# as tabs and as collapsible groups, the action rows each semantic would
# need, and their heights on this machine. Off screen; no display needed.
chart-options-companion-study: classes
	mkdir -p docs/studies/chart-options-companion
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.ChartOptionsCompanionStudyMain \
		> docs/studies/chart-options-companion/measurements.md
	@echo "written to docs/studies/chart-options-companion/measurements.md"

# The chart toolbar's controls in the companion, and the chart window
# without its toolbar (issue #449): the production bar's own controls
# in three arrangements, the states they show, the layout arithmetic
# and the placement on two displays. Off screen; no display needed.
clean-chart-study: classes
	mkdir -p docs/studies/clean-chart-controls
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.CleanChartStudyMain \
		> docs/studies/clean-chart-controls/measurements.md
	@echo "written to docs/studies/clean-chart-controls/measurements.md"

# The Sun and Moon tables in the Controller (issue #457): the production
# table content in the dialogs' own layout and in narrow arrangements,
# the Controller with four sections, the View menu as it is and as
# proposed, access letters, keyboard stops. Off screen; no display needed.
jovian-system-study: classes
	mkdir -p docs/studies/jovian-system
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.JovianContractStudyMain \
		> docs/studies/jovian-system/measurements.md
	@echo "written to docs/studies/jovian-system/measurements.md"

# The Jovian pack excerpt, measured (#472): cuts jup365.bsp and de440s.bsp
# from imports/raw, proves the excerpts bit-identical to their sources
# and reports sizes and layouts under build/jovian-pack-study/.
jovian-pack-study: classes
	$(JAVA) -Xmx6g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.JovianPackStudyMain

# The Saturn table, moons and ring geometry, proposed (#574): reads only
# the committed Horizons responses and the retained PDS ring table.
saturn-system-study: classes
	mkdir -p docs/studies/saturn-system
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.SaturnContractStudyMain \
		> docs/studies/saturn-system/measurements.md
	@echo "written to docs/studies/saturn-system/measurements.md"

# The Saturn pack excerpt, measured (#574): cuts sat441.bsp and de440s.bsp
# from imports/raw, proves the excerpts bit-identical to their sources and
# reports sizes per body and interval under build/saturn-pack-study/.
saturn-pack-study: classes
	$(JAVA) -Xmx6g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.SaturnPackStudyMain

# The #601 pack study: Mars's centre against its barycentre, mar099s's
# barycentre against DE440, and every candidate Mars kernel cut and proved.
mars-pack-study: classes
	mkdir -p docs/studies/mars-system/contract
	$(JAVA) -Xmx3g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.MarsPackStudyMain \
		> docs/studies/mars-system/contract/pack-measurements.md
	@echo "written to docs/studies/mars-system/contract/pack-measurements.md"

neptune-pack-study: classes
	mkdir -p docs/studies/neptune-system/contract
	$(JAVA) -Xmx4g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.NeptunePackStudyMain \
		> docs/studies/neptune-system/contract/pack-measurements.md
	@echo "written to docs/studies/neptune-system/contract/pack-measurements.md"

uranus-pack-study: classes
	mkdir -p docs/studies/uranus-system/contract
	$(JAVA) -Xmx3g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.UranusPackStudyMain \
		> docs/studies/uranus-system/contract/pack-measurements.md
	@echo "written to docs/studies/uranus-system/contract/pack-measurements.md"

venus-system-study: classes
	mkdir -p docs/studies/venus
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.VenusContractStudyMain \
		> docs/studies/venus/measurements.md
	@echo "written to docs/studies/venus/measurements.md"

# The Venus pack study (#500): both layouts cut from the released
# de440s.bsp and proved; the report is kept, the excerpts are not.
venus-pack-study: classes
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.VenusPackStudyMain

mercury-pack-study: classes
	mkdir -p docs/studies/mercury
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.MercuryPackStudyMain \
		> docs/studies/mercury/pack-measurements.md
	@echo "written to docs/studies/mercury/pack-measurements.md"

mercury-system-study: classes
	mkdir -p docs/studies/mercury
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.MercuryContractStudyMain \
		> docs/studies/mercury/measurements.md
	@echo "written to docs/studies/mercury/measurements.md"

# The JUP365 segment-split fixture (#473): cuts twenty days each side of
# the 1997 split from imports/raw/jovian-system/jup365.bsp, proves every
# record identical to the source and writes the fixture and its README
# under docs/studies/jovian-system/spk/.
spk-boundary-fixture: classes
	$(JAVA) -Xmx4g -cp "$(CLASSES_DIR)" juranometria.tool.SpkBoundaryFixtureMain

# Jupiter and the Galilean moons on the atlas's pages (issue #482): true
# scale, thresholds, the frame contract and mockups over production pages.
jovian-cartography-study: classes
	mkdir -p docs/studies/jovian-cartography
	$(JAVA) -Xmx3g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.JovianCartographyStudyMain \
		> docs/studies/jovian-cartography/measurements.md
	@echo "written to docs/studies/jovian-cartography/measurements.md"

# Venus on the atlas's pages (issue #512): size on every page, the
# phase's readability, the conjunctions, the frame, the fields below 1°
# (#481) and mockups over production pages under both candidate rules.
venus-cartography-study: classes
	mkdir -p docs/studies/venus-cartography
	$(JAVA) -Xmx3g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.VenusCartographyStudyMain \
		> docs/studies/venus-cartography/measurements.md
	@echo "written to docs/studies/venus-cartography/measurements.md"

solar-system-controls-study: classes
	mkdir -p docs/studies/solar-system-controls
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.SolarSystemControlsStudyMain \
		> docs/studies/solar-system-controls/measurements.md
	@echo "written to docs/studies/solar-system-controls/measurements.md"

# The Sun on the chart (issue #415): the production composition's own
# pages with the module attached - production ink, no study overlay.
# Subdue below horizon (issue #615): production pages with the horizon
# through the stars, unchanged, and pixel mock-ups at candidate strengths
# beside them; the inks' contrast by number. A study before any ruling.
below-horizon-study: classes
	mkdir -p docs/studies/below-horizon
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.BelowHorizonStudyMain \
		> docs/studies/below-horizon/measurements.md
	@echo "written to docs/studies/below-horizon/measurements.md"

sun-on-the-chart-study: classes
	mkdir -p docs/studies/sun-on-the-chart
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.SunOnTheChartStudyMain \
		> docs/studies/sun-on-the-chart/measurements.md
	@echo "written to docs/studies/sun-on-the-chart/measurements.md"

# Jupiter and the Galilean moons on the chart (issue #486): production
# pages with the Jovian module attached - production ink, no study mark.
# The Solar System labels as one emphasis class (issue #526): production
# pages canonical and raised side by side, the changed pixels counted.
solar-system-labels-study: classes
	mkdir -p docs/studies/solar-system-labels
	$(JAVA) -Xmx2g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.SolarSystemLabelsStudyMain \
		> docs/studies/solar-system-labels/measurements.md
	@echo "written to docs/studies/solar-system-labels/measurements.md"

# Mercury on the page and the closer fields of #481 (issue #539): production
# renderer and bodies layer, Mercury offered by the study under rules T and M.
# Mars, Phobos and Deimos on the page (issue #605): the measurements and
# the mock-ups the owner rules from, before any production Mars ink.
mars-cartography-study: classes
	mkdir -p docs/studies/mars-cartography
	$(JAVA) -Xmx3g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.MarsCartographyStudyMain \
		> docs/studies/mars-cartography/measurements.md
	@echo "written to docs/studies/mars-cartography/measurements.md"

# Uranus and its five moons on the page (issue #637): the measurements, the
# rings at their true size and the mock-ups the owner rules from, before any
# production Uranus ink.
uranus-cartography-study: classes
	mkdir -p docs/studies/uranus-cartography
	$(JAVA) -Xmx3g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.UranusCartographyStudyMain \
		> docs/studies/uranus-cartography/measurements.md
	@echo "written to docs/studies/uranus-cartography/measurements.md"

neptune-cartography-study: classes
	mkdir -p docs/studies/neptune-cartography
	$(JAVA) -Xmx3g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.NeptuneCartographyStudyMain \
		> docs/studies/neptune-cartography/measurements.md
	@echo "written to docs/studies/neptune-cartography/measurements.md"

# Uranus on the chart (issue #638): production pages through the component
# with the Solar System module and Uranus attached.
uranus-on-the-chart-study: classes
	mkdir -p docs/studies/uranus-on-the-chart
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.UranusOnTheChartStudyMain \
		> docs/studies/uranus-on-the-chart/measurements.md
	@echo "written to docs/studies/uranus-on-the-chart/measurements.md"

# Neptune on the chart (issue #659): production pages through the component
# with the Solar System module and Neptune attached.
neptune-on-the-chart-study: classes
	mkdir -p docs/studies/neptune-on-the-chart
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.NeptuneOnTheChartStudyMain \
		> docs/studies/neptune-on-the-chart/measurements.md
	@echo "written to docs/studies/neptune-on-the-chart/measurements.md"

mars-on-the-chart-study: classes
	mkdir -p docs/studies/mars-on-the-chart
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.MarsOnTheChartStudyMain \
		> docs/studies/mars-on-the-chart/measurements.md
	@echo "written to docs/studies/mars-on-the-chart/measurements.md"

mercury-cartography-study: classes
	mkdir -p docs/studies/mercury-cartography
	$(JAVA) -Xmx2g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.MercuryCartographyStudyMain \
		> docs/studies/mercury-cartography/measurements.md
	@echo "written to docs/studies/mercury-cartography/measurements.md"

# Saturn, its rings and the seven ruled moons on the atlas's pages (issue
# #578): size on every page and the closer fields, where the rings, the
# globe and the moons become resolvable, the frame, and mock-ups of the
# candidate rules over production pages under the #574 contract.
saturn-cartography-study: classes
	mkdir -p docs/studies/saturn-cartography
	$(JAVA) -Xmx3g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.SaturnCartographyStudyMain \
		> docs/studies/saturn-cartography/measurements.md
	@echo "written to docs/studies/saturn-cartography/measurements.md"

# Saturn's figure on production pages (issue #579): the production
# component with the Saturn module attached, at the ladder's fields and
# the closer fields, the named ring openings, a drawn horizon, and the
# exported A4 sheet.
saturn-on-the-chart-study: classes
	mkdir -p docs/studies/saturn-on-the-chart
	$(JAVA) -Xmx3g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.SaturnOnTheChartStudyMain \
		> docs/studies/saturn-on-the-chart/measurements.md
	@echo "written to docs/studies/saturn-on-the-chart/measurements.md"

jupiter-on-the-chart-study: classes
	mkdir -p docs/studies/jupiter-on-the-chart
	$(JAVA) -Xmx2g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.JupiterOnTheChartStudyMain \
		> docs/studies/jupiter-on-the-chart/measurements.md
	@echo "written to docs/studies/jupiter-on-the-chart/measurements.md"

# The Moon on the chart (issue #416): production pages with the module
# attached, and the June 2026 lunation measured from its own pixels.
moon-on-the-chart-study: classes
	mkdir -p docs/studies/moon-on-the-chart
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.MoonOnTheChartStudyMain \
		> docs/studies/moon-on-the-chart/measurements.md
	@echo "written to docs/studies/moon-on-the-chart/measurements.md"

# Venus on the chart (issue #514): production pages at the cited
# instants under the rulings on #512, and the apparition as a row of
# phases measured against the table.
chart-instant-study: classes
	mkdir -p docs/studies/chart-instant
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.ChartInstantStudyMain \
		> docs/studies/chart-instant/measurements.md
	@echo "written to docs/studies/chart-instant/measurements.md"

all-star-identities: classes
	mkdir -p docs/studies/all-star-identities
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.AllStarIdentitiesMain \
		> docs/studies/all-star-identities/measurements.md
	@echo "written to docs/studies/all-star-identities/measurements.md"

star-identity-density-study: classes
	mkdir -p docs/studies/star-identity-density
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.StarIdentityDensityStudyMain \
		> docs/studies/star-identity-density/measurements.md
	@echo "written to docs/studies/star-identity-density/measurements.md"

chart-instant-furniture: classes
	mkdir -p docs/studies/chart-instant-furniture
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.ChartInstantFurnitureMain \
		> docs/studies/chart-instant-furniture/measurements.md
	@echo "written to docs/studies/chart-instant-furniture/measurements.md"

closer-fields-study: classes
	mkdir -p docs/studies/closer-fields
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.CloserFieldsStudyMain \
		> docs/studies/closer-fields/measurements.md
	@echo "written to docs/studies/closer-fields/measurements.md"

mercury-on-the-chart-study: classes
	mkdir -p docs/studies/mercury-on-the-chart
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.MercuryOnTheChartStudyMain \
		> docs/studies/mercury-on-the-chart/measurements.md
	@echo "written to docs/studies/mercury-on-the-chart/measurements.md"

venus-on-the-chart-study: classes
	mkdir -p docs/studies/venus-on-the-chart
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.VenusOnTheChartStudyMain \
		> docs/studies/venus-on-the-chart/measurements.md
	@echo "written to docs/studies/venus-on-the-chart/measurements.md"

meridian-ticks-study: classes
	mkdir -p docs/studies/meridian-ticks
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.MeridianTicksStudyMain \
		> docs/studies/meridian-ticks/measurements.md
	@echo "written to docs/studies/meridian-ticks/measurements.md"

bookmarks-study: classes
	mkdir -p docs/studies/bookmarks
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.BookmarkStudyMain \
		> docs/studies/bookmarks/measurements.md
	@echo "written to docs/studies/bookmarks/measurements.md"

guide-and-explain-study: classes
	mkdir -p docs/studies/guide-and-explain
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.GuideAndExplainStudyMain \
		> docs/studies/guide-and-explain/measurements.md
	@echo "written to docs/studies/guide-and-explain/measurements.md"

complete-figures-study: classes
	mkdir -p docs/studies/complete-figures
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.CompleteFiguresStudyMain \
		> docs/studies/complete-figures/measurements.md
	@echo "written to docs/studies/complete-figures/measurements.md"

whole-sky-study: classes
	mkdir -p docs/studies/whole-sky
	$(JAVA) -Xmx2g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.WholeSkyStudyMain \
		> docs/studies/whole-sky/measurements.md
	@echo "written to docs/studies/whole-sky/measurements.md and platform.md"

ecliptic-longitude-study: classes
	mkdir -p docs/studies/ecliptic-longitude
	$(JAVA) -Xmx3g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.EclipticLongitudeStudyMain \
		> docs/studies/ecliptic-longitude/measurements.md
	@echo "written to docs/studies/ecliptic-longitude/measurements.md and platform.md"

meteor-radiant-study: classes
	mkdir -p docs/studies/meteor-radiants
	$(JAVA) -Xmx2g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.MeteorRadiantStudyMain \
		> docs/studies/meteor-radiants/measurements.md
	@echo "written to docs/studies/meteor-radiants/measurements.md and platform.md"

meteor-shower-study: classes
	mkdir -p docs/studies/meteor-showers
	$(JAVA) -Xmx2g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.MeteorShowerStudyMain \
		> docs/studies/meteor-showers/measurements.md
	@echo "written to docs/studies/meteor-showers/measurements.md"

meteor-shower-pages: classes
	mkdir -p docs/studies/meteor-showers
	$(JAVA) -Xmx2g -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.MeteorShowerPagesMain \
		> docs/studies/meteor-showers/pages.md
	@echo "written to docs/studies/meteor-showers/pages.md and its pictures"

meridian-readout-study: classes
	mkdir -p docs/studies/meridian-readout
	$(JAVA) -Djava.awt.headless=true -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.MeridianReadoutStudyMain \
		> docs/studies/meridian-readout/measurements.md
	@echo "written to docs/studies/meridian-readout/measurements.md"

ecliptic-study: classes
	mkdir -p docs/studies/ecliptic
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.EclipticStudyMain \
		> docs/studies/ecliptic/measurements.md
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.EclipticInkStudyMain
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.EclipticCandidateStudyMain
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" juranometria.tool.EclipticControlStudyMain

# The 1.0 release archive (docs/decisions/one-point-zero-contract.md,
# issue #144): one deterministic unpack-and-run zip built from checked
# source - application JAR, the manifest-referenced lib/ dependencies,
# launch helpers, and every licence and notice. Timestamps are
# normalized and entries sorted, so identical inputs produce an
# identical archive; scripts/verify-dist.sh asserts the exact contents.
DIST_NAME := JUranometria-$(shell cat VERSION)
DIST_DIR := $(BUILD_DIR)/dist
DIST_STAGE := $(DIST_DIR)/$(DIST_NAME)
DIST_ZIP := $(DIST_DIR)/$(DIST_NAME).zip

# The native application image for THIS platform (one of the four
# primary 1.0 artifacts; scripts/build-app-image.sh, issue #150).
app-image: app
	scripts/build-app-image.sh

dist: app
	rm -rf $(DIST_DIR)
	mkdir -p $(DIST_STAGE)/lib $(DIST_STAGE)/licenses
	cp $(APP_DIR)/$(MAIN_JAR) $(DIST_STAGE)/
	cp $(LIB_DIR)/flatlaf-$(FLATLAF_VERSION).jar 	   $(LIB_DIR)/flatlaf-extras-$(FLATLAF_VERSION).jar 	   $(LIB_DIR)/jsvg-$(JSVG_VERSION).jar $(DIST_STAGE)/lib/
	cp packaging/juranometria packaging/juranometria-mcp packaging/juranometria.bat 	   packaging/README.txt $(DIST_STAGE)/
	cp LICENSE $(DIST_STAGE)/
	cp packaging/LICENSING.md $(DIST_STAGE)/
	cp $(CLASSES_DIR)/resources/catalog/bright-sky/NOTICE-tycho2.md \
	   $(CLASSES_DIR)/resources/catalog/bright-sky/NOTICE-openngc.md \
	   $(CLASSES_DIR)/resources/catalog/bright-sky/LICENSE-CC-BY-SA-4.0.txt \
	   $(CLASSES_DIR)/resources/geo/constellations/NOTICE-constellations.md \
	   $(CLASSES_DIR)/resources/catalog/star-identities/NOTICE-star-identities.md \
	   $(CLASSES_DIR)/resources/catalog/star-identities/LICENSE-BSD-3-Clause.txt \
	   $(CLASSES_DIR)/resources/solar-system/NOTICE-solar-system.md \
	   $(CLASSES_DIR)/resources/jovian-system/NOTICE-jovian-system.md \
	   $(CLASSES_DIR)/resources/planets/NOTICE-planets.md \
	   $(CLASSES_DIR)/resources/saturn-system/NOTICE-saturn-system.md \
	   $(CLASSES_DIR)/resources/mars-system/NOTICE-mars-system.md \
	   $(CLASSES_DIR)/resources/uranus-system/NOTICE-uranus-system.md \
	   $(CLASSES_DIR)/resources/neptune-system/NOTICE-neptune-system.md \
	   $(CLASSES_DIR)/resources/meteor-showers/NOTICE-meteor-showers.md \
	   $(DIST_STAGE)/licenses/
	cp $(CLASSES_DIR)/resources/icons/LICENSE \
	   $(DIST_STAGE)/licenses/LICENSE-Tabler-MIT.txt
	cp packaging/licenses/LICENSE-Apache-2.0.txt 	   packaging/licenses/LICENSE-JSVG-MIT.txt 	   packaging/licenses/NOTICE-runtime-libraries.md 	   $(DIST_STAGE)/licenses/
	chmod +x $(DIST_STAGE)/juranometria
	find $(DIST_STAGE) -exec touch -t 202601010000 {} +
	cd $(DIST_DIR) && find $(DIST_NAME) | LC_ALL=C sort 		| zip -X -q $(DIST_NAME).zip -@
	@echo "dist: $(DIST_ZIP)"
	scripts/verify-dist.sh $(DIST_ZIP)

# The rendering-neutral gate (issue #398), answered before a push:
# every path changed since the merge base with BASE, judged against
# the rendering closure of the compiled head. The same program CI
# runs, so the answer here is the answer there.
# Listing the change is git's job and stays out of the shipped
# classes (OfflinePromiseTest lets no shipped class start a process).
BASE ?= origin/main
classify: classes
	@base=$$(git merge-base $(BASE) HEAD); \
	{ git diff --name-only --no-renames "$$base"; git ls-files --others --exclude-standard; } \
		| sort -u > $(BUILD_DIR)/changed-paths.txt; \
	rm -rf $(BUILD_DIR)/base; mkdir -p $(BUILD_DIR)/base; \
	while IFS= read -r path; do \
		if git cat-file -e "$$base:$$path" 2>/dev/null; then \
			mkdir -p "$(BUILD_DIR)/base/$$(dirname "$$path")"; \
			git show "$$base:$$path" > "$(BUILD_DIR)/base/$$path"; \
		fi; \
	done < $(BUILD_DIR)/changed-paths.txt
	$(JAVA) -cp "$(CLASSES_DIR):$(LIB_DIR)/*" \
		juranometria.tool.ChangeClassifierMain \
		--changed $(BUILD_DIR)/changed-paths.txt --base $(BUILD_DIR)/base

# The whole suite runs in one process under a stated 4 GiB heap (#708).
# Unstated, the heap was a quarter of the machine's memory: 4 GiB on a
# 16 GB CI runner and something else everywhere else, so a green run
# here and a green run there did not mean the same thing. The suite's
# planetary services are read once and shared (test/juranometria/solar/
# SharedServices.java); the measured level under this cap is recorded in
# docs/development.md. Raising the cap is not the repair for a suite
# that outgrows it - find what the tests are keeping.
TEST_HEAP := -Xmx4g

test: check-libs classes
	rm -rf $(TEST_CLASSES)
	mkdir -p $(TEST_CLASSES)
	$(JAVAC) \
		--release 21 \
		-cp "$(LIB_DIR)/*:$(JUNIT_JAR):$(CLASSES_DIR)" \
		-d $(TEST_CLASSES) \
		$(TEST_SOURCES)
	$(JAVA) $(TEST_HEAP) -cp "$(CLASSES_DIR):$(TEST_CLASSES):$(LIB_DIR)/*:$(JUNIT_JAR)" \
		org.junit.platform.console.ConsoleLauncher execute \
		--scan-class-path "$(TEST_CLASSES)"

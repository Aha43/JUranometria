package juranometria.tool;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The macOS arm64 release-fallback runner is an explicit choice of one
 * release run, and nothing else can select it (issue #774).
 *
 * <p>GitHub's hosted macOS arm64 runners stopped picking jobs up
 * reliably in December 2026: a job waited fifteen minutes, was
 * cancelled with no step run, and a release rehearsal staged nothing.
 * The fallback is a single-job runner in a throwaway virtual machine.
 * On a public repository that is only acceptable while three things
 * stay true, and each is read here from what actually runs:
 *
 * <ul>
 * <li>Hosted is the default. The rule that chooses is
 * {@code scripts/release-runner-choice.sh}, run here over every case:
 * a rehearsal chooses the fallback only with its input, a tag push
 * only with a repository variable naming that very tag.</li>
 * <li>Only the release workflow can pass a fallback label to the
 * packaging workflows. A pull request passes none, so the workflows
 * as committed send every pull-request job to a hosted runner.</li>
 * <li>A fallback runner's JDK is recorded bytes:
 * {@code scripts/provision-temurin.sh} refuses an archive whose
 * SHA-256 is not the pinned one, before unpacking it.</li>
 * </ul>
 *
 * <p>What this cannot show is what GitHub enforces. A pull request
 * may rewrite a workflow file, so the committed text is no barrier
 * against one; the barriers there are the approval setting and a
 * runner that exists only while a release runs.
 * {@code docs/development.md} records them and what they leave open.
 */
class ReleaseFallbackRunnerTest {

    private static final Path WORKFLOWS = Path.of(".github", "workflows");

    private static final String CHOICE = "scripts/release-runner-choice.sh";

    private static final String PROVISION = "scripts/provision-temurin.sh";

    private static final String INPUT = "macos_arm64_fallback_label";

    private record Run(int status, String output) {
    }

    private static Run run(String... command) throws Exception {
        ProcessBuilder builder = new ProcessBuilder(command)
                .redirectErrorStream(true);
        // The scripts behave differently inside GitHub Actions; these
        // runs are of the scripts alone.
        builder.environment().remove("GITHUB_ENV");
        builder.environment().remove("GITHUB_PATH");
        builder.environment().remove("GITHUB_STEP_SUMMARY");
        Process process = builder.start();
        String output = new String(process.getInputStream().readAllBytes(),
                StandardCharsets.UTF_8);
        return new Run(process.waitFor(), output);
    }

    private static Run choose(String... arguments) throws Exception {
        String[] command = new String[arguments.length + 2];
        command[0] = "/bin/sh";
        command[1] = CHOICE;
        System.arraycopy(arguments, 0, command, 2, arguments.length);
        return run(command);
    }

    private static void posixShell() {
        Assumptions.assumeTrue(Files.isExecutable(Path.of("/bin/sh")),
                "the release scripts are POSIX shell");
    }

    @Test
    void aRehearsalUsesTheFallbackOnlyWhenItsInputSaysSo() throws Exception {
        posixShell();
        Run asked = choose("workflow_dispatch", "v7.4.0", "52366264271",
                "fallback", "");
        assertEquals(0, asked.status(), asked.output());
        assertEquals("release-fallback-52366264271", asked.output().strip(),
                "the label is the run's own");

        for (String requested : new String[] {"hosted", "", "Fallback",
                "fallback ", "yes"}) {
            Run hosted = choose("workflow_dispatch", "v7.4.0", "1",
                    requested, "");
            assertEquals(0, hosted.status(), hosted.output());
            assertEquals("", hosted.output().strip(),
                    "'" + requested + "' is not the word fallback, so the"
                            + " run is hosted");
        }

        // The publishing selector does not reach a rehearsal.
        Run variableOnly = choose("workflow_dispatch", "v7.4.0", "1",
                "hosted", "v7.4.0");
        assertEquals("", variableOnly.output().strip(),
                "a rehearsal is chosen by its input alone");
    }

    @Test
    void aTagPushUsesTheFallbackOnlyWhenTheVariableNamesThatTag()
            throws Exception {
        posixShell();
        Run named = choose("push", "v7.4.0", "9", "", "v7.4.0");
        assertEquals(0, named.status(), named.output());
        assertEquals("release-fallback-9", named.output().strip());

        // Left over from the release before: hosted.
        Run stale = choose("push", "v7.5.0", "9", "", "v7.4.0");
        assertEquals(0, stale.status(), stale.output());
        assertEquals("", stale.output().strip(),
                "a variable naming another tag must never carry a"
                        + " fallback into this release");

        for (String variable : new String[] {"", "7.4.0", "true",
                "fallback", "v7.4.0 "}) {
            Run hosted = choose("push", "v7.4.0", "9", "", variable);
            assertEquals("", hosted.output().strip(),
                    "'" + variable + "' does not name the tag");
        }

        // A tag push has no inputs; one cannot be smuggled in.
        Run inputOnly = choose("push", "v7.4.0", "9", "fallback", "");
        assertEquals("", inputOnly.output().strip(),
                "a publishing run is chosen by the variable alone");
    }

    @Test
    void anUnusableArgumentIsAUsageErrorNeverASilentChoice()
            throws Exception {
        posixShell();
        assertEquals(64, choose().status());
        assertEquals(64, choose("push", "v7.4.0").status());
        Run label = choose("workflow_dispatch", "v7.4.0",
                "1 other-label", "fallback", "");
        assertEquals(64, label.status(),
                "the run id becomes a runner label; it must be a"
                        + " number: " + label.output());
    }

    @Test
    void theReleaseWorkflowDefaultsToHostedAndAsksTheScript()
            throws IOException {
        String release = read("release.yml");
        Matcher input = Pattern.compile(
                "\n      macos_arm64_runner:\n(?:        .*\n|\n)+")
                .matcher(release);
        assertTrue(input.find(), "the rehearsal has a runner input");
        String block = input.group();
        assertTrue(block.contains("type: choice"), block);
        assertTrue(block.contains("default: hosted"),
                "hosted is the default: " + block);
        assertTrue(block.contains("- hosted") && block.contains("- fallback"),
                block);

        String agreement = job(release, "agreement");
        assertTrue(agreement.contains(CHOICE),
                "the choice is the tested script's, not inline shell");
        assertTrue(agreement.contains(
                "FALLBACK_FOR_TAG: ${{ vars.RELEASE_MACOS_ARM64_FALLBACK }}"),
                "the publishing selector is the repository variable");
        assertTrue(agreement.contains(
                "REQUESTED: ${{ github.event.inputs.macos_arm64_runner }}"));

        // Both packaging workflows receive the same resolved label.
        String pass = INPUT + ": ${{ needs.agreement.outputs." + INPUT + " }}";
        assertTrue(job(release, "images").contains(pass));
        assertTrue(job(release, "portable").contains(pass));

        // The jobs that hold the release's credentials and decide
        // what is published stay on GitHub's own runners.
        for (String hosted : new String[] {"agreement", "stage", "publish",
                "rehearsal"}) {
            assertTrue(job(release, hosted).contains(
                    "runs-on: ubuntu-latest"),
                    hosted + " never runs on the fallback");
            assertFalse(job(release, hosted).contains("self-hosted"));
        }
        assertEquals(1, count(release, "contents: write"),
                "only the publishing job can write");
    }

    @Test
    void onlyTheReleaseWorkflowCanSendAJobToTheFallback() throws IOException {
        // A self-hosted label appears in exactly two places, each
        // guarded by the workflow_call input.
        String guard = "${{ inputs." + INPUT + " && fromJSON(format("
                + "'[\"self-hosted\",\"macOS\",\"ARM64\",\"{0}\"]', inputs."
                + INPUT + ")) || '";
        String images = read("app-image.yml");
        assertTrue(job(images, "image").contains(
                "- os: " + guard + "macos-15' }}\n            cell: macos-arm64"),
                "the macOS arm64 cell is hosted macos-15 without a label");
        String dist = read("dist.yml");
        assertTrue(job(dist, "verify").contains(
                "        include:\n"),
                "the verification matrix is an include list");
        assertTrue(job(dist, "verify").contains(
                "          - os: " + guard + "macos-latest' }}\n"
                        + "          - os: ubuntu-latest\n"
                        + "          - os: windows-latest\n"),
                "the macOS verification is hosted macos-latest without"
                        + " a label, and the label array is ONE include"
                        + " entry: in a plain os list GitHub spreads an"
                        + " array into one job per label (run"
                        + " 52407685202)");
        for (String name : new String[] {"app-image.yml", "dist.yml"}) {
            assertFalse(read(name).contains("- ${{ inputs." + INPUT),
                    name + " never puts the label array in a plain list");
        }

        for (String name : new String[] {"app-image.yml", "dist.yml"}) {
            String workflow = read(name);
            assertEquals(1, count(workflow, "\"self-hosted\""),
                    name + " names a self-hosted runner once, behind"
                            + " the input");
            Matcher declared = Pattern.compile(
                    "\n  workflow_call:\n    inputs:\n(?:      #.*\n)*"
                            + "      " + INPUT + ":\n(?:        .*\n)+")
                    .matcher(workflow);
            assertTrue(declared.find(),
                    name + " takes the label only as a workflow_call input");
            assertTrue(declared.group().contains("default: ''"),
                    "and its default is empty, which is hosted");
            // A pull request and a manual run of the packaging
            // workflow itself have no way to supply it.
            assertFalse(workflow.contains("github.event.inputs." + INPUT));
            assertFalse(workflow.contains("vars."),
                    name + " reads no repository variable");
        }

        // No other workflow mentions a self-hosted runner at all, and
        // none runs on pull_request_target, which GitHub starts
        // without the approval a fork's pull request otherwise needs.
        try (Stream<Path> files = Files.list(WORKFLOWS)) {
            for (Path file : files.toList()) {
                String name = file.getFileName().toString();
                assertFalse(Files.readString(file).contains(
                        "pull_request_target"),
                        name + " must not run on pull_request_target");
                if (name.equals("app-image.yml") || name.equals("dist.yml")) {
                    continue;
                }
                assertFalse(Files.readString(file).contains("self-hosted"),
                        name + " must not name a self-hosted runner");
            }
        }
    }

    @Test
    void aFallbackJobInstallsTheVerifiedJdkAndSaysWhatItRanOn()
            throws IOException {
        String setup = "      - uses: actions/setup-java@v5\n"
                + "        if: runner.environment != 'self-hosted'\n";
        String verified = "        if: runner.environment == 'self-hosted'\n"
                + "        shell: bash\n"
                + "        run: " + PROVISION + " \"$RUNNER_TEMP/temurin\"\n";
        String image = job(read("app-image.yml"), "image");
        String verify = job(read("dist.yml"), "verify");
        for (String job : new String[] {image, verify}) {
            assertTrue(job.contains(setup),
                    "setup-java is for hosted runners only");
            assertTrue(job.contains(verified),
                    "a self-hosted job installs the checksum-verified JDK");
            assertTrue(job.indexOf(verified) < job.indexOf(
                    "actions/download-artifact"),
                    "before anything is built or verified with it");
        }
        // The runner type is the runner's own answer, written before
        // the image is built.
        assertTrue(image.contains("\"${{ runner.environment }}\" = self-hosted"));
        assertTrue(image.contains(
                "JURANOMETRIA_RUNNER_TYPE=self-hosted-fallback"));
        assertTrue(image.contains("JURANOMETRIA_RUNNER_TYPE=github-hosted"));
        assertTrue(image.indexOf("JURANOMETRIA_RUNNER_TYPE=")
                < image.indexOf("scripts/build-app-image.sh build/app-image\n"),
                "the step that builds the image runs after it");

        String build = Files.readString(Path.of("scripts/build-app-image.sh"));
        assertTrue(build.contains("echo \"runner: $runner\""));
        assertTrue(build.contains("echo \"jdk archive sha256: $jdk_sha\""));
        assertTrue(build.contains(
                "runner=\"${JURANOMETRIA_RUNNER_TYPE:-local}\""),
                "a build outside the workflows says local, which the"
                        + " artifact gate refuses to stage");
    }

    @Test
    void thePinnedJdkIsTheBuildEveryImageIsHeldTo() throws IOException {
        String pins = Files.readString(Path.of("scripts/jdk-pins.env"));
        Matcher build = Pattern.compile("(?m)^TEMURIN_BUILD=(\\S+)$")
                .matcher(pins);
        assertTrue(build.find(), pins);
        Matcher pin = Pattern.compile("TEMURIN_PIN: '([^']+)'")
                .matcher(read("app-image.yml"));
        assertTrue(pin.find(), "app-image.yml pins the runtime");
        assertTrue(build.group(1).startsWith(pin.group(1) + "+"),
                "the fallback's JDK " + build.group(1) + " is the build"
                        + " whose runtime the image check requires, "
                        + pin.group(1));
        Matcher url = Pattern.compile(
                "(?m)^TEMURIN_MACOS_AARCH64_URL=(\\S+)$").matcher(pins);
        assertTrue(url.find(), pins);
        assertTrue(url.group(1).startsWith(
                "https://github.com/adoptium/temurin21-binaries/releases/"
                        + "download/"), url.group(1));
        assertTrue(url.group(1).contains("aarch64_mac"), url.group(1));
        assertTrue(Pattern.compile(
                "(?m)^TEMURIN_MACOS_AARCH64_SHA256=[0-9a-f]{64}$")
                .matcher(pins).find(), "the archive is pinned by SHA-256");
    }

    /**
     * One test for both kinds of machine, deliberately: the display
     * run on CI accepts no aborted test, so a platform this cannot
     * test the refusal on is asserted to have no pin instead of being
     * assumed away.
     */
    @Test
    void anArchiveThatIsNotThePinnedBytesIsRefusedBeforeItIsUnpacked()
            throws Exception {
        posixShell();
        boolean pinned = System.getProperty("os.name").startsWith("Mac")
                && System.getProperty("os.arch").equals("aarch64");
        Path work = Files.createTempDirectory("provision-temurin");
        try {
            Path impostor = work.resolve("impostor.tar.gz");
            Files.writeString(impostor, "not the pinned archive");
            Path dest = work.resolve("jdk-home");
            ProcessBuilder builder = new ProcessBuilder("/bin/sh", PROVISION,
                    dest.toString()).redirectErrorStream(true);
            builder.environment().put("JURANOMETRIA_JDK_ARCHIVE",
                    impostor.toString());
            builder.environment().remove("GITHUB_ENV");
            builder.environment().remove("GITHUB_PATH");
            builder.environment().remove("GITHUB_STEP_SUMMARY");
            Process process = builder.start();
            String output = new String(
                    process.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8);
            int status = process.waitFor();
            if (pinned) {
                assertEquals(3, status, output);
                assertTrue(output.contains("refused"), output);
                try (Stream<Path> left = Files.list(dest)) {
                    assertEquals(0, left.count(),
                            "the refused bytes were not kept");
                }
            } else {
                // The fallback, and its pin, are for macOS arm64:
                // anywhere else the script installs nothing at all.
                assertEquals(2, status, output);
                assertTrue(output.contains("no pinned archive"), output);
            }
            assertFalse(Files.exists(dest.resolve("jdk")),
                    "nothing was unpacked");
        } finally {
            try (Stream<Path> walk = Files.walk(work)) {
                for (Path path : walk.sorted(
                        java.util.Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(path);
                }
            }
        }
    }

    private static int count(String text, String needle) {
        int count = 0;
        for (int at = text.indexOf(needle); at >= 0;
                at = text.indexOf(needle, at + needle.length())) {
            count++;
        }
        return count;
    }

    private static String read(String name) throws IOException {
        return Files.readString(WORKFLOWS.resolve(name),
                StandardCharsets.UTF_8);
    }

    /** The block of one top-level job, by its two-space-indented key. */
    private static String job(String workflow, String name) {
        Matcher start = Pattern.compile("\n  " + name + ":\n")
                .matcher(workflow);
        assertTrue(start.find(), "job " + name + " exists");
        Matcher next = Pattern.compile("\n  [a-z][a-z-]*:\n")
                .matcher(workflow);
        int end = workflow.length();
        if (next.find(start.end())) {
            end = next.start();
        }
        return workflow.substring(start.start(), end);
    }
}

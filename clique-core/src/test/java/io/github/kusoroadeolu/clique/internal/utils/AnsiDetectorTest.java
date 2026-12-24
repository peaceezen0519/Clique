package io.github.kusoroadeolu.clique.internal.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.extension.ExtendWith;
import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static io.github.kusoroadeolu.clique.internal.utils.Constants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SystemStubsExtension.class)
class AnsiDetectorTest {

    @SystemStub
    private EnvironmentVariables envVars;

    @BeforeEach
    void clearProperties() {
        System.clearProperty(CLIQUE_COLOR);
        envVars.remove(COLOR_TERM);
    }

    @Test
    void noColor_nonEmpty_disablesAnsi() {
        envVars.set(NO_COLOR, "1");
        AnsiDetector.refresh();
        assertFalse(AnsiDetector.ansiEnabled());
    }

    @Test
    void noColor_empty_doesNotDisableAnsi() {
        envVars.set(NO_COLOR, "");
        envVars.set(CLI_COLOR_FORCE, "1");
        AnsiDetector.refresh();
        assertTrue(AnsiDetector.ansiEnabled());
    }


    @Test
    void cliColorForce_set_enablesAnsi() {
        envVars.set(CLI_COLOR_FORCE, "1");
        AnsiDetector.refresh();
        assertTrue(AnsiDetector.ansiEnabled());
    }


    @Test
    @DisabledOnOs(value = OS.WINDOWS, disabledReason = "Colors are always on there")
    void colorterm_set_doesNotEnableAnsiWithoutTerminal() throws Exception {
        assertEquals("false", ansiEnabledInNewProcess(Map.of(COLOR_TERM, "truecolor", TERM, "xterm-256color")));
    }

    @Test
    void colorterm_set_canStillBeForcedWithoutTerminal() throws Exception {
        assertEquals("true", ansiEnabledInNewProcess(Map.of(COLOR_TERM, "truecolor", CLI_COLOR_FORCE, "1")));
    }

    // The output of the new process goes to a pipe, whatever the tests run in
    private static String ansiEnabledInNewProcess(Map<String, String> env) throws Exception {
        ProcessBuilder builder = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", classPath(AnsiDetector.class) + File.pathSeparator + classPath(PrintAnsiEnabled.class),
                PrintAnsiEnabled.class.getName()
        );
        builder.environment().keySet().removeAll(List.of(NO_COLOR, CLI_COLOR_FORCE, FORCE_COLOR, COLOR_TERM));
        builder.environment().putAll(env);
        Process process = builder.redirectErrorStream(true).start();
        return new String(process.getInputStream().readAllBytes()).trim();
    }

    private static Path classPath(Class<?> type) throws Exception {
        return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI());
    }

    static class PrintAnsiEnabled {
        public static void main(String[] args) {
            System.out.println(AnsiDetector.ansiEnabled());
        }
    }


    @Test
    void term_dumb_disablesAnsi() {
        envVars.set(TERM, "dumb");
        AnsiDetector.refresh();
        assertFalse(AnsiDetector.ansiEnabled());
    }

    @Test
    void term_plain_disablesAnsi() {
        envVars.set(TERM, "plain");
        AnsiDetector.refresh();
        assertFalse(AnsiDetector.ansiEnabled());
    }

    @Test
    void enableCliqueColors_updatesCache() {
        AnsiDetector.disableCliqueColors();
        assertFalse(AnsiDetector.ansiEnabled());
        AnsiDetector.enableCliqueColors();
        assertTrue(AnsiDetector.ansiEnabled());
    }

    @Test
    void disableCliqueColors_updatesCache() {
        AnsiDetector.enableCliqueColors();
        assertTrue(AnsiDetector.ansiEnabled());
        AnsiDetector.disableCliqueColors();
        assertFalse(AnsiDetector.ansiEnabled());
    }

}
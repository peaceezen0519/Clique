package io.github.kusoroadeolu.clique.components;

import io.github.kusoroadeolu.clique.internal.utils.AnsiDetector;
import io.github.kusoroadeolu.clique.internal.utils.Constants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MultiLineStyleTest {

    @BeforeEach
    void enableColors() {
        AnsiDetector.enableCliqueColors();
    }

    @AfterEach
    void detectColors() {
        System.clearProperty(Constants.CLIQUE_COLOR);
    }

    static Stream<Function<String, Component>> components() {
        return Stream.of(new Box()::content, new Frame()::nest);
    }

    @ParameterizedTest
    @MethodSource("components")
    void styleGoesOnInTheNextLines(Function<String, Component> component) {
        assertEquals(List.of("<31>one<0>", "<31>two<0>", "<31>three<0> four"),
                content(component.apply("[red]one\ntwo\nthree[/] four")));
    }

    @ParameterizedTest
    @MethodSource("components")
    void allStylesGoOnInTheNextLine(Function<String, Component> component) {
        assertEquals(List.of("<31><1>one<0>", "<31><1>two<0>"),
                content(component.apply("[red][bold]one\ntwo[/]")));
    }

    @ParameterizedTest
    @MethodSource("components")
    void styleThatIsNeverResetStaysInsideTheBorder(Function<String, Component> component) {
        assertEquals(List.of("<31>one<0>"), content(component.apply("[red]one")));
    }

    @ParameterizedTest
    @MethodSource("components")
    void bracketInOneLineDoesNotStopTheTagsInTheNext(Function<String, Component> component) {
        assertEquals(List.of("a[0", "<31>two<0>"), content(component.apply("a[0\n[red]two[/]")));
    }

    @ParameterizedTest
    @MethodSource("components")
    void nothingIsAddedWithoutStyles(Function<String, Component> component) {
        assertEquals(List.of("one", "two"), content(component.apply("one\ntwo")));
    }

    // The text between the borders, with styles as <31> and without resets that make no difference
    private static List<String> content(Component component) {
        return component.get().lines()
                .filter(line -> line.startsWith("│"))
                .map(line -> line.replaceAll("\u001b\\[([0-9;]*)m", "<$1>"))
                .map(line -> line.replaceAll("^│(<0>)?|│(<0>)?$", "").strip())
                .map(line -> line.replaceAll("(<0>)+", "<0>").replaceAll("((^|<0>)[^<]*)<0>$", "$1"))
                .toList();
    }
}

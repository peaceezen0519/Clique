package io.github.kusoroadeolu.clique.internal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GradientTest {

    private static final String RED = "\u001b[38;2;255;0;0m";
    private static final String PURPLE = "\u001b[38;2;127;0;127m";
    private static final String BLUE = "\u001b[38;2;0;0;255m";
    private static final String RESET = "\u001b[0m";

    private final Gradient gradient = new Gradient("#ff0000", "#0000ff");

    @ParameterizedTest
    @ValueSource(strings = {
            "x",
            "\uD83D\uDE00",                                         // 😀
            "\uD83C\uDDEB\uD83C\uDDF7",                             // 🇫🇷, two characters that form a flag
            "\uD83D\uDC4D\uD83C\uDFFD",                             // 👍🏽, with a skin tone
            "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67",     // 👨‍👩‍👧, joined
            "e\u0301"                                               // é with a separate accent
    })
    void oneVisibleCharacterGetsOneColor(String character) {
        assertEquals(RED + "a" + PURPLE + character + BLUE + "b" + RESET, gradient.apply("a" + character + "b"));
    }

    @Test
    void hyperlinkIsKept() {
        String open = "\u001b]8;;https://example.com\u001b\\";
        String close = "\u001b]8;;\u001b\\";

        assertEquals(open + RED + "g" + BLUE + "o" + close + RESET, gradient.apply(open + "go" + close));
    }

    @Test
    void hyperlinkThatEndsWithBelIsKept() {
        String open = "\u001b]8;;https://example.com\u0007";
        String close = "\u001b]8;;\u0007";

        assertEquals(open + RED + "g" + BLUE + "o" + close + RESET, gradient.apply(open + "go" + close));
    }

    @Test
    void stylesAreKept() {
        assertEquals("\u001b[1m" + RED + "a" + "\u001b[22;4m" + BLUE + "b" + RESET, gradient.apply("\u001b[1ma\u001b[22;4mb"));
    }

    @Test
    void escapeSequencesThatAreNoStyleAreKept() {
        assertEquals(RED + "a" + "\u001b[K" + BLUE + "b" + RESET, gradient.apply("a\u001b[Kb"));
    }
}

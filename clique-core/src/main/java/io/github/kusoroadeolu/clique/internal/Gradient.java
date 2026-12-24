package io.github.kusoroadeolu.clique.internal;

import io.github.kusoroadeolu.clique.internal.utils.MiscUtils;
import io.github.kusoroadeolu.clique.spi.RGBAnsiCode;
import io.github.kusoroadeolu.clique.style.StyleCode;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record Gradient(RGBAnsiCode from, RGBAnsiCode to) {

    // Either an escape sequence (a style that ends with a letter, or a hyperlink that ends with BEL or ESC \),
    // or one visible character. \X keeps flags, joined emojis and letters with separate accents together.
    private static final Pattern PART = Pattern.compile(
            "(?<escape>\u001b(?:\\[[0-?]*+[ -/]*+[@-~]|][^\u0007\u001b]*+(?:\u0007|\u001b\\\\)))|\\X"
    );

    public Gradient(String fromHex, String toHex) {
        this(MiscUtils.hex(fromHex), MiscUtils.hex(toHex));
    }

    public String apply(String text) {
        int d = Math.max(countVisible(text) - 1, 1);

        int colorIdx = 0;
        StringBuilder sb = new StringBuilder();
        Matcher part = PART.matcher(text);

        while (part.find()) {
            if (part.group("escape") == null) {
                double t = (double) colorIdx / d;
                int r = (int) (from.red() + t * (to.red() - from.red()));
                int g = (int) (from.green() + t * (to.green() - from.green()));
                int b = (int) (from.blue() + t * (to.blue() - from.blue()));

                sb.append(new RGBColor(r, g, b).ansiSequence());
                colorIdx++;
            }
            sb.append(part.group());
        }

        return sb.append(StyleCode.RESET).toString();
    }

    private static int countVisible(String text) {
        return (int) PART.matcher(text).results().filter(part -> part.group("escape") == null).count();
    }
}

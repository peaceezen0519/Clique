package io.github.kusoroadeolu.clique;

import io.github.kusoroadeolu.clique.internal.utils.MiscUtils;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests that the example in the README prints what is shown there.
 */
class ReadmeExampleTest {

    @Test
    void exampleInReadme() throws IOException {
        String output = Clique.frame()
                .title("Trip")
                .nest("[bold]Next stops\nin spring[/]")
                .nest(Clique.table()
                        .headers("City", "한국어")
                        .row("Seoul", "서울")
                        .row("Busan", "부산"))
                .get();

        // The tests run in the folder of the module
        String readme = Files.readString(Path.of("..", "README.md"));
        String expected = readme.split("### Example\n", 2)[1].split("```\n")[2];
        assertEquals(expected, MiscUtils.stripAnsi(output) + "\n");
    }
}

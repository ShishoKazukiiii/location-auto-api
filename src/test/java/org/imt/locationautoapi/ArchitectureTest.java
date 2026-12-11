package org.imt.locationautoapi;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ArchitectureTest {

    private static final String BASE = "org.imt.locationautoapi.";
    private static final Path SOURCES = Path.of("src/main/java/org/imt/locationautoapi");

    @Test
    void domainDependsOnlyOnItselfAndTheJdk() {
        assertNoForbiddenReference("domain", line -> line.contains("org.springframework")
                || line.contains("jakarta.")
                || line.contains(BASE + "adapter")
                || line.contains(BASE + "application")
                || line.contains(BASE + "demo")
                || line.startsWith("import ") && !line.startsWith("import java.")
                && !line.startsWith("import " + BASE + "domain."));
    }

    @Test
    void adaptersInNeverReferenceAdaptersOut() {
        assertNoForbiddenReference("adapter/in", line -> line.contains(BASE + "adapter.out")
                || line.contains(BASE + "domain.port.out")
                || line.contains(BASE + "domain.service"));
    }

    @Test
    void adaptersOutNeverReferenceAdaptersIn() {
        assertNoForbiddenReference("adapter/out", line -> line.contains(BASE + "adapter.in")
                || line.contains(BASE + "domain.port.in")
                || line.contains(BASE + "domain.service"));
    }

    private static void assertNoForbiddenReference(String folder, Predicate<String> forbidden) {
        try (Stream<Path> files = Files.walk(SOURCES.resolve(folder))) {
            List<Path> classes = files.filter(file -> file.toString().endsWith(".java")).toList();
            assertFalse(classes.isEmpty());
            List<String> violations = classes.stream()
                    .flatMap(file -> linesOf(file).filter(forbidden).map(line -> file.getFileName() + " : " + line))
                    .toList();
            assertEquals(List.of(), violations);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static Stream<String> linesOf(Path file) {
        try {
            return Files.readAllLines(file).stream();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}

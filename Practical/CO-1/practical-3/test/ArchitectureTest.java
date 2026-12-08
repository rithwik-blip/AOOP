import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/** Currently FAILS. Its output is your task list. */
class ArchitectureTest {

    @Test void domainDoesNotImportInfrastructureOrWeb() throws Exception {
        List<String> violations = new ArrayList<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/waypoint/domain"))) {
            for (Path p : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                for (String line : Files.readAllLines(p)) {
                    if (line.startsWith("import waypoint.infra")
                            || line.startsWith("import waypoint.web"))
                        violations.add(p.getFileName() + " -> " + line.trim());
                }
            }
        }
        assertTrue(violations.isEmpty(),
                "domain must not depend outward:\n" + String.join("\n", violations));
    }

    @Test void noStaticMutableState() throws Exception {
        // TODO: scan for "static" without "final" in waypoint.domain
    }
}

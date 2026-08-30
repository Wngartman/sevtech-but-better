package dev.sbb.core.mixin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

class MixinStructureTest {
    private static final Pattern METHOD_DECLARATION = Pattern.compile(
            "^\\s*(?:public|protected|private|static|final|void|boolean|int|long|double|float|String|[A-Z][A-Za-z0-9_<>, ?\\[\\].]+)\\s+[^;=]*\\(");

    @Test
    void everyDeclaredMixinMethodIsPrivate() throws IOException {
        Path mixinSource = Path.of("src", "main", "java", "dev", "sbb", "core", "mixin");
        try (var files = Files.list(mixinSource)) {
            for (Path file : files.filter(path -> path.toString().endsWith("Mixin.java")).toList()) {
                int lineNumber = 0;
                for (String line : Files.readAllLines(file)) {
                    lineNumber++;
                    if (METHOD_DECLARATION.matcher(line).find() && !line.stripLeading().startsWith("private ")) {
                        fail(file.getFileName() + ":" + lineNumber
                                + " contains a non-private mixin method declaration: " + line.strip());
                    }
                }
            }
        }
    }
}

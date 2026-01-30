package run.bareflow.plugin.resolver.filesystem;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.CleanupMode;
import org.junit.jupiter.api.io.TempDir;

import run.bareflow.core.definition.FlowDefinition;
import run.bareflow.core.exception.SystemException;
import run.bareflow.runtime.parser.FlowYamlParser;

class FileSystemFlowDefinitionResolverTest {
    @TempDir(cleanup = CleanupMode.ON_SUCCESS)
    Path tempDir;

    private FileSystemFlowDefinitionResolver createResolver() {
        return new FileSystemFlowDefinitionResolver(tempDir, new FlowYamlParser());
    }

    @Test
    void testResolve_yamlFileExists() throws IOException {
        // Arrange
        String yaml = """
                name: testFlow
                steps:
                  - name: step1
                    module: TestModule
                    operation: op
                """;

        Path file = tempDir.resolve("testFlow.yaml");
        Files.writeString(file, yaml);

        var resolver = createResolver();

        // Act
        FlowDefinition def = resolver.resolve("testFlow");

        // Assert
        assertNotNull(def);
        assertEquals("testFlow", def.getName());
        assertEquals(1, def.getSteps().size());
    }

    @Test
    void testResolve_ymlFileExists() throws IOException {
        // Arrange
        String yaml = """
                name: testFlow
                steps:
                  - name: step1
                    module: TestModule
                    operation: op
                """;

        Path file = tempDir.resolve("testFlow.yml");
        Files.writeString(file, yaml);

        var resolver = createResolver();

        // Act
        FlowDefinition def = resolver.resolve("testFlow");

        // Assert
        assertNotNull(def);
        assertEquals("testFlow", def.getName());
    }

    @Test
    void testResolve_bothYamlAndYmlExist_shouldThrow() throws IOException {
        // Arrange
        Files.writeString(tempDir.resolve("testFlow.yaml"), "name: a\nsteps: []");
        Files.writeString(tempDir.resolve("testFlow.yml"), "name: b\nsteps: []");

        var resolver = createResolver();

        // Act & Assert
        assertThrows(SystemException.class, () -> resolver.resolve("testFlow"));
    }

    @Test
    void testResolve_noFile_shouldThrow() {
        var resolver = createResolver();

        assertThrows(SystemException.class, () -> resolver.resolve("unknownFlow"));
    }
}
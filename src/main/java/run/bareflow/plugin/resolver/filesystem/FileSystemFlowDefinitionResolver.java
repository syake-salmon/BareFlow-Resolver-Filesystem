package run.bareflow.plugin.resolver.filesystem;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import run.bareflow.core.definition.FlowDefinition;
import run.bareflow.core.exception.SystemException;
import run.bareflow.core.resolver.FlowDefinitionResolver;
import run.bareflow.runtime.parser.FlowYamlParser;

/**
 * Loads flow definitions from the filesystem.
 * Resolves flowName to: baseDir/flowName.yaml or baseDir/flowName.yml.
 * If both exist, throws an exception to avoid ambiguity.
 */
public class FileSystemFlowDefinitionResolver implements FlowDefinitionResolver {
    private final Path baseDir;
    private final FlowYamlParser parser;

    public FileSystemFlowDefinitionResolver(Path baseDir, FlowYamlParser parser) {
        this.baseDir = baseDir;
        this.parser = parser;
    }

    @Override
    public FlowDefinition resolve(String flowName) {
        Path yaml = baseDir.resolve(flowName + ".yaml");
        Path yml = baseDir.resolve(flowName + ".yml");

        boolean hasYaml = Files.exists(yaml);
        boolean hasYml = Files.exists(yml);

        if (hasYaml && hasYml) {
            throw new SystemException(
                    "Ambiguous flow definition: both " + yaml + " and " + yml + " exist");
        }

        Path file;
        if (hasYaml) {
            file = yaml;
        } else if (hasYml) {
            file = yml;
        } else {
            throw new SystemException(
                    "Flow YAML not found: expected " + yaml + " or " + yml);
        }

        try (InputStream in = Files.newInputStream(file)) {
            return parser.parse(in);
        } catch (IOException e) {
            throw new SystemException("Failed to read flow YAML: " + file, e);
        }
    }
}
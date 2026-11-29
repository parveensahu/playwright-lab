package com.learn.qa.ai;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * Tool: write a text file, but ONLY inside the ai/ folder.
 * The model chooses the path, so the path is untrusted input: without this check a confused
 * (or manipulated) model could overwrite pom.xml, source code, or ~/.zshrc.
 */
public class SaveFileTool implements Tool {

    private final Path allowedRoot;

    public SaveFileTool() {
        this(Paths.get("ai"));
    }

    public SaveFileTool(Path allowedRoot) {
        this.allowedRoot = allowedRoot.toAbsolutePath().normalize();
    }

    @Override
    public String name() {
        return "save_file";
    }

    @Override
    public String description() {
        return "Write a UTF-8 text file inside the ai/ folder (e.g. ai/stories/KAN-4.json). Paths outside ai/ are rejected.";
    }

    @Override
    public Map<String, Object> inputSchema() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "path", Map.of("type", "string", "description", "Relative path starting with ai/"),
                        "content", Map.of("type", "string")),
                "required", List.of("path", "content"));
    }

    @Override
    public String execute(Map<String, Object> input) throws Exception {
        String requested = String.valueOf(input.get("path"));
        Object content = input.get("content");
        if (content == null) {
            throw new IllegalArgumentException("missing required input 'content'");
        }

        // Resolve against the project root and NORMALIZE: "ai/../pom.xml" becomes "pom.xml".
        Path target = Paths.get(requested).toAbsolutePath().normalize();
        if (!target.startsWith(allowedRoot)) {
            throw new SecurityException("Refused: '" + requested + "' is outside " + allowedRoot.getFileName() + "/");
        }

        Files.createDirectories(target.getParent());
        Files.writeString(target, content.toString());
        return "Saved " + Paths.get("").toAbsolutePath().relativize(target) + " (" + content.toString().length() + " chars)";
    }
}

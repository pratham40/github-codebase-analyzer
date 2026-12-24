package com.projects.GithubRepositoryIntelligenceBackend.util;


import java.util.Locale;

public final class LanguageDetector {

    private LanguageDetector() {}

    public static String detect(String filePath) {

        String name = filePath
                .substring(filePath.lastIndexOf('/') + 1)
                .toLowerCase(Locale.ROOT);

        if (name.equals("dockerfile")) {
            return "Dockerfile";
        }

        if (name.equals("makefile")) {
            return "Makefile";
        }

        String extension = name.substring(
                name.lastIndexOf('.') + 1
        );

        return switch (extension) {

            case "java" -> "Java";

            case "py" -> "Python";

            case "js", "jsx" -> "JavaScript";

            case "ts", "tsx" -> "TypeScript";

            case "html" -> "HTML";

            case "css", "scss" -> "CSS";

            case "json" -> "JSON";

            case "xml" -> "XML";

            case "yaml", "yml" -> "YAML";

            case "properties" -> "Properties";

            case "md" -> "Markdown";

            case "sql" -> "SQL";

            case "go" -> "Go";

            case "rs" -> "Rust";

            case "cpp" -> "C++";

            case "c" -> "C";

            case "cs" -> "C#";

            case "php" -> "PHP";

            case "kt" -> "Kotlin";

            case "sh" -> "Shell";

            case "gradle" -> "Gradle";

            case "txt" -> "Text";

            default -> "Unknown";
        };
    }
}

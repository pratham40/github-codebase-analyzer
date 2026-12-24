package com.projects.GithubRepositoryIntelligenceBackend.util;



import java.util.Locale;
import java.util.Set;

import com.projects.GithubRepositoryIntelligenceBackend.dto.GitHubTreeResponse;

public final class FileFilter {

    private FileFilter() {}

    private static final long MAX_FILE_SIZE = 100_000;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".java",
            ".py",
            ".js",
            ".jsx",
            ".ts",
            ".tsx",
            ".html",
            ".css",
            ".scss",
            ".json",
            ".xml",
            ".yml",
            ".yaml",
            ".properties",
            ".md",
            ".sql",
            ".go",
            ".rs",
            ".cpp",
            ".c",
            ".cs",
            ".php",
            ".kt",
            ".sh",
            ".gradle",
            ".txt"
    );

    private static final Set<String> IGNORED_DIRECTORIES = Set.of(
            "node_modules",
            "target",
            "build",
            "dist",
            ".git",
            ".idea",
            ".vscode",
            "vendor",
            "__pycache__",
            ".next",
            "coverage"
    );

    private static final Set<String> IGNORED_FILES = Set.of(
            "package-lock.json",
            "yarn.lock",
            "pnpm-lock.yaml",
            "credentials.json",
            "secrets.json",
            "secrets.yml",
            "secrets.yaml"
    );

    public static boolean isAllowed(GitHubTreeResponse.TreeItem item) {

        if (!"blob".equals(item.type())) {
            return false;
        }

        // Skip symbolic links and non-regular files
        if (!"100644".equals(item.mode()) && !"100755".equals(item.mode())) {
            return false;
        }

        if (item.size() == null|| item.size() <= 0|| item.size() > MAX_FILE_SIZE) {
            return false;
        }

        String path = item.path().toLowerCase(Locale.ROOT);

        String[] parts = path.split("/");

        for (String part : parts) {

            if (IGNORED_DIRECTORIES.contains(part)) {
                return false;
            }
        }

        String fileName = parts[parts.length - 1];

        if (IGNORED_FILES.contains(fileName)
                || fileName.startsWith(".env")) {
            return false;
        }

        if (fileName.equals("dockerfile")
                || fileName.equals("makefile")) {
            return true;
        }

        return ALLOWED_EXTENSIONS.stream().anyMatch(fileName::endsWith);
        
    }
}

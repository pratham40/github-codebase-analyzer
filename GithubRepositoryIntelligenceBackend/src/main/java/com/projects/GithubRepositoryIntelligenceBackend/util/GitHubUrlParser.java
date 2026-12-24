package com.projects.GithubRepositoryIntelligenceBackend.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GitHubUrlParser {

    private GitHubUrlParser() {
    }

    private static final Pattern GITHUB_PATTERN =
            Pattern.compile(
                    "^https://github\\.com/([a-zA-Z0-9-]+)/" +
                    "([a-zA-Z0-9._-]+?)(?:\\.git)?/?$",
                    Pattern.CASE_INSENSITIVE
            );

    public static RepositoryInfo parse(String url) {

        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Repository URL is required");
        }

        Matcher matcher = GITHUB_PATTERN.matcher(url.trim());

        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid GitHub repository URL");
        }

        String owner = matcher.group(1);
        String name = matcher.group(2);

        if (name.equals(".") || name.equals("..")) {
            throw new IllegalArgumentException(
                    "Invalid repository name"
            );
        }

        return new RepositoryInfo(owner, name);
    }

    public record RepositoryInfo(
            String owner,
            String name
    ) {}
}
package com.projects.GithubRepositoryIntelligenceBackend.dto;

import jakarta.validation.constraints.NotBlank;

public record RepositoryRequest(
    @NotBlank(message = "Repository URL is required")
        String url
) {

}

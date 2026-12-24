package com.projects.GithubRepositoryIntelligenceBackend.dto;


import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubTreeResponse(

        String sha,

        List<TreeItem> tree,

        boolean truncated

) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TreeItem(

            String path,

            String mode,

            String type,

            String sha,

            Long size

    ) {}
}
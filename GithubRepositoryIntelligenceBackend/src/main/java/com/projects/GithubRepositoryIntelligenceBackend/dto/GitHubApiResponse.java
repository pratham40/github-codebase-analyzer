package com.projects.GithubRepositoryIntelligenceBackend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubApiResponse(

        Long id,

        String name,

        Owner owner,

        @JsonProperty("html_url")
        String htmlUrl,

        String description,

        String language,

        @JsonProperty("default_branch")
        String defaultBranch,

        @JsonProperty("stargazers_count")
        Integer stars,

        @JsonProperty("forks_count")
        Integer forks,

        @JsonProperty("open_issues_count")
        Integer openIssues,

        Long size

) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Owner(
            String login
    ) {}
}

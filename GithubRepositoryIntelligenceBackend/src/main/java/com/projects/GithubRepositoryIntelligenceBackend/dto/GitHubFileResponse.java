package com.projects.GithubRepositoryIntelligenceBackend.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubFileResponse(

        String sha,

        Long size,

        String content,

        String encoding

) {}
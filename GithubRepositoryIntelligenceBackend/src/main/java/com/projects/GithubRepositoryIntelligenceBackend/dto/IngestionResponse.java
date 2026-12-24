package com.projects.GithubRepositoryIntelligenceBackend.dto;


public record IngestionResponse(

        Long repositoryId,

        String repositoryName,

        int totalFiles,

        int eligibleFiles,

        int storedFiles,

        boolean limited,

        String message

) {}
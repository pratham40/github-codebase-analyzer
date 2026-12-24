package com.projects.GithubRepositoryIntelligenceBackend.dto;


public record ChunkingResponse(

        Long repositoryId,

        String repositoryName,

        int totalFiles,

        int processedFiles,

        int totalChunks,

        int chunkSize,

        int overlap,

        String message

) {}
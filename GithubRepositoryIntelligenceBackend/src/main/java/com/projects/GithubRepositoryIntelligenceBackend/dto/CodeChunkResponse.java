package com.projects.GithubRepositoryIntelligenceBackend.dto;


import com.projects.GithubRepositoryIntelligenceBackend.entity.CodeChunk;
import com.projects.GithubRepositoryIntelligenceBackend.entity.RepositoryFile;

public record CodeChunkResponse(

        Long id,

        Long fileId,

        String fileName,

        String filePath,

        String language,

        Integer chunkIndex,

        Integer startLine,

        Integer endLine,

        String content

) {

    public static CodeChunkResponse fromEntity(
            CodeChunk chunk
    ) {

        RepositoryFile file = chunk.getFile();

        return new CodeChunkResponse(
                chunk.getId(),
                file.getId(),
                file.getFileName(),
                file.getFilePath(),
                file.getLanguage(),
                chunk.getChunkIndex(),
                chunk.getStartLine(),
                chunk.getEndLine(),
                chunk.getContent()
        );
    }
}
package com.projects.GithubRepositoryIntelligenceBackend.dto;

import com.projects.GithubRepositoryIntelligenceBackend.entity.RepositoryFile;



public record FileResponse(

        Long id,
        String fileName,
        String filePath,
        String language,
        Long size

) {

    public static FileResponse fromEntity(RepositoryFile file) {

        return new FileResponse(
                file.getId(),
                file.getFileName(),
                file.getFilePath(),
                file.getLanguage(),
                file.getSize()
        );
    }
}
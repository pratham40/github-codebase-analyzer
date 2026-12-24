package com.projects.GithubRepositoryIntelligenceBackend.dto;



import java.time.LocalDateTime;

import com.projects.GithubRepositoryIntelligenceBackend.entity.GitHubRepository;
import com.projects.GithubRepositoryIntelligenceBackend.enums.RepositoryStatus;

public record RepositoryResponse(

        Long id,
        Long githubId,
        String name,
        String owner,
        String url,
        String description,
        String language,
        String defaultBranch,
        Integer stars,
        Integer forks,
        Integer openIssues,
        Long size,
        RepositoryStatus status,
        LocalDateTime createdAt

) {

    public static RepositoryResponse fromEntity(GitHubRepository repository) {

        return new RepositoryResponse(
                repository.getId(),
                repository.getGithubId(),
                repository.getName(),
                repository.getOwner(),
                repository.getUrl(),
                repository.getDescription(),
                repository.getLanguage(),
                repository.getDefaultBranch(),
                repository.getStars(),
                repository.getForks(),
                repository.getOpenIssues(),
                repository.getSize(),
                repository.getStatus(),
                repository.getCreatedAt()
        );
    }
}
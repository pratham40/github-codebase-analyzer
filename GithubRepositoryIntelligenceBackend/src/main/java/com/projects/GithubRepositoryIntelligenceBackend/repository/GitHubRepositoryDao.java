package com.projects.GithubRepositoryIntelligenceBackend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.projects.GithubRepositoryIntelligenceBackend.entity.GitHubRepository;
import com.projects.GithubRepositoryIntelligenceBackend.enums.RepositoryStatus;

@Repository
public interface  GitHubRepositoryDao extends JpaRepository<GitHubRepository,Long > {

    Optional<GitHubRepository> findByGithubId(Long githubId);

    Optional<GitHubRepository> findByUrl(String url);

    Optional<GitHubRepository> findByOwnerAndName(String owner,String name);

    boolean existsByUrl(String url);

    boolean existsByGithubId(Long githubId);

    List<GitHubRepository> findByStatus(RepositoryStatus status);

    List<GitHubRepository> findByLanguageIgnoreCase(String language);

    List<GitHubRepository> findAllByOrderByCreatedAtDesc();

}

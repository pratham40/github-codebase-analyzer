package com.projects.GithubRepositoryIntelligenceBackend.repository;



import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.projects.GithubRepositoryIntelligenceBackend.entity.RepositoryFile;

@Repository
public interface RepositoryFileDao extends JpaRepository<RepositoryFile, Long> {

    List<RepositoryFile> findByRepositoryId(Long repositoryId);

    Optional<RepositoryFile> findByRepositoryIdAndFilePath(Long repositoryId,String filePath);

    List<RepositoryFile> findByRepositoryIdAndLanguage(Long repositoryId,String language);

    long countByRepositoryId(Long repositoryId);

    void deleteByRepositoryId(Long repositoryId);
}
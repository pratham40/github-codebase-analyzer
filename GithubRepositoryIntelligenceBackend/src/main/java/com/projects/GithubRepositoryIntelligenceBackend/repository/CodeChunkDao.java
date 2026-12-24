package com.projects.GithubRepositoryIntelligenceBackend.repository;

import com.projects.GithubRepositoryIntelligenceBackend.entity.CodeChunk;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CodeChunkDao extends JpaRepository<CodeChunk, Long> {

    List<CodeChunk> findByFileIdOrderByChunkIndexAsc(Long fileId);

    long countByFileId(Long fileId);

    long countByFileRepositoryId(Long repositoryId);

    @Query("""
            SELECT c
            FROM CodeChunk c
            JOIN FETCH c.file f
            WHERE f.repository.id = :repositoryId
            ORDER BY f.filePath, c.chunkIndex
            """)
    List<CodeChunk> findAllByRepositoryId(@Param("repositoryId") Long repositoryId);

    @Modifying
    @Query("""
            DELETE FROM CodeChunk c
            WHERE c.file.id IN (
                SELECT f.id
                FROM RepositoryFile f
                WHERE f.repository.id = :repositoryId
            )
            """)
    int deleteAllByRepositoryId(@Param("repositoryId") Long repositoryId);
    
}

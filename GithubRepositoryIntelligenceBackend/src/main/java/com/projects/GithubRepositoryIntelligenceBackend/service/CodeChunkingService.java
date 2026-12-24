package com.projects.GithubRepositoryIntelligenceBackend.service;


import com.projects.GithubRepositoryIntelligenceBackend.dto.ChunkingResponse;
import com.projects.GithubRepositoryIntelligenceBackend.dto.CodeChunkResponse;
import com.projects.GithubRepositoryIntelligenceBackend.entity.CodeChunk;
import com.projects.GithubRepositoryIntelligenceBackend.entity.GitHubRepository;
import com.projects.GithubRepositoryIntelligenceBackend.entity.RepositoryFile;
import com.projects.GithubRepositoryIntelligenceBackend.enums.RepositoryStatus;
import com.projects.GithubRepositoryIntelligenceBackend.repository.CodeChunkDao;
import com.projects.GithubRepositoryIntelligenceBackend.repository.GitHubRepositoryDao;
import com.projects.GithubRepositoryIntelligenceBackend.repository.RepositoryFileDao;
import com.projects.GithubRepositoryIntelligenceBackend.util.CodeSplitter;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CodeChunkingService {

    private final CodeChunkDao chunkDao;

    private final RepositoryFileDao fileDao;

    private final GitHubRepositoryDao repositoryDao;

    @Value("${app.chunking.chunk-size:100}")
    private int chunkSize;

    @Value("${app.chunking.overlap:10}")
    private int overlap;

    @Transactional
    public ChunkingResponse chunkRepository(Long repositoryId) {

        // Step 1: Find repository
        GitHubRepository repository = repositoryDao
                .findById(repositoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Repository not found"
                ));

        // Step 2: Validate repository status
        if (repository.getStatus() != RepositoryStatus.INGESTED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Complete file ingestion before chunking"
            );
        }

        // Step 3: Retrieve stored source files
        List<RepositoryFile> files =
                fileDao.findByRepositoryId(repositoryId);

        if (files.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No repository files available for chunking"
            );
        }

        // Step 4: Remove previously generated chunks
        chunkDao.deleteAllByRepositoryId(repositoryId);

        // Step 5: Prepare new chunks
        List<CodeChunk> allChunks = new ArrayList<>();

        int processedFiles = 0;

        for (RepositoryFile file : files) {

            String content = file.getContent();

            if (content == null || content.isBlank()) {
                continue;
            }

            // Step 6: Split file content
            List<CodeSplitter.ChunkData> chunks =
                    CodeSplitter.split(
                            content,
                            chunkSize,
                            overlap
                    );

            // Step 7: Convert chunk data into entities
            for (CodeSplitter.ChunkData chunk : chunks) {

                CodeChunk codeChunk = CodeChunk.builder()
                        .file(file)
                        .chunkIndex(chunk.chunkIndex())
                        .content(chunk.content())
                        .startLine(chunk.startLine())
                        .endLine(chunk.endLine())
                        .build();

                allChunks.add(codeChunk);
            }

            if (!chunks.isEmpty()) {
                processedFiles++;
            }
        }

        // Step 8: Validate generated chunks
        if (allChunks.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "No usable code chunks were generated"
            );
        }

        // Step 9: Store generated chunks
        chunkDao.saveAll(allChunks);

        // Step 10: Return summary
        return new ChunkingResponse(
                repository.getId(),
                repository.getName(),
                files.size(),
                processedFiles,
                allChunks.size(),
                chunkSize,
                overlap,
                "Code chunking completed successfully"
        );
    }

    @Transactional(readOnly = true)
    public List<CodeChunkResponse> getChunksByFile(
            Long fileId
    ) {

        if (!fileDao.existsById(fileId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "File not found"
            );
        }

        return chunkDao
                .findByFileIdOrderByChunkIndexAsc(fileId)
                .stream()
                .map(CodeChunkResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CodeChunkResponse> getChunksByRepository(
            Long repositoryId
    ) {

        if (!repositoryDao.existsById(repositoryId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Repository not found"
            );
        }

        return chunkDao.findAllByRepositoryId(repositoryId)
                .stream()
                .map(CodeChunkResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CodeChunkResponse getChunkById(Long chunkId) {

        CodeChunk chunk = chunkDao.findById(chunkId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Code chunk not found"
                ));

        return CodeChunkResponse.fromEntity(chunk);
    }

    @Transactional(readOnly = true)
    public long getChunkCount(Long repositoryId) {

        if (!repositoryDao.existsById(repositoryId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Repository not found"
            );
        }

        return chunkDao.countByFileRepositoryId(repositoryId);
        
    }
}

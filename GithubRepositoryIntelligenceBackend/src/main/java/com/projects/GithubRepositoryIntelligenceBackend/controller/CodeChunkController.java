package com.projects.GithubRepositoryIntelligenceBackend.controller;


import com.projects.GithubRepositoryIntelligenceBackend.dto.ChunkingResponse;
import com.projects.GithubRepositoryIntelligenceBackend.dto.CodeChunkResponse;
import com.projects.GithubRepositoryIntelligenceBackend.service.CodeChunkingService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CodeChunkController {

    private final CodeChunkingService chunkingService;

    @PostMapping("/repositories/{repositoryId}/chunk")
    public ResponseEntity<ChunkingResponse> chunkRepository(
            @PathVariable Long repositoryId
    ) {

        return ResponseEntity.ok(
                chunkingService.chunkRepository(repositoryId)
        );
    }

    @GetMapping("/repositories/{repositoryId}/chunks")
    public ResponseEntity<List<CodeChunkResponse>>
    getRepositoryChunks(
            @PathVariable Long repositoryId
    ) {

        return ResponseEntity.ok(
                chunkingService.getChunksByRepository(repositoryId)
        );
    }

    @GetMapping("/files/{fileId}/chunks")
    public ResponseEntity<List<CodeChunkResponse>> getFileChunks(
            @PathVariable Long fileId
    ) {

        return ResponseEntity.ok(
                chunkingService.getChunksByFile(fileId)
        );
    }

    @GetMapping("/chunks/{chunkId}")
    public ResponseEntity<CodeChunkResponse> getChunkById(
            @PathVariable Long chunkId
    ) {

        return ResponseEntity.ok(
                chunkingService.getChunkById(chunkId)
        );
    }

    @GetMapping("/repositories/{repositoryId}/chunks/count")
    public ResponseEntity<Long> getChunkCount(
            @PathVariable Long repositoryId
    ) {

        return ResponseEntity.ok(
                chunkingService.getChunkCount(repositoryId)
        );
    }
}
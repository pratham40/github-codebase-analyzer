package com.projects.GithubRepositoryIntelligenceBackend.controller;


import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.projects.GithubRepositoryIntelligenceBackend.dto.FileResponse;
import com.projects.GithubRepositoryIntelligenceBackend.dto.IngestionResponse;
import com.projects.GithubRepositoryIntelligenceBackend.service.FileIngestionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FileController {

    private final FileIngestionService fileIngestionService;

    @PostMapping("/repositories/{id}/ingest")
    public ResponseEntity<IngestionResponse> ingestRepository(@PathVariable Long id) {

        return ResponseEntity.ok(
                fileIngestionService.ingestRepository(id)
        );
    }

    @GetMapping("/repositories/{id}/files")
    public ResponseEntity<List<FileResponse>> getFiles(@PathVariable Long id) {

        return ResponseEntity.ok(
                fileIngestionService.getRepositoryFiles(id)
        );
    }

    @GetMapping(value = "/files/{fileId}/content",produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getFileContent(@PathVariable Long fileId) {

        return ResponseEntity.ok(
                fileIngestionService.getFileContent(fileId)
        );
    }
}
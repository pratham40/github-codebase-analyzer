package com.projects.GithubRepositoryIntelligenceBackend.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.projects.GithubRepositoryIntelligenceBackend.dto.RepositoryRequest;
import com.projects.GithubRepositoryIntelligenceBackend.dto.RepositoryResponse;
import com.projects.GithubRepositoryIntelligenceBackend.service.RepositoryService;

@RestController
@RequestMapping("/api/repositories")
@RequiredArgsConstructor
public class RepositoryController {

    private final RepositoryService repositoryService;

    @PostMapping
    public ResponseEntity<RepositoryResponse> importRepository(@Valid @RequestBody RepositoryRequest request) {

        RepositoryResponse response = repositoryService.importRepository(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<RepositoryResponse>> getAllRepositories() {

        return ResponseEntity.ok(
                repositoryService.getAllRepositories()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<RepositoryResponse> getRepositoryById(@PathVariable Long id) {

        return ResponseEntity.ok(
                repositoryService.getRepositoryById(id)
        );
        
    }
}

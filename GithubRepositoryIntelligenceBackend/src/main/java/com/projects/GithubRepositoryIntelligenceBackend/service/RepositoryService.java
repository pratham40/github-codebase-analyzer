package com.projects.GithubRepositoryIntelligenceBackend.service;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import com.projects.GithubRepositoryIntelligenceBackend.dto.GitHubApiResponse;
import com.projects.GithubRepositoryIntelligenceBackend.dto.RepositoryRequest;
import com.projects.GithubRepositoryIntelligenceBackend.dto.RepositoryResponse;
import com.projects.GithubRepositoryIntelligenceBackend.entity.GitHubRepository;
import com.projects.GithubRepositoryIntelligenceBackend.enums.RepositoryStatus;
import com.projects.GithubRepositoryIntelligenceBackend.repository.GitHubRepositoryDao;
import com.projects.GithubRepositoryIntelligenceBackend.util.GitHubUrlParser;

@Service
@RequiredArgsConstructor
public class RepositoryService {

    private final GitHubRepositoryDao repositoryDao;

    private final GitHubService gitHubService;

    public RepositoryResponse importRepository(RepositoryRequest request) {

        // Step 1: Extract owner and repository name
        var repoInfo = GitHubUrlParser.parse(request.url());

        // Step 2: Fetch metadata from GitHub
        GitHubApiResponse response =
                gitHubService.fetchRepository(
                        repoInfo.owner(),
                        repoInfo.name()
                );

        // Step 3: Check for duplicate repositories
        if (repositoryDao.existsByGithubId(response.id())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Repository already exists"
            );
        }

        // Step 4: Convert DTO into entity
        GitHubRepository repository = GitHubRepository.builder()
                .githubId(response.id())
                .name(response.name())
                .owner(response.owner().login())
                .url(response.htmlUrl())
                .description(response.description())
                .language(response.language())
                .defaultBranch(response.defaultBranch())
                .stars(response.stars())
                .forks(response.forks())
                .openIssues(response.openIssues())
                .size(response.size())
                .status(RepositoryStatus.IMPORTED)
                .build();

        // Step 5: Save into MySQL
        GitHubRepository savedRepository =
                repositoryDao.save(repository);

        // Step 6: Return response DTO
        return RepositoryResponse.fromEntity(savedRepository);
    }

    public List<RepositoryResponse> getAllRepositories() {

        return repositoryDao.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(RepositoryResponse::fromEntity)
                .toList();
    }

    public RepositoryResponse getRepositoryById(Long id) {

        GitHubRepository repository = repositoryDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Repository not found"
                ));

        return RepositoryResponse.fromEntity(repository);
    }
}
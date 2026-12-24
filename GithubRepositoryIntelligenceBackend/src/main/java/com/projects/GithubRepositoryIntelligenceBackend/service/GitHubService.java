package com.projects.GithubRepositoryIntelligenceBackend.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.projects.GithubRepositoryIntelligenceBackend.dto.GitHubApiResponse;
import com.projects.GithubRepositoryIntelligenceBackend.dto.GitHubFileResponse;
import com.projects.GithubRepositoryIntelligenceBackend.dto.GitHubTreeResponse;
import com.projects.GithubRepositoryIntelligenceBackend.exception.GitHubApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GitHubService {

    private final RestClient githubRestClient;

    public GitHubApiResponse fetchRepository(String owner, String repo) {
        try {

            GitHubApiResponse response = githubRestClient.get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .retrieve()
                    .onStatus(
                            status -> status.value() == 404,
                            (request, res) -> {
                                throw new GitHubApiException(
                                        "Repository not found or inaccessible",
                                        HttpStatus.NOT_FOUND
                                );
                            }
                    )
                    .onStatus(
                            status -> status.value() == 401,
                            (request, res) -> {
                                throw new GitHubApiException(
                                        "Invalid GitHub token",
                                        HttpStatus.BAD_GATEWAY
                                );
                            }
                    )
                    .onStatus(
                            status -> status.value() == 403
                            || status.value() == 429,
                            (request, res) -> {
                                throw new GitHubApiException(
                                        "GitHub access denied or rate limit exceeded",
                                        HttpStatus.SERVICE_UNAVAILABLE
                                );
                            }
                    )
                    .body(GitHubApiResponse.class);

            if (response == null) {
                throw new GitHubApiException(
                        "Empty response from GitHub",
                        HttpStatus.BAD_GATEWAY
                );
            }

            return response;

        } catch (RestClientException ex) {

            throw new GitHubApiException(
                    "Unable to fetch repository from GitHub",
                    HttpStatus.BAD_GATEWAY
            );
        }
    }

    public GitHubTreeResponse fetchRepositoryTree(String owner, String repo, String branch) {

        try {

            GitHubTreeResponse response = githubRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/repos/{owner}/{repo}/git/trees/{branch}")
                            .queryParam("recursive", "1")
                            .build(owner, repo, branch))
                    .retrieve()
                    .body(GitHubTreeResponse.class);

            if (response == null || response.tree() == null) {
                throw new GitHubApiException(
                        "Empty repository tree",
                        HttpStatus.BAD_GATEWAY
                );
            }

            if (response.truncated()) {

                throw new GitHubApiException(
                        "Repository tree is too large for a single request",
                        HttpStatus.UNPROCESSABLE_ENTITY
                );
            }

            return response;

        } catch (RestClientException ex) {

            throw new GitHubApiException(
                    "Unable to fetch repository tree",
                    HttpStatus.BAD_GATEWAY
            );
        }
    }

    public String fetchFileContent(String owner,String repo,String sha) {

        try {

            GitHubFileResponse response = githubRestClient.get()
                    .uri(
                            "/repos/{owner}/{repo}/git/blobs/{sha}",
                            owner,
                            repo,
                            sha
                    )
                    .retrieve()
                    .body(GitHubFileResponse.class);

            if (response == null
                    || response.content() == null
                    || !"base64".equalsIgnoreCase(response.encoding())) {

                throw new GitHubApiException(
                        "Invalid file content returned by GitHub",
                        HttpStatus.BAD_GATEWAY
                );
            }

            byte[] decodedBytes = Base64.getMimeDecoder().decode(response.content());

            return new String(decodedBytes,StandardCharsets.UTF_8);

        } catch (RestClientException | IllegalArgumentException ex) {

            throw new GitHubApiException(
                    "Unable to download or decode file",
                    HttpStatus.BAD_GATEWAY
            );
        }
    }
}

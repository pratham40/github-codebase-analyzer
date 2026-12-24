package com.projects.GithubRepositoryIntelligenceBackend.service;


import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.projects.GithubRepositoryIntelligenceBackend.dto.GitHubApiResponse;
import com.projects.GithubRepositoryIntelligenceBackend.exception.GitHubApiException;

@Service
@RequiredArgsConstructor
public class GitHubService {

    private final RestClient githubRestClient;

    public GitHubApiResponse fetchRepository(String owner,String repo) {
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
}
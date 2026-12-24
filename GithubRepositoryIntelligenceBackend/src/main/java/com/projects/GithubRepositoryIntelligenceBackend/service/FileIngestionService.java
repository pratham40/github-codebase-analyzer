package com.projects.GithubRepositoryIntelligenceBackend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.projects.GithubRepositoryIntelligenceBackend.dto.FileResponse;
import com.projects.GithubRepositoryIntelligenceBackend.dto.GitHubTreeResponse;
import com.projects.GithubRepositoryIntelligenceBackend.dto.IngestionResponse;
import com.projects.GithubRepositoryIntelligenceBackend.entity.GitHubRepository;
import com.projects.GithubRepositoryIntelligenceBackend.entity.RepositoryFile;
import com.projects.GithubRepositoryIntelligenceBackend.enums.RepositoryStatus;
import com.projects.GithubRepositoryIntelligenceBackend.repository.GitHubRepositoryDao;
import com.projects.GithubRepositoryIntelligenceBackend.repository.RepositoryFileDao;
import com.projects.GithubRepositoryIntelligenceBackend.util.FileFilter;
import com.projects.GithubRepositoryIntelligenceBackend.util.LanguageDetector;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileIngestionService {

    private final GitHubRepositoryDao repositoryDao;

    private final RepositoryFileDao fileDao;

    private final GitHubService gitHubService;

    private final TransactionTemplate transactionTemplate;

    private static final int MAX_FILES = 30;

    public IngestionResponse ingestRepository(Long repositoryId) {

        // Step 1: Find repository
        GitHubRepository repository = repositoryDao
                .findById(repositoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Repository not found"
                ));

        if (repository.getStatus() == RepositoryStatus.PROCESSING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Repository is already being processed"
            );
        }

        // Step 2: Update status
        repository.setStatus(RepositoryStatus.PROCESSING);

        repositoryDao.save(repository);

        try {

            // Step 3: Fetch repository tree
            GitHubTreeResponse tree =
                    gitHubService.fetchRepositoryTree(
                            repository.getOwner(),
                            repository.getName(),
                            repository.getDefaultBranch()
                    );

            // Step 4: Count files
            int totalFiles = (int) tree.tree()
                    .stream()
                    .filter(item -> "blob".equals(item.type()))
                    .count();

            // Step 5: Filter supported files
            List<GitHubTreeResponse.TreeItem> eligibleFiles =
                    tree.tree()
                            .stream()
                            .filter(FileFilter::isAllowed)
                            .toList();

            List<RepositoryFile> files = new ArrayList<>();

            // Step 6: Download files
            for (GitHubTreeResponse.TreeItem item : eligibleFiles.stream().limit(MAX_FILES).toList()) {

                String content = gitHubService.fetchFileContent(
                        repository.getOwner(),
                        repository.getName(),
                        item.sha()
                );

                String fileName = item.path()
                        .substring(item.path().lastIndexOf('/') + 1);

                // Step 7: Create file entity
                RepositoryFile file = RepositoryFile.builder()
                        .repository(repository)
                        .fileName(fileName)
                        .filePath(item.path())
                        .language(LanguageDetector.detect(item.path()))
                        .content(content)
                        .sha(item.sha())
                        .size(item.size())
                        .build();

                files.add(file);
            }

            // Step 8: Replace stored files atomically
            transactionTemplate.executeWithoutResult(status -> {

                fileDao.deleteByRepositoryId(repositoryId);

                fileDao.flush();

                fileDao.saveAll(files);

                repository.setStatus(RepositoryStatus.INGESTED);

                repositoryDao.save(repository);
            });

            // Step 9: Return summary
            return new IngestionResponse(
                    repository.getId(),
                    repository.getName(),
                    totalFiles,
                    eligibleFiles.size(),
                    files.size(),
                    eligibleFiles.size() > MAX_FILES,
                    "Repository files ingested successfully"
            );

        } catch (RuntimeException ex) {

            repository.setStatus(RepositoryStatus.FAILED);

            repositoryDao.save(repository);

            throw ex;
        }
    }

    public List<FileResponse> getRepositoryFiles(Long repositoryId) {

        return fileDao.findByRepositoryId(repositoryId)
                .stream()
                .map(FileResponse::fromEntity)
                .toList();
    }

    public String getFileContent(Long fileId) {

        RepositoryFile file = fileDao.findById(fileId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "File not found"
                ));

        return file.getContent();
    }
}

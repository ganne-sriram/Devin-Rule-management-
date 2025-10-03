package com.drools.rulesmanager.service;

import com.drools.rulesmanager.exception.GitException;
import com.drools.rulesmanager.model.GitStatus;
import com.drools.rulesmanager.model.PullRequestRequest;
import com.drools.rulesmanager.model.PullRequestResponse;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

@Service
public class GitService {
    private static final Logger logger = LoggerFactory.getLogger(GitService.class);

    @Value("${git.provider}")
    private String gitProvider;

    @Value("${git.repository.url}")
    private String repositoryUrl;

    @Value("${git.default.branch}")
    private String defaultBranch;

    @Value("${git.rules.excel.path}")
    private String excelPath;

    @Value("${git.credentials.token}")
    private String token;

    @Value("${git.credentials.username}")
    private String username;

    private Git git;
    private Path localRepoPath;

    public File fetchRepository() {
        try {
            if (repositoryUrl == null || repositoryUrl.isEmpty()) {
                throw new GitException("Git repository URL is not configured");
            }

            localRepoPath = Paths.get(System.getProperty("java.io.tmpdir"), "drools-repo-" + System.currentTimeMillis());
            
            if (Files.exists(localRepoPath)) {
                Files.walk(localRepoPath)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
            }

            logger.info("Cloning repository from {} to {}", repositoryUrl, localRepoPath);

            Git.cloneRepository()
                .setURI(repositoryUrl)
                .setDirectory(localRepoPath.toFile())
                .setBranch(defaultBranch)
                .setCredentialsProvider(getCredentialsProvider())
                .call();

            git = Git.open(localRepoPath.toFile());

            File excelFile = localRepoPath.resolve(excelPath).toFile();
            if (!excelFile.exists()) {
                throw new GitException("Excel file not found at path: " + excelPath);
            }

            return excelFile;
        } catch (GitAPIException | IOException e) {
            throw new GitException("Failed to fetch repository", e);
        }
    }

    public GitStatus getStatus() {
        try {
            if (git == null) {
                return GitStatus.builder()
                    .repositoryUrl(repositoryUrl)
                    .currentBranch("Not fetched")
                    .hasUncommittedChanges(false)
                    .build();
            }

            Repository repository = git.getRepository();
            String branch = repository.getBranch();
            
            ObjectId head = repository.resolve("HEAD");
            String commitHash = head != null ? head.getName() : "N/A";

            boolean hasChanges = !git.status().call().isClean();

            RevCommit latestCommit = git.log().setMaxCount(1).call().iterator().next();
            LocalDateTime commitTime = LocalDateTime.ofInstant(
                Instant.ofEpochSecond(latestCommit.getCommitTime()),
                ZoneId.systemDefault()
            );

            return GitStatus.builder()
                .repositoryUrl(repositoryUrl)
                .currentBranch(branch)
                .lastCommitHash(commitHash.substring(0, 8))
                .lastFetchTime(commitTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .hasUncommittedChanges(hasChanges)
                .build();
        } catch (Exception e) {
            throw new GitException("Failed to get git status", e);
        }
    }

    public PullRequestResponse createPullRequest(PullRequestRequest request, File excelFile) {
        try {
            if (git == null) {
                throw new GitException("Repository not initialized. Please fetch first.");
            }

            String branchName = request.getBranchName();
            if (branchName == null || branchName.isEmpty()) {
                long timestamp = System.currentTimeMillis() / 1000;
                branchName = "devin/" + timestamp + "-rules-update";
            }

            git.checkout()
                .setCreateBranch(true)
                .setName(branchName)
                .call();

            Files.copy(excelFile.toPath(), localRepoPath.resolve(excelPath), 
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            git.add()
                .addFilepattern(excelPath)
                .call();

            String commitMessage = request.getCommitMessage() != null ? 
                request.getCommitMessage() : "Update decision table rules";

            git.commit()
                .setMessage(commitMessage)
                .call();

            git.push()
                .setCredentialsProvider(getCredentialsProvider())
                .setRemote("origin")
                .call();

            String prUrl = createPRViaProvider(branchName, request.getTitle(), request.getDescription());

            return PullRequestResponse.builder()
                .branchName(branchName)
                .prUrl(prUrl)
                .status("created")
                .build();
        } catch (Exception e) {
            throw new GitException("Failed to create pull request", e);
        }
    }

    private String createPRViaProvider(String branchName, String title, String description) {
        return "PR created on branch: " + branchName;
    }

    private UsernamePasswordCredentialsProvider getCredentialsProvider() {
        if (token != null && !token.isEmpty()) {
            return new UsernamePasswordCredentialsProvider(token, "");
        } else if (username != null && !username.isEmpty()) {
            return new UsernamePasswordCredentialsProvider(username, "");
        }
        return null;
    }

    public void cleanup() {
        try {
            if (git != null) {
                git.close();
            }
            if (localRepoPath != null && Files.exists(localRepoPath)) {
                Files.walk(localRepoPath)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
            }
        } catch (IOException e) {
            logger.error("Failed to cleanup git resources", e);
        }
    }
}

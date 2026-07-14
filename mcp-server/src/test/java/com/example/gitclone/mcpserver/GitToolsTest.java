package com.example.gitclone.mcpserver;

import com.example.gitclone.mcpserver.service.GitHubService;
import org.eclipse.jgit.api.Git;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GitToolsTest {
    @TempDir
    File temporaryFolder;

    @Test
    void cloneToolClonesIntoWorkspaceAndDetectsExistingRepository() throws Exception {
        File source = new File(temporaryFolder, "sample-repository");
        source.mkdirs();
        try (Git git = Git.init().setDirectory(source).call()) {
            Files.write(new File(source, "README.md").toPath(), "sample".getBytes(StandardCharsets.UTF_8));
            git.add().addFilepattern("README.md").call();
            git.commit().setMessage("Initial commit").setAuthor("Test", "test@example.com")
                    .setCommitter("Test", "test@example.com").call();
        }

        File workspace = new File(temporaryFolder, "workspace");
        GitHubService service = new GitHubService(workspace.getAbsolutePath());
        String firstResult = service.cloneGitRepository(source.toURI().toString());
        String secondResult = service.cloneGitRepository(source.toURI().toString());

        assertTrue(firstResult.startsWith("Repository cloned successfully:"));
        assertTrue(new File(workspace, "sample-repository/.git").isDirectory());
        assertTrue(secondResult.startsWith("Repository already exists:"));
    }
    @Test
    void cloneToolRejectsBlankRepositoryUrl() {
        File workspace = new File(temporaryFolder, "blank-workspace");
        GitHubService service = new GitHubService(workspace.getAbsolutePath());

        assertTrue(service.cloneGitRepository(" ").contains("repoUrl is required"));
        assertTrue(service.cloneGitRepository(null).contains("repoUrl is required"));
    }

    @Test
    void cloneToolReturnsUsefulFailureMessage() {
        File workspace = new File(temporaryFolder, "failure-workspace");
        GitHubService service = new GitHubService(workspace.getAbsolutePath());

        assertTrue(service.cloneGitRepository("not-a-valid-repository")
                .startsWith("Repository clone failed:"));
    }
}
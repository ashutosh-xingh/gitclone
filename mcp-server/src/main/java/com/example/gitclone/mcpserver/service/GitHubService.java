package com.example.gitclone.mcpserver.service;

import org.eclipse.jgit.api.Git;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class GitHubService {
    private final File workspace;

    public GitHubService(@Value("${mcp.workspace:workspace}") String workspacePath) {
        File configured = new File(workspacePath);
        this.workspace = configured.isAbsolute()
                ? configured
                : new File(System.getProperty("user.dir"), workspacePath);
    }

    @McpTool(
            name = "cloneGitRepository",
            description = "Clone a Git repository into the MCP workspace")
    public String cloneGitRepository(
            @McpToolParam(description = "Git repository URL") String repoUrl) {
        if (repoUrl == null || repoUrl.trim().isEmpty()) {
            return "Repository clone failed: repoUrl is required";
        }

        try {
            File destination = new File(workspace, extractRepositoryName(repoUrl));
            if (destination.exists()) {
                return "Repository already exists: " + destination.getAbsolutePath();
            }
            if (!workspace.exists() && !workspace.mkdirs()) {
                return "Repository clone failed: Could not create workspace directory";
            }

            try (Git ignored = Git.cloneRepository()
                    .setURI(repoUrl.trim())
                    .setDirectory(destination)
                    .call()) {
                return "Repository cloned successfully: " + destination.getAbsolutePath();
            }
        } catch (Exception e) {
            String reason = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            return "Repository clone failed: " + reason;
        }
    }

    private String extractRepositoryName(String repoUrl) {
        String value = repoUrl.trim().replace('\\', '/');
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        String name = value.substring(value.lastIndexOf('/') + 1);
        if (name.endsWith(".git")) {
            name = name.substring(0, name.length() - 4);
        }
        if (name.isEmpty() || ".".equals(name) || "..".equals(name)) {
            throw new IllegalArgumentException("Could not determine repository name");
        }
        return name;
    }
}
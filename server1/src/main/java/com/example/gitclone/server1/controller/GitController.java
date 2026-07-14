package com.example.gitclone.server1.controller;

import com.example.gitclone.server1.dto.GitCloneRequest;
import com.example.gitclone.server1.service.McpGitToolClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GitController {
    private final McpGitToolClient mcpClient;

    public GitController(McpGitToolClient mcpClient) {
        this.mcpClient = mcpClient;
    }

    @PostMapping("/server1/git/clone")
    public ResponseEntity<String> cloneRepository(@RequestBody GitCloneRequest request) {
        return ResponseEntity.ok(mcpClient.cloneRepository(request.getRepoUrl()));
    }
}
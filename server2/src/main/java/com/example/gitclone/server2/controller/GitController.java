package com.example.gitclone.server2.controller;

import com.example.gitclone.server2.dto.GitCloneRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class GitController {
    private final RestTemplate restTemplate;
    private final String mcpBaseUrl;

    public GitController(RestTemplate restTemplate,
                         @Value("${mcp.base-url:http://localhost:8073}") String mcpBaseUrl) {
        this.restTemplate = restTemplate;
        this.mcpBaseUrl = mcpBaseUrl;
    }

    @PostMapping("/server2/git/clone")
    public ResponseEntity<String> cloneRepository(@RequestBody GitCloneRequest request) {
        return forward("/mcp/git/clone", request);
    }

    @PostMapping("/server2/git/analyze-root-pom")
    public ResponseEntity<String> analyzeRootPom(@RequestBody GitCloneRequest request) {
        return forward("/mcp/git/analyze-root-pom", request);
    }

    @PostMapping("/server2/git/analyze-child-poms")
    public ResponseEntity<String> analyzeChildPoms(@RequestBody GitCloneRequest request) {
        return forward("/mcp/git/analyze-child-poms", request);
    }

    private ResponseEntity<String> forward(String path, GitCloneRequest request) {
        String response = restTemplate.postForObject(mcpBaseUrl + path, request, String.class);
        return ResponseEntity.ok(response);
    }
}
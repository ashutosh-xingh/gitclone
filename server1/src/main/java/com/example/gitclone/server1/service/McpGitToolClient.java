package com.example.gitclone.server1.service;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeoutException;

@Service
public class McpGitToolClient {
    private final List<McpSyncClient> clients;

    public McpGitToolClient(List<McpSyncClient> clients) {
        this.clients = clients;
    }

    public String cloneRepository(String repoUrl) {
        if (clients.isEmpty()) {
            return "MCP tool call failed: MCP server connection is not available";
        }
        try {
            McpSchema.CallToolResult result = clients.get(0).callTool(
                    new McpSchema.CallToolRequest(
                            "cloneGitRepository",
                            Collections.<String, Object>singletonMap("repoUrl", repoUrl == null ? "" : repoUrl)));
            StringBuilder response = new StringBuilder();
            for (McpSchema.Content content : result.content()) {
                if (content instanceof McpSchema.TextContent textContent) {
                    response.append(textContent.text());
                }
            }
            return response.length() == 0 ? "MCP clone tool returned no response" : response.toString();
        } catch (Exception e) {
            if (isTimeout(e)) {
                return "MCP tool call timed out. Please try again.";
            }
            String reason = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            return "MCP tool call failed: " + reason;
        }
    }

    private boolean isTimeout(Throwable error) {
        Throwable current = error;
        while (current != null) {
            if (current instanceof TimeoutException
                    || (current.getMessage() != null
                    && current.getMessage().toLowerCase().contains("timeout"))) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
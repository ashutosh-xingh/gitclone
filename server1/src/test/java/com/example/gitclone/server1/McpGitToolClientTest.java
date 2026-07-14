package com.example.gitclone.server1;

import com.example.gitclone.server1.service.McpGitToolClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class McpGitToolClientTest {
    @Test
    void cloneCallReturnsMcpToolResponse() {
        McpSyncClient client = mock(McpSyncClient.class);
        when(client.callTool(any())).thenReturn(new McpSchema.CallToolResult(
                Collections.singletonList(new McpSchema.TextContent("Repository cloned successfully: workspace/demo")),
                false));

        String response = new McpGitToolClient(Collections.singletonList(client))
                .cloneRepository("https://example.com/demo.git");

        assertEquals("Repository cloned successfully: workspace/demo", response);
    }

    @Test
    void cloneCallReturnsClearTimeoutMessage() {
        McpSyncClient client = mock(McpSyncClient.class);
        when(client.callTool(any())).thenThrow(new RuntimeException(new TimeoutException("slow MCP call")));

        String response = new McpGitToolClient(Collections.singletonList(client))
                .cloneRepository("https://example.com/demo.git");

        assertEquals("MCP tool call timed out. Please try again.", response);
    }
}
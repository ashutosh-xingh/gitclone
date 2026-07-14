package com.example.gitclone.server1;

import com.example.gitclone.server1.controller.GitController;
import com.example.gitclone.server1.service.McpGitToolClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GitController.class)
class GitControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private McpGitToolClient mcpClient;

    @Test
    void cloneEndpointReturnsMcpCloneResponse() throws Exception {
        when(mcpClient.cloneRepository("https://example.com/demo.git"))
                .thenReturn("Repository cloned successfully: workspace/demo");

        mockMvc.perform(post("/server1/git/clone")
                        .contentType("application/json")
                        .content("{\"repoUrl\":\"https://example.com/demo.git\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string("Repository cloned successfully: workspace/demo"));
    }
}
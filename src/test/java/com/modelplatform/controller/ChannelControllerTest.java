package com.modelplatform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.modelplatform.dto.ChannelDTO;
import com.modelplatform.enums.ChannelStatus;
import com.modelplatform.enums.ModelType;
import com.modelplatform.enums.Provider;
import com.modelplatform.service.ChannelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ChannelController集成测试
 */
@WebMvcTest(ChannelController.class)
class ChannelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChannelService channelService;

    @Test
    void testGetChannelList() throws Exception {
        // Arrange
        ChannelDTO.ListResponse response = new ChannelDTO.ListResponse();
        response.setId(1L);
        response.setName("测试渠道");
        response.setProvider(Provider.ALIBABA);
        response.setProviderName("阿里云");
        response.setModelType(ModelType.TEXT_CHAT);
        response.setModelTypeName("文本对话");
        response.setStatus(ChannelStatus.ACTIVE);
        response.setStatusName("启用");

        List<ChannelDTO.ListResponse> list = Arrays.asList(response);
        Page<ChannelDTO.ListResponse> page = new PageImpl<>(list);

        when(channelService.getChannelList(any(), any(), any(), any())).thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/channels")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].name").value("测试渠道"));
    }

    @Test
    void testCreateChannel() throws Exception {
        // Arrange
        ChannelDTO.CreateRequest request = new ChannelDTO.CreateRequest();
        request.setName("新渠道");
        request.setProvider(Provider.ALIBABA);
        request.setModelType(ModelType.TEXT_CHAT);
        request.setModelName("qwen-turbo");
        request.setApiKey("test-api-key");

        ChannelDTO.DetailResponse response = new ChannelDTO.DetailResponse();
        response.setId(1L);
        response.setName("新渠道");

        when(channelService.createChannel(any())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/channels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("新渠道"));
    }

    @Test
    void testGetChannelDetail() throws Exception {
        // Arrange
        ChannelDTO.DetailResponse response = new ChannelDTO.DetailResponse();
        response.setId(1L);
        response.setName("测试渠道");
        response.setProvider(Provider.ALIBABA);
        response.setProviderName("阿里云");

        when(channelService.getChannelDetail(1L)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/channels/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("测试渠道"));
    }

    @Test
    void testDeleteChannel() throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/api/channels/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testToggleStatus() throws Exception {
        // Arrange
        ChannelDTO.DetailResponse response = new ChannelDTO.DetailResponse();
        response.setId(1L);
        response.setStatus(ChannelStatus.INACTIVE);

        when(channelService.toggleStatus(1L)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(put("/api/channels/1/toggle-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetAvailableChannels() throws Exception {
        // Arrange
        ChannelDTO.Option option = new ChannelDTO.Option();
        option.setId(1L);
        option.setName("测试渠道");

        when(channelService.getAvailableChannels(ModelType.TEXT_CHAT))
                .thenReturn(Arrays.asList(option));

        // Act & Assert
        mockMvc.perform(get("/api/channels/options")
                        .param("modelType", "TEXT_CHAT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("测试渠道"));
    }
}
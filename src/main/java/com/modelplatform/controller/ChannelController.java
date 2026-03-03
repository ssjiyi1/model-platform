package com.modelplatform.controller;

import com.modelplatform.dto.ApiResponse;
import com.modelplatform.dto.ChannelDTO;
import com.modelplatform.enums.ChannelStatus;
import com.modelplatform.enums.ModelType;
import com.modelplatform.enums.Provider;
import com.modelplatform.service.ChannelService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 渠道管理控制器
 */
@RestController
@RequestMapping("/api/channels")
public class ChannelController {

    private final ChannelService channelService;

    public ChannelController(ChannelService channelService) {
        this.channelService = channelService;
    }

    /**
     * 获取渠道列表（分页）
     */
    @GetMapping
    public ApiResponse<Page<ChannelDTO.ListResponse>> getChannelList(
            @RequestParam(required = false) Provider provider,
            @RequestParam(required = false) ModelType modelType,
            @RequestParam(required = false) ChannelStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ChannelDTO.ListResponse> result = channelService.getChannelList(
                provider, modelType, status, pageable);
        return ApiResponse.success(result);
    }

    /**
     * 获取渠道详情
     */
    @GetMapping("/{id}")
    public ApiResponse<ChannelDTO.DetailResponse> getChannelDetail(@PathVariable Long id) {
        return ApiResponse.success(channelService.getChannelDetail(id));
    }

    /**
     * 创建渠道
     */
    @PostMapping
    public ApiResponse<ChannelDTO.DetailResponse> createChannel(
            @Valid @RequestBody ChannelDTO.CreateRequest request) {
        return ApiResponse.success("渠道创建成功", channelService.createChannel(request));
    }

    /**
     * 更新渠道
     */
    @PutMapping("/{id}")
    public ApiResponse<ChannelDTO.DetailResponse> updateChannel(
            @PathVariable Long id,
            @Valid @RequestBody ChannelDTO.UpdateRequest request) {
        return ApiResponse.success("渠道更新成功", channelService.updateChannel(id, request));
    }

    /**
     * 删除渠道
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteChannel(@PathVariable Long id) {
        channelService.deleteChannel(id);
        return ApiResponse.success("渠道删除成功", null);
    }

    /**
     * 切换渠道状态
     */
    @PutMapping("/{id}/toggle-status")
    public ApiResponse<ChannelDTO.DetailResponse> toggleStatus(@PathVariable Long id) {
        return ApiResponse.success("状态切换成功", channelService.toggleStatus(id));
    }

    /**
     * 测试渠道连通性
     */
    @PostMapping("/{id}/test")
    public ApiResponse<ChannelDTO.TestResult> testConnection(@PathVariable Long id) {
        return ApiResponse.success(channelService.testConnection(id));
    }

    /**
     * 获取指定类型的可用渠道选项
     */
    @GetMapping("/options")
    public ApiResponse<List<ChannelDTO.Option>> getAvailableChannels(
            @RequestParam ModelType modelType) {
        return ApiResponse.success(channelService.getAvailableChannels(modelType));
    }
}
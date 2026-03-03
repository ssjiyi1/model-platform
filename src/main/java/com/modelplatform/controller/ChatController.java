package com.modelplatform.controller;

import com.modelplatform.dto.ApiResponse;
import com.modelplatform.dto.ChannelDTO;
import com.modelplatform.model.ModelModels.*;
import com.modelplatform.provider.ModelProvider;
import com.modelplatform.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 聊天控制器
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final ExecutorService executorService = Executors.newCachedThreadPool();

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * 发送聊天消息
     */
    @PostMapping("/message")
    public ApiResponse<ChatResponse> sendMessage(@RequestBody ChatRequest request) {
        return ApiResponse.success(chatService.sendMessage(request));
    }

    /**
     * 流式聊天（SSE）
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sendMessageStream(@RequestParam Long channelId,
                                        @RequestParam String message) {
        SseEmitter emitter = new SseEmitter(60000L); // 60秒超时

        executorService.execute(() -> {
            try {
                ChatRequest request = new ChatRequest();
                request.setChannelId(channelId);
                request.setMessage(message);

                chatService.sendMessageStream(request, new ModelProvider.StreamCallback() {
                    @Override
                    public void onMessage(String content) {
                        try {
                            emitter.send(SseEmitter.event()
                                    .name("message")
                                    .data(content));
                        } catch (IOException e) {
                            emitter.completeWithError(e);
                        }
                    }

                    @Override
                    public void onComplete() {
                        emitter.complete();
                    }

                    @Override
                    public void onError(Exception e) {
                        try {
                            emitter.send(SseEmitter.event()
                                    .name("error")
                                    .data(e.getMessage()));
                        } catch (IOException ex) {
                            // ignore
                        }
                        emitter.completeWithError(e);
                    }
                });

            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        emitter.onTimeout(emitter::complete);
        emitter.onError(e -> emitter.complete());

        return emitter;
    }

    /**
     * 获取可用的聊天模型列表
     */
    @GetMapping("/models")
    public ApiResponse<List<ChannelDTO.Option>> getAvailableModels() {
        return ApiResponse.success(chatService.getAvailableModels());
    }
}
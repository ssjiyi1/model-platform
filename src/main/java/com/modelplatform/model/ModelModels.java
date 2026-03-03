package com.modelplatform.model;

import lombok.Data;

import java.util.List;

/**
 * 模型请求和响应模型类
 */
public class ModelModels {

    /**
     * 对话请求
     */
    @Data
    public static class ChatRequest {
        private Long channelId;
        private String message;
        private String modelName;  // 模型名称
        private List<Message> history;
        private ChatParameters parameters;

        @Data
        public static class Message {
            private String role; // user, assistant, system
            private String content;
        }

        @Data
        public static class ChatParameters {
            private Double temperature = 0.7;
            private Double topP = 0.9;
            private Integer maxTokens = 2048;
        }
    }

    /**
     * 对话响应
     */
    @Data
    public static class ChatResponse {
        private String content;
        private Integer promptTokens;
        private Integer completionTokens;
        private Integer totalTokens;
        private Long responseTime;
    }

    /**
     * 语音合成请求
     */
    @Data
    public static class SpeechRequest {
        private Long channelId;
        private String text;
        private String voice;
        private SpeechParameters parameters;

        @Data
        public static class SpeechParameters {
            private Double speed = 1.0;
            private Double volume = 0.7;
            private Integer pitch = 0;
        }
    }

    /**
     * 语音合成响应
     */
    @Data
    public static class SpeechResponse {
        private String audioUrl;
        private String format;
        private Integer duration;
        private Long responseTime;
    }

    /**
     * 音色选项
     */
    @Data
    public static class VoiceOption {
        private String id;
        private String name;
        private String description;
        private String previewUrl;
    }

    /**
     * 视频生成请求
     */
    @Data
    public static class VideoGenerationRequest {
        private Long channelId;
        private String mode; // text, image
        private String prompt;
        private String imageUrl;
        private VideoParameters parameters;

        @Data
        public static class VideoParameters {
            private Integer duration = 5;
            private String resolution = "1080p";
            private Integer fps = 30;
            private String style = "realistic";
        }
    }

    /**
     * 视频生成响应
     */
    @Data
    public static class VideoGenerationResponse {
        private String taskId;
        private String status;
        private Integer progress;
        private String videoUrl;
        private Long responseTime;
    }

    /**
     * 视频理解请求
     */
    @Data
    public static class VideoUnderstandingRequest {
        private Long channelId;
        private String videoUrl;
        private AnalysisParameters parameters;

        @Data
        public static class AnalysisParameters {
            private String depth = "standard"; // basic, standard, deep
            private String format = "summary"; // summary, timeline, detailed
            private List<String> dimensions; // person, scene, action, object, ocr
        }
    }

    /**
     * 视频理解响应
     */
    @Data
    public static class VideoUnderstandingResponse {
        private String summary;
        private List<TimelineItem> timeline;
        private List<String> tags;
        private Long responseTime;

        @Data
        public static class TimelineItem {
            private String startTime;
            private String endTime;
            private String description;
        }
    }

    /**
     * 视频问答请求
     */
    @Data
    public static class VideoQARequest {
        private Long channelId;
        private String videoUrl;
        private String question;
    }

    /**
     * 视频问答响应
     */
    @Data
    public static class VideoQAResponse {
        private String answer;
        private Long responseTime;
    }
}
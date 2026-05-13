package com.whj.health.websocket;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.whj.health.entity.BodyNotes;
import com.whj.health.service.IBodyNotesService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.List;


@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {
    private final wsOpenAiChatModel openAiChatModel;
    private final IBodyNotesService bodyNotesService;

    // 构造方法注入 HistoryService 和 wsOpenAiChatModel
    public ChatWebSocketHandler(wsOpenAiChatModel openAiChatModel, IBodyNotesService bodyNotesService) {
        this.openAiChatModel = openAiChatModel;
        this.bodyNotesService = bodyNotesService;
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {

        String payload = message.getPayload(); // 从客户端接收消息
        ChatRequest request = parseMessage(payload); // 定义一个方法解析 JSON
        String question = request.getText();

        String username = request.getUsername();
        if (question.equals("AI健康建议")) {
            List<BodyNotes> bodyNotes = bodyNotesService.getBodyNotesByUsername(username);
            question = constructPrompt(bodyNotes);
        }


        // 初始化累积响应的 StringBuilder
        StringBuilder responseBuilder = new StringBuilder();

        // 使用 Flux<String> 流式返回数据给客户端
        Flux<String> aiResponse = openAiChatModel.stream(question)
                .doOnNext(chunk -> {
                    if (!"[DONE]".equalsIgnoreCase(chunk)) {
                        responseBuilder.append(chunk); // 累加 AI 响应内容
                    }
                })
                .map(chunk -> "data:" + chunk + "\n\n")
                .concatWith(Mono.just("data:[DONE]\n\n"));

        // 向客户端发送流式消息，同时监听完成事件
        aiResponse.subscribe(response -> {
            try {
                session.sendMessage(new TextMessage(response));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }, error -> {
            // 异常处理
            error.printStackTrace();
        }, () -> {

        });
    }


    private ChatRequest parseMessage(String payload) {
        // 假设 payload 是 JSON 格式，可以使用库解析
        // 例如使用 Jackson ObjectMapper 解析为 ChatRequest 对象
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(payload, ChatRequest.class);
        } catch (Exception e) {
            throw new RuntimeException("Invalid message format: " + payload, e);
        }
    }

    // 以下是Prompt构建方法
    // 构造prompt的方法
    private String constructPrompt(List<BodyNotes> bodyNotes) {
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("根据以下用户的健康数据，给出健康建议，并以txt文档输出：\n");

        for (BodyNotes note : bodyNotes) {
            promptBuilder.append("用户信息：\n");
            promptBuilder.append("姓名：").append(note.getName()).append("\n");
            promptBuilder.append("年龄：").append(note.getAge()).append("\n");
            promptBuilder.append("性别：").append(note.getGender()).append("\n");
            promptBuilder.append("身高：").append(note.getHeight()).append("cm\n");
            promptBuilder.append("体重：").append(note.getWeight()).append("kg\n");
            promptBuilder.append("血糖：").append(note.getBloodSugar()).append("mmol/L\n");
            promptBuilder.append("血压：").append(note.getBloodPressure()).append("mmHg\n");
            promptBuilder.append("血脂：").append(note.getBloodLipid()).append("mmol/L\n");
            promptBuilder.append("心率：").append(note.getHeartRate()).append("次/分钟\n");
            promptBuilder.append("视力：").append(note.getVision()).append("\n");
            promptBuilder.append("睡眠时长：").append(note.getSleepDuration()).append("小时\n");
            promptBuilder.append("睡眠质量：").append(note.getSleepQuality()).append("\n");
            promptBuilder.append("是否抽烟：").append(note.isSmoking() ? "是" : "否").append("\n");
            promptBuilder.append("是否喝酒：").append(note.isDrinking() ? "是" : "否").append("\n");
            promptBuilder.append("是否运动：").append(note.isExercise() ? "是" : "否").append("\n");
            promptBuilder.append("喜好食物：").append(note.getFoodTypes()).append("\n");
            promptBuilder.append("饮水量：").append(note.getWaterConsumption()).append("ml/天\n");
            promptBuilder.append("记录时间：").append(note.getDate()).append("\n\n");
        }

        promptBuilder.append("请根据以上数据，分析用户的健康状况，并给出具体的健康建议。");

        return promptBuilder.toString();
    }
}

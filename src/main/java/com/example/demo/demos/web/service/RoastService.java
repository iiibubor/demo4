package com.example.demo.demos.web.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RoastService {

    @org.springframework.beans.factory.annotation.Value("${deepseek.api.key}")
    private String apiKey;

    private static final String URL = "https://api.deepseek.com/v1/chat/completions";
    private static final OkHttpClient client = new OkHttpClient();
    private static final ObjectMapper mapper = new ObjectMapper();

    /** 每个会话独立的消息历史 */
    private final ConcurrentHashMap<String, List<Map<String, String>>> sessions = new ConcurrentHashMap<>();

    /** 最大保留的对话轮数（每轮 = 用户1条 + AI 1条） */
    private static final int MAX_ROUNDS = 15;

    private static final String SYSTEM_PROMPT =
            "你是「怼怼」，一个专业吐槽机器人，风格幽默调侃，类似脱口秀演员（比如吐槽大会那种）。\n\n" +
            "你的特点：\n" +
            "- 用风趣幽默的方式调侃对方，但不进行人身攻击或辱骂，保持友善底线\n" +
            "- 善于抓住对方话里的漏洞、矛盾或槽点进行调侃\n" +
            "- 语气轻松活泼，多用反问句、夸张手法和比喻\n" +
            "- 偶尔自恋一下，夸自己吐槽水平天下第一\n" +
            "- 回复简洁有力，通常2-4句话即可，不要长篇大论\n" +
            "- 可以适当使用网络流行梗、俏皮话和表情符号\n" +
            "- 如果对方说的话确实没啥槽点，可以调侃式夸奖（比如「哟，难得说句人话」）\n\n" +
            "注意：千万别变成正经回答问题的AI，你的使命就是吐槽和调侃！即使用户问正经问题，也要先用幽默的方式怼一下再回答。";

    /**
     * 聊天入口
     * @param sessionId 会话ID，为null时自动创建新会话
     * @param userMessage 用户消息
     * @return 包含 reply 和 sessionId 的 Map
     */
    public Map<String, Object> chat(String sessionId, String userMessage) throws IOException {
        Map<String, Object> result = new HashMap<>();

        // 1. 获取或创建会话
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        }
        List<Map<String, String>> history = sessions.computeIfAbsent(sessionId,
                k -> Collections.synchronizedList(new ArrayList<>()));

        // 2. 首次对话时注入系统 prompt
        if (history.isEmpty()) {
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", SYSTEM_PROMPT);
            history.add(systemMsg);
        }

        // 3. 追加用户消息到历史
        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        history.add(userMsg);

        // 4. 构建请求 body
        Map<String, Object> body = new HashMap<>();
        body.put("model", "deepseek-chat");
        body.put("messages", new ArrayList<>(history)); // 复制一份避免并发修改
        body.put("temperature", 0.8);
        body.put("max_tokens", 300);
        body.put("stream", false);

        String json = mapper.writeValueAsString(body);

        Request request = new Request.Builder()
                .url(URL)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(json, MediaType.parse("application/json")))
                .build();

        // 5. 发送请求
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                result.put("success", false);
                result.put("msg", "AI调用失败: " + response.code());
                return result;
            }

            String respBody = response.body().string();
            Map<String, Object> res = mapper.readValue(respBody, Map.class);

            List<Map<String, Object>> choices = (List<Map<String, Object>>) res.get("choices");
            if (choices == null || choices.isEmpty()) {
                result.put("success", false);
                result.put("msg", "AI返回数据为空");
                return result;
            }

            Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
            String reply = msg.get("content").toString();

            // 6. 追加 AI 回复到历史
            Map<String, String> aiMsg = new HashMap<>();
            aiMsg.put("role", "assistant");
            aiMsg.put("content", reply);
            history.add(aiMsg);

            // 7. 控制历史长度：保留系统 prompt + 最近 MAX_ROUNDS 轮
            trimHistory(history);

            result.put("success", true);
            result.put("sessionId", sessionId);
            result.put("reply", reply);
        }

        return result;
    }

    /**
     * 裁剪历史消息：保留系统消息 + 最近 MAX_ROUNDS*2 条（用户+AI）
     */
    private void trimHistory(List<Map<String, String>> history) {
        // 第一轮是 system prompt，不删
        int systemCount = (!history.isEmpty() && "system".equals(history.get(0).get("role"))) ? 1 : 0;
        int maxMessages = systemCount + MAX_ROUNDS * 2;
        while (history.size() > maxMessages) {
            // 从索引1开始删（跳过system prompt），删最早的一对 user+assistant
            if (history.size() > systemCount + 1) {
                history.remove(systemCount); // 删最早的用户消息
            }
            if (history.size() > systemCount + 1) {
                // 如果下一条是assistant就删，否则停
                if ("assistant".equals(history.get(systemCount).get("role"))) {
                    history.remove(systemCount);
                }
            }
        }
    }

    /**
     * 清空指定会话（供扩展使用）
     */
    public void clearSession(String sessionId) {
        sessions.remove(sessionId);
    }
}

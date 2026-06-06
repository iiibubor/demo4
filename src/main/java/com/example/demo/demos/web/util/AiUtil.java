package com.example.demo.demos.web.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AiUtil {

    private static final String API_KEY = System.getenv("DEEPSEEK_API_KEY") != null
            ? System.getenv("DEEPSEEK_API_KEY") : "";
    private static final String URL = "https://api.deepseek.com/v1/chat/completions";
    private static final OkHttpClient client = new OkHttpClient();

    public static String chat(String prompt) throws IOException {

        ObjectMapper mapper = new ObjectMapper();

        // 纯 Java8 写法
        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);

        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(message);

        Map<String, Object> body = new HashMap<>();
        body.put("model", "deepseek-chat");
        body.put("messages", messages);

        String json = mapper.writeValueAsString(body);

        Request request = new Request.Builder()
                .url(URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(json, MediaType.parse("application/json")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String resp = response.body().string();
            Map<String, Object> res = mapper.readValue(resp, Map.class);

            List<Map<String, Object>> choices = (List<Map<String, Object>>) res.get("choices");
            Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
            return msg.get("content").toString();
        }
    }
}
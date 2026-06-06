package com.example.demo.demos.web.controller;

import com.example.demo.demos.web.entity.HealthRecord;
import com.example.demo.demos.web.service.FriendService;
import com.example.demo.demos.web.service.HealthService;
import com.example.demo.demos.web.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;




@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {
    @Autowired
    private UserService userService;

    @Autowired
    private HealthService healthService;

    @Autowired
    private FriendService friendService;

    @org.springframework.beans.factory.annotation.Value("${deepseek.api.key}")
    private String deepseekApiKey;

    @org.springframework.beans.factory.annotation.Value("${deepseek.api.url}")
    private String deepseekApiUrl;

    // 用户注册
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> data) {
        String name = data.get("name");
        String email = data.get("email");
        String password = data.get("password");
        return userService.register(name, email, password);
    }

    // 用户登录
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> data) {
        String email = data.get("email");
        String password = data.get("password");
        return userService.login(email, password);
    }

    // 搜索用户
    @GetMapping("/user/search")
    public Map<String, Object> searchUsers(@RequestParam String name, @RequestParam Integer userId) {
        return userService.searchUsers(name, userId);
    }

    // 更新用户头像
    @PostMapping("/user/updateAvatar")
    public Map<String, Object> updateAvatar(@RequestBody Map<String, Object> data) {
        // 确保 data 不为空，并且包含 userId 和 avatar 字段
        if (data == null || !data.containsKey("userId") || !data.containsKey("avatar")) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("msg", "请求参数不正确");
            return error;
        }
        Integer userId = (Integer) data.get("userId");
        String avatar = (String) data.get("avatar");
        return userService.updateAvatar(userId, avatar);
    }

    // 提交健康数据
    @PostMapping("/health/submit")
    public Map<String, Object> submitHealth(@RequestBody HealthRecord record) {
        return healthService.submitHealth(record);
    }

    // 获取健康记录
    @GetMapping("/health/records")
    public Map<String, Object> getRecords(@RequestParam Integer userId) {
        return healthService.getRecords(userId);
    }

    // AI健康分析
    @PostMapping("/health/analyze")
    public Map<String, Object> analyzeHealth(@RequestBody Map<String, Object> data) {
        Map<String, Object> result = new HashMap<>();
        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + deepseekApiKey);

            String userName = (String) data.get("userName");
            String prompt = "你是专业健康管理师，请根据用户"
                    + (userName == null ? "用户" : userName)
                    + "的健康数据，给出详细、易懂、专业的健康分析：\n"
                    + "1. 各项指标是否正常\n"
                    + "2. 存在哪些健康风险\n"
                    + "3. 具体改善建议\n"
                    + "4. 日常作息、饮食、运动建议\n\n"
                    + "健康数据：\n"
                    + "体温：" + data.get("temperature") + " ℃\n"
                    + "心率：" + data.get("heartRate") + " 次/分钟\n"
                    + "收缩压：" + data.get("bloodPressureHigh") + " mmHg\n"
                    + "舒张压：" + data.get("bloodPressureLow") + " mmHg\n"
                    + "体重：" + data.get("weight") + " kg\n"
                    + "皮肤状态：" + data.get("skinStatus") + "\n"
                    + "睡眠质量：" + data.get("sleepQuality") + "\n\n"
                    + "请用中文分点清晰说明，语气专业温和。";

            Map<String, Object> msg = new HashMap<>();
            msg.put("role", "user");
            msg.put("content", prompt);

            Map<String, Object> body = new HashMap<>();
            body.put("model", "deepseek-chat");
            body.put("messages", Collections.singletonList(msg));
            body.put("temperature", 0.7);
            body.put("stream", false);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(deepseekApiUrl, entity, String.class);

            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(response.getBody());

            if (rootNode.has("choices") && rootNode.get("choices").size() > 0) {
                JsonNode messageNode = rootNode.get("choices").get(0).get("message");
                String analysis = messageNode.get("content").asText();
                result.put("success", true);
                result.put("analysis", analysis);
            } else {
                result.put("success", false);
                result.put("msg", "AI返回数据格式异常");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("msg", "AI分析失败：" + e.getMessage());
        }
        return result;
    }
    @GetMapping("/api/health/history")
    public Map<String, Object> getHealthHistory(@RequestParam int userId) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> result1 = healthService.getRecords(userId);
        result.put("success", true);
        result.put("list", result1);
        return result;
    }
    // 添加好友
    @PostMapping("/friend/add")
    public Map<String, Object> addFriend(@RequestBody Map<String, Object> data) {
        Integer userId = (Integer) data.get("userId");
        Integer friendId = (Integer) data.get("friendId");
        return friendService.addFriend(userId, friendId);
    }

    // 获取好友列表
    @GetMapping("/friend/list")
    public Map<String, Object> getFriendList(@RequestParam Integer userId) {
        return friendService.getFriendList(userId);
    }
}
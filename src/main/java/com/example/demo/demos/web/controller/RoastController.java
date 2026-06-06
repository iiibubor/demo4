package com.example.demo.demos.web.controller;

import com.example.demo.demos.web.service.RoastService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/roast")
@CrossOrigin(origins = "*")
public class RoastController {

    @Autowired
    private RoastService roastService;

    /**
     * 怼怼聊天接口
     * @param data { sessionId: "xxx或null", message: "用户说的话" }
     * @return { success, sessionId, reply, userName }
     */
    @PostMapping("/chat")
    public Map<String, Object> chat(@RequestBody Map<String, String> data) {
        Map<String, Object> result = new HashMap<>();

        String sessionId = data.get("sessionId");
        String message = data.get("message");

        // 校验：消息不能为空
        if (message == null || message.trim().isEmpty()) {
            message = "你好呀"; // 默认开场白
        }

        try {
            Map<String, Object> roastResult = roastService.chat(sessionId, message.trim());
            if ((boolean) roastResult.get("success")) {
                result.put("success", true);
                result.put("sessionId", roastResult.get("sessionId"));
                result.put("reply", roastResult.get("reply"));
                result.put("userName", "怼怼");
            } else {
                result.putAll(roastResult);
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("msg", "怼怼暂时掉线了：" + e.getMessage());
        }

        return result;
    }
}

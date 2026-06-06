package com.example.demo.demos.web.service;

import com.example.demo.demos.web.entity.User;
import com.example.demo.demos.web.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;

    public Map<String, Object> register(String name, String email, String password) {
        Map<String, Object> result = new HashMap<>();
        try {
            userMapper.register(name, email, password);
            result.put("success", true);
            result.put("msg", "注册成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("msg", "注册失败，邮箱可能已被使用");
        }
        return result;
    }

    public Map<String, Object> login(String email, String password) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userMapper.login(email, password);
            if (user != null) {
                result.put("success", true);
                result.put("userId", user.getId());
                result.put("userName", user.getName());
                result.put("avatar", user.getAvatar());
            } else {
                result.put("success", false);
                result.put("msg", "邮箱或密码错误");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("msg", "登录失败");
        }
        return result;
    }

    public Map<String, Object> searchUsers(String name, Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<User> users = userMapper.searchUsers(name, userId);
            result.put("success", true);
            result.put("users", users);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("msg", "搜索失败");
        }
        return result;
    }

    public Map<String, Object> updateAvatar(Integer userId, String avatar) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查头像数据是否为空
            if (avatar == null || avatar.isEmpty()) {
                result.put("success", false);
                result.put("msg", "头像数据不能为空");
                return result;
            }
            userMapper.updateAvatar(userId, avatar);
            result.put("success", true);
            result.put("msg", "头像更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("msg", "头像更新失败：" + e.getMessage());
        }
        return result;
    }
}
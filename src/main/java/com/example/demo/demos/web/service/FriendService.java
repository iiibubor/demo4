package com.example.demo.demos.web.service;

import com.example.demo.demos.web.entity.User;
import com.example.demo.demos.web.mapper.FriendMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FriendService {
    @Autowired
    private FriendMapper friendMapper;

    public Map<String, Object> addFriend(Integer userId, Integer friendId) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (friendMapper.isFriend(userId, friendId) > 0) {
                result.put("success", false);
                result.put("msg", "你们已经是好友了");
                return result;
            }
            friendMapper.addFriend(userId, friendId);
            friendMapper.addFriend(friendId, userId); // 双向添加好友
            result.put("success", true);
            result.put("msg", "添加好友成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("msg", "添加好友失败");
        }
        return result;
    }

    public Map<String, Object> getFriendList(Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<User> friends = friendMapper.getFriendList(userId);
            result.put("success", true);
            result.put("friends", friends);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("msg", "获取好友列表失败");
        }
        return result;
    }
}
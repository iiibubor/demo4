package com.example.demo.demos.web.service;

import com.example.demo.demos.web.entity.HealthRecord;
import com.example.demo.demos.web.mapper.HealthRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HealthService {
    @Autowired
    private HealthRecordMapper healthRecordMapper;

    public Map<String, Object> submitHealth(HealthRecord record) {
        Map<String, Object> result = new HashMap<>();
        try {
            healthRecordMapper.submitHealth(record);
            result.put("success", true);
            result.put("msg", "健康数据提交成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("msg", "健康数据提交失败");
        }
        return result;
    }

    public Map<String, Object> getRecords(Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<HealthRecord> records = healthRecordMapper.getRecords(userId);
            result.put("success", true);
            result.put("records", records);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("msg", "获取健康记录失败");
        }
        return result;
    }

}
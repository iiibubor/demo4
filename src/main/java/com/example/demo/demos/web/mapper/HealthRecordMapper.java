package com.example.demo.demos.web.mapper;

import com.example.demo.demos.web.entity.HealthRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface HealthRecordMapper {
    @Insert("INSERT INTO health_record (user_id, temperature, heart_rate, blood_pressure_high, blood_pressure_low, weight, skin_status, sleep_quality) VALUES (#{userId}, #{temperature}, #{heartRate}, #{bloodPressureHigh}, #{bloodPressureLow}, #{weight}, #{skinStatus}, #{sleepQuality})")
    void submitHealth(HealthRecord record);

    @Select("SELECT * FROM health_record WHERE user_id = #{userId} ORDER BY record_time DESC")
    List<HealthRecord> getRecords(@Param("userId") Integer userId);
}

package com.example.career_pilot.application.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.career_pilot.application.entity.ApplicationHistory;

@Mapper 
public interface ApplicationHistoryMapper extends BaseMapper<ApplicationHistory> {
}

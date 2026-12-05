package com.example.career_pilot.application.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.career_pilot.application.entity.JobApplication;

@Mapper 
public interface  JobApplicationMapper extends BaseMapper<JobApplication> {
}

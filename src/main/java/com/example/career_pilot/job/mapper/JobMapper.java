package com.example.career_pilot.job.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.career_pilot.job.entity.Job;

@Mapper 
public interface JobMapper extends BaseMapper<Job> {

}

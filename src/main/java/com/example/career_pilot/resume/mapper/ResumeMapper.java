package com.example.career_pilot.resume.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.career_pilot.resume.entity.Resume;

@Mapper 
public interface ResumeMapper extends BaseMapper<Resume> {

}

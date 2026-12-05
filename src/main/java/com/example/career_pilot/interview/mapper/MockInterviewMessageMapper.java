package com.example.career_pilot.interview.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.career_pilot.interview.entity.MockInterviewMessage;

@Mapper 
public interface  MockInterviewMessageMapper extends BaseMapper<MockInterviewMessage> {

}

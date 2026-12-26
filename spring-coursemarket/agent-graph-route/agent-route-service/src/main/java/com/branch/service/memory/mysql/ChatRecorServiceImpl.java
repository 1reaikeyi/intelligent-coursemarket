package com.branch.service.memory.mysql;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.branch.mapper.ChatRecordMapper;
import com.branch.model.entity.ChatRecord;
import org.springframework.stereotype.Service;

@Service
public class ChatRecorServiceImpl extends ServiceImpl<ChatRecordMapper, ChatRecord>implements ChatRecordService {
}

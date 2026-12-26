package com.branch.service.memory.mysql;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.branch.mapper.ChatRecordMapper;
import org.springframework.stereotype.Service;
import com.branch.model.entity.ChatRecord;

@Service
public class ChatRecorServiceImpl extends ServiceImpl<ChatRecordMapper, ChatRecord>implements ChatRecordService {
}

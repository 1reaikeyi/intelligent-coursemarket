package graph.service.memory.mysql;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import graph.mapper.ChatRecordMapper;
import graph.model.entity.ChatRecord;
import org.springframework.stereotype.Service;

@Service
public class ChatRecorServiceImpl extends ServiceImpl<ChatRecordMapper, ChatRecord>implements ChatRecordService {
}

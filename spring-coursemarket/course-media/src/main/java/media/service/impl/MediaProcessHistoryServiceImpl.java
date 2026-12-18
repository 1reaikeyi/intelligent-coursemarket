package media.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import media.mapper.MediaProcessHistoryMapper;
import media.mapper.MediaProcessMapper;
import media.model.entity.MediaProcessHistory;
import media.service.MediaProcessHistoryService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 媒资处理历史 服务实现类
 * </p>
 *
 * @author xy
 * @since 2026-12-17
 */
@Service
public class MediaProcessHistoryServiceImpl extends ServiceImpl<MediaProcessHistoryMapper,MediaProcessHistory>implements MediaProcessHistoryService {

}

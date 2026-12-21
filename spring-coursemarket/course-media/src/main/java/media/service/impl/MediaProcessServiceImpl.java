package media.service.impl;


import cn.hutool.core.bean.BeanUtil;
import media.mapper.MediaProcessMapper;
import media.model.entity.MediaProcess;
import media.model.entity.MediaProcessHistory;
import media.service.MediaProcessHistoryService;
import media.service.MediaProcessService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * <p>
 * 媒资处理任务 服务实现类
 * </p>
 *
 * @author xy
 * @since 2026-12-17
 */
@Service
public class MediaProcessServiceImpl extends ServiceImpl<MediaProcessMapper, MediaProcess> implements MediaProcessService {

    @Autowired
    private MediaProcessHistoryService mediaProcessHistoryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void successResult(String mediaId_Md5) {
        MediaProcess process = this.lambdaQuery()
                .eq(MediaProcess::getMediaId, mediaId_Md5)
                .eq(MediaProcess::getStatus, MediaProcessService.STATUS_UNPROCESSED)
                .one();
        process.setStatus(MediaProcessService.STATUS_SUCCESS);
        MediaProcessHistory history = BeanUtil.toBean(process, MediaProcessHistory.class);
        mediaProcessHistoryService.save(history);
        this.removeById(process.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void failedResult(String mediaId_Md5, String errorMsg) {
        MediaProcess process = this.lambdaQuery()
                .eq(MediaProcess::getMediaId, mediaId_Md5)
                .eq(MediaProcess::getStatus, MediaProcessService.STATUS_UNPROCESSED)
                .one();
        process.setStatus(MediaProcessService.STATUS_FAILED);
        process.setErrormsg(errorMsg);
        MediaProcessHistory history = BeanUtil.toBean(process, MediaProcessHistory.class);
        mediaProcessHistoryService.save(history);
        this.removeById(process.getId());
    }

}

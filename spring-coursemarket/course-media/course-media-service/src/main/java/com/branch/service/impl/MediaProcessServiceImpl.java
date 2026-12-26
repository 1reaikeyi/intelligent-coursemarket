package com.branch.service.impl;


import cn.hutool.core.bean.BeanUtil;
import com.branch.mapper.MediaProcessMapper;
import com.branch.model.entity.MediaProcess;
import com.branch.model.entity.MediaProcessHistory;
import com.branch.service.MediaProcessHistoryService;
import com.branch.service.MediaProcessService;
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
    public void successResult(String mediaId_Md5, String url) {
        this.archive(mediaId_Md5, MediaProcessService.STATUS_SUCCESS, url, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void failedResult(String mediaId_Md5, String errorMsg) {
        this.archive(mediaId_Md5, MediaProcessService.STATUS_FAILED, null, errorMsg);
    }

    /**
     * 归档上传结果：写历史表，再删除任务表中未完成的记录
     */
    private void archive(String mediaId_Md5, String status, String url, String errorMsg) {
        MediaProcess process = this.lambdaQuery()
                .eq(MediaProcess::getMediaId, mediaId_Md5)
                .eq(MediaProcess::getStatus, MediaProcessService.STATUS_UNPROCESSED)
                .last("limit 1")
                .one();
        if (process == null) {
            //任务记录缺失时也要留痕，避免上传结果无处可查
            process = new MediaProcess();
            process.setMediaId(mediaId_Md5);
            process.setCreateDate(LocalDateTime.now());
        }
        process.setStatus(status);
        process.setFinishDate(LocalDateTime.now());
        if (url != null) {
            process.setUrl(url);
        }
        if (errorMsg != null) {
            process.setErrormsg(errorMsg);
        }

        MediaProcessHistory history = BeanUtil.toBean(process, MediaProcessHistory.class);
        //历史表主键自增，不能沿用任务表主键
        history.setId(null);
        mediaProcessHistoryService.save(history);

        if (process.getId() != null) {
            this.removeById(process.getId());
        }
    }

}

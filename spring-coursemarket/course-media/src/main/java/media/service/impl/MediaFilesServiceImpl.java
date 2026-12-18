package media.service.impl;


import lombok.extern.slf4j.Slf4j;
import media.mapper.MediaFilesMapper;
import media.model.bo.UploadFileBO;

import media.model.vo.UploadFileVO;
import media.model.entity.MediaFiles;
import media.service.MediaFilesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import media.util.S3Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;

/**
 * <p>
 * 媒资信息 服务实现类
 * </p>
 *
 * @author xy
 * @since 2026-12-17
 */
@Service
@Slf4j
public class MediaFilesServiceImpl extends ServiceImpl<MediaFilesMapper, MediaFiles> implements MediaFilesService {

    @Autowired
    private S3Util s3Util;

    /**
     * 上传文件
     *
     * @return UploadFileVO
     */
    @Override
    public UploadFileVO uploadFile(Long companyId, UploadFileBO uploadFileBO) {
        try (InputStream inputStream = uploadFileBO.getFile().getInputStream()) {
            String url = s3Util.uploadFile(uploadFileBO.getObjectName(), inputStream, uploadFileBO.getFileSize(), uploadFileBO.getFileType());
            log.info("文件上传成功: {} -> {}", uploadFileBO.getFilename(), url);

        } catch (IOException e) {
            log.error("文件上传失败: {}", uploadFileBO.getFilename(), e);
            throw new RuntimeException("文件上传失败", e);
        }
    }
}

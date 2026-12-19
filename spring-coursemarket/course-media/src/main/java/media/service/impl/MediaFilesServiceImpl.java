package media.service.impl;


import cn.hutool.core.bean.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import media.mapper.MediaFilesMapper;
import media.model.bo.UploadFileBO;

import media.model.dto.MediaFilesDTO;
import media.model.vo.UploadFileVO;
import media.model.entity.MediaFiles;
import media.properties.S3Properties;
import media.service.MediaFilesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import media.util.S3Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import org.springframework.web.multipart.MultipartFile;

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
    @Autowired
    private S3Properties s3Properties;

    @Lazy
    @Autowired
    private MediaFilesService currentProxy;

    /**
     * 上传文件
     */
    @Override
    public UploadFileVO uploadFile(Long companyId, UploadFileBO uploadFileBO) {
        try (InputStream md5InputStream = uploadFileBO.getFile().getInputStream()) {
            String fileMd5 = DigestUtils.md5DigestAsHex(md5InputStream);
            if (Boolean.TRUE.equals(this.checkFile(fileMd5))) {
                MediaFiles mediaFiles = this.getById(fileMd5);
                return BeanUtil.toBean(mediaFiles, UploadFileVO.class);
            }

            String objectName = uploadFileBO.getObjectName();
            if (objectName == null || objectName.isBlank()) {
                objectName = fileMd5;
            }
            String url = this.uploadFileMinIO(uploadFileBO.getFile(), objectName);
            log.info("文件上传成功: {} -> {}", uploadFileBO.getFilename(), url);

            MediaFilesDTO mediaFilesDTO = BeanUtil.toBean(uploadFileBO, MediaFilesDTO.class);
            mediaFilesDTO.setId(fileMd5);
            mediaFilesDTO.setUrl(url);
            mediaFilesDTO.setBucket(s3Properties.getBucketName());
            return currentProxy.uploadFileDB(mediaFilesDTO);
        } catch (IOException e) {
            log.error("文件上传失败: {}", uploadFileBO.getFilename(), e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public UploadFileVO uploadFileDB(MediaFilesDTO mediaFilesDTO) {
        MediaFiles mediaFiles = BeanUtil.toBean(mediaFilesDTO, MediaFiles.class);
        this.save(mediaFiles);
        UploadFileVO uploadFileVO = BeanUtil.toBean(mediaFilesDTO, UploadFileVO.class);
        return uploadFileVO;
    }

    /**
     * 将文件上传到 MinIO
     */
    @Override
    public String uploadFileMinIO(MultipartFile file, String objectName) throws IOException {
        try (InputStream inputStream = file.getInputStream()) {
            return s3Util.uploadFile(objectName, inputStream, file.getSize(), file.getContentType());
        }
    }

    /**
     * 根据文件 MD5 检查数据库是否已有文件记录
     */
    @Override
    public Boolean checkFile(String fileMd5) {
        return this.getById(fileMd5) != null;
    }

    /**
     * @param fileMd5
     * @param chunkIndex
     * @description 检查分块是否存在
     */
    @Override
    public Boolean checkChunk(String fileMd5, int chunkIndex) {
        return null;
    }

    /**
     * @param fileMd5
     * @param chunk
     * @param localChunkFilePath
     * @description 上传分块
     */
    @Override
    public Boolean uploadChunk(String fileMd5, int chunk, String localChunkFilePath) {
        return null;
    }

    /**
     * @param companyId
     * @param fileMd5
     * @param chunkTotal
     * @param uploadFileBO
     * @description 合并分块
     */
    @Override
    public Boolean mergechunks(Long companyId, String fileMd5, int chunkTotal, UploadFileBO uploadFileBO) {
        return null;
    }

    /**
     * 从minio下载文件
     *
     * @param bucket
     * @param objectName
     */
    @Override
    public void downloadFileFromMinIO(String bucket, String objectName) {

    }

}

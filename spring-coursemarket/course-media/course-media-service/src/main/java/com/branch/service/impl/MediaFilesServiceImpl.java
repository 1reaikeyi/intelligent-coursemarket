package com.branch.service.impl;


import cn.hutool.core.bean.BeanUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import com.branch.mapper.MediaFilesMapper;
import com.branch.bo.UploadFileBO;

import com.branch.model.dto.MediaFilesDTO;
import com.branch.model.vo.ChunkPartVO;
import com.branch.model.vo.UploadFileVO;
import com.branch.model.entity.MediaFiles;
import com.branch.model.entity.MediaProcess;
import com.branch.properties.S3Properties;
import com.branch.service.MediaFilesService;
import com.branch.service.MediaProcessService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.branch.util.S3Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import org.springframework.util.StreamUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.Part;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class MediaFilesServiceImpl extends ServiceImpl<MediaFilesMapper, MediaFiles> implements MediaFilesService {

    /**
     * MinIO 要求除最后一个分片外，其余分片不能小于 5MiB
     */
    private static final long MINIO_PART_SIZE = 5 * 1024 * 1024;

    @Autowired
    private S3Util s3Util;
    @Autowired
    private S3Properties s3Properties;
    @Autowired
    private MediaProcessService mediaProcessService;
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
            String objectName = fileMd5;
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
        mediaFilesDTO.setCreateDate(LocalDateTime.now());
        mediaFilesDTO.setChangeDate(LocalDateTime.now());
        //数据库有记录但 MinIO 文件丢失时会走重新上传，用 saveOrUpdate 避免主键冲突
        this.saveOrUpdate(mediaFiles);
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
     * 根据文件id 检查文件是否已存在，数据库记录和 MinIO 对象同时存在才算已上传
     */
    @Override
    public Boolean checkFile(String mediaId_Md5) {
        MediaFiles mediaFiles = this.getById(mediaId_Md5);
        if (mediaFiles == null) {
            return false;
        }
        return s3Util.existFile(buildObjectName(mediaId_Md5));
    }

    /**
     * 对象名：md5 首字符作为目录，md5 作为文件名
     */
    private String buildObjectName(String mediaId_Md5) {
        if (mediaId_Md5 == null || mediaId_Md5.isEmpty()) {
            throw new IllegalArgumentException("文件id 不能为空");
        }
        return mediaId_Md5.substring(0, 1).toLowerCase() + "/" + mediaId_Md5;
    }
    /**
     * 从minio下载文件
     * @param objectName
     */
    @Override
    public void downloadFileFromMinIO(String objectName, HttpServletResponse response) {
        //桶名由 S3Util 内部从配置读取，key 只传对象名，不能再拼 bucket 前缀
        try (ResponseInputStream<GetObjectResponse> inputStream = s3Util.getObject(objectName)) {
            String contentType = inputStream.response().contentType();
            response.setContentType(contentType == null ? "application/octet-stream" : contentType);
            String encodedFileName = URLEncoder.encode(objectName, StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment;filename=" + encodedFileName);
            StreamUtils.copy(inputStream, response.getOutputStream());
            response.flushBuffer();
            log.info("文件下载成功: {}", objectName);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 分片上传，返回 uploadId；数据库和 MinIO 都已有该文件时返回 null 表示秒传
     */
    @Override
    public String chunkUpload(String fileId_Md5, String fileType) {
        if (Boolean.TRUE.equals(this.checkFile(fileId_Md5))) {
            return null;
        }
        String objectName = buildObjectName(fileId_Md5);
        //任务表已有未完成的上传时复用其 uploadId，前端刷新页面后仍可续传
        MediaProcess process = mediaProcessService.lambdaQuery()
                .eq(MediaProcess::getMediaId, fileId_Md5)
                .eq(MediaProcess::getStatus, MediaProcessService.STATUS_UNPROCESSED)
                .last("limit 1")
                .one();
        String uploadId = process == null ? null : process.getUploadId();
        if (uploadId == null) {
            uploadId = s3Util.createMultipartUpload(objectName, fileType);
        }
        //任务表记录本次会话的 uploadId，断点续传时直接按 media_id 查回
        this.saveOrUpdateMediaProcess(fileId_Md5, uploadId);
        log.info("分片上传: objectName={}, uploadId={}", objectName, uploadId);
        return uploadId;
    }
    /**
     * 在任务表记录一次分片上传，media_id 关联 MediaFiles.id（md5）；已有上传中的记录则刷新 uploadId 和时间
     */
    private void saveOrUpdateMediaProcess(String mediaId_Md5, String uploadId) {
        MediaProcess process = mediaProcessService.lambdaQuery()
                .eq(MediaProcess::getMediaId, mediaId_Md5)
                .eq(MediaProcess::getStatus, MediaProcessService.STATUS_UNPROCESSED)
                .last("limit 1")
                .one();
        if (process == null) {
            process = new MediaProcess();
            process.setMediaId(mediaId_Md5);
            process.setBucket(s3Properties.getBucketName());
            process.setUploadId(uploadId);
            process.setStatus(MediaProcessService.STATUS_UNPROCESSED);
            process.setCreateDate(LocalDateTime.now());
            mediaProcessService.save(process);
            return;
        }
        process.setUploadId(uploadId);
        process.setCreateDate(LocalDateTime.now());
        mediaProcessService.updateById(process);
    }
    /**
     * 查询已上传的分片，前端据此跳过已传分片实现断点续传
     */
    @Override
    public List<ChunkPartVO> listUploadedChunks(String mediaId_Md5) {
        MediaProcess mediaProcess = mediaProcessService.lambdaQuery()
                .eq(MediaProcess::getMediaId, mediaId_Md5)
                .eq(MediaProcess::getStatus, MediaProcessService.STATUS_UNPROCESSED)
                .last("limit 1")
                .one();
        if (mediaProcess == null || mediaProcess.getUploadId() == null) {
            throw new IllegalStateException("没有进行中的分片上传任务: " + mediaId_Md5);
        }
        String uploadId = mediaProcess.getUploadId();
        return s3Util.listParts(buildObjectName(mediaId_Md5), uploadId).stream()
                .map(part -> {
                    ChunkPartVO chunkPartVO = new ChunkPartVO();
                    chunkPartVO.setPartNumber(part.partNumber());
                    chunkPartVO.setEtag(part.eTag());
                    chunkPartVO.setSize(part.size());
                    return chunkPartVO;
                })
                .toList();
    }

    /**
     * 合并分片
     */
    @Override
    public UploadFileVO mergeChunks(Long companyId, String mediaId_Md5, String uploadId, int chunkTotal, UploadFileBO uploadFileBO) {
        String objectName = buildObjectName(mediaId_Md5);
        try {
            try {
                List<Part> parts = s3Util.listParts(objectName, uploadId);
                if (parts.size() != chunkTotal) {
                    throw new IllegalStateException("分片数量不一致, 期望 " + chunkTotal + " 片, 实际 " + parts.size() + " 片");
                }
                s3Util.mergeMultipartUpload(objectName, uploadId, parts);
            } catch (RuntimeException e) {
                //合并失败时清理分片，避免占用存储
                s3Util.abortMultipartUpload(objectName, uploadId);
                throw e;
            }

            HeadObjectResponse objectInfo = s3Util.headObject(objectName);
            if (objectInfo == null) {
                throw new IllegalStateException("合并后的文件不存在: " + objectName);
            }
            long fileSize = objectInfo.contentLength();
            if (uploadFileBO.getFileSize() != null && uploadFileBO.getFileSize() != fileSize) {
                s3Util.deleteObject(objectName);
                throw new IllegalStateException("合并后文件大小不一致, 期望 " + uploadFileBO.getFileSize()
                        + " 字节, 实际 " + fileSize + " 字节");
            }
            log.info("分片合并完成: objectName={}, 实际大小={} 字节", objectName, fileSize);

            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(s3Properties.getEndpoint().replaceAll("/+$", ""))
                    .append("/")
                    .append(s3Properties.getBucketName())
                    .append("/")
                    .append(objectName);

            MediaFilesDTO mediaFilesDTO = BeanUtil.toBean(uploadFileBO, MediaFilesDTO.class);
            mediaFilesDTO.setId(mediaId_Md5);
            mediaFilesDTO.setUrl(stringBuilder.toString());
            mediaFilesDTO.setBucket(s3Properties.getBucketName());
            mediaFilesDTO.setFileSize(fileSize);
            UploadFileVO uploadFileVO = currentProxy.uploadFileDB(mediaFilesDTO);
            //上传完结，任务表记录归档到历史表
            mediaProcessService.successResult(mediaId_Md5, mediaFilesDTO.getUrl());
            return uploadFileVO;
        } catch (RuntimeException e) {
            mediaProcessService.failedResult(mediaId_Md5,e.getMessage());
            throw e;
        }
    }

    /**
     * 取消分片上传，清理已上传的分片
     */
    @Override
    public void abortChunkUpload(String mediaId_Md5, String uploadId) {
        s3Util.abortMultipartUpload(buildObjectName(mediaId_Md5), uploadId);
        mediaProcessService.failedResult(mediaId_Md5, "上传已取消");
        log.info("已取消分片上传: mediaId_Md5={}, uploadId={}", mediaId_Md5, uploadId);
    }

}

package com.branch.service;

import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import com.branch.bo.UploadFileBO;

import com.branch.model.dto.MediaFilesDTO;
import com.branch.model.vo.ChunkPartVO;
import com.branch.model.vo.UploadFileVO;
import com.branch.model.entity.MediaFiles;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 媒资信息 服务类
 * </p>
 *
 * @author xy
 * @since 2026-12-17
 */
public interface MediaFilesService extends IService<MediaFiles> {

    /**
     * 上传文件
     */
    UploadFileVO uploadFile(Long companyId, UploadFileBO uploadFileBO);
    /**
     * 从minio下载文件
     */
    void downloadFileFromMinIO(String objectName, HttpServletResponse response);
    /**
     * 根据文件id 检查数据库是否已有文件记录
     */
    Boolean checkFile(String mediaId_Md5);

    /**
     * 将文件上传到 MinIO，成功后返回访问地址
     */
    String uploadFileMinIO(MultipartFile file, String objectName) throws IOException;

    /**
     * 保存文件记录
     */
    UploadFileVO uploadFileDB(MediaFilesDTO mediaFilesDTO);

    /**
     * 分片上传，返回 uploadId；文件已存在（秒传）时返回 null
     *
     * @param fileMd5  文件 md5，同时作为 MinIO 中的 objectName
     * @param fileType 文件类型，写入对象的 content-type
     */
    String chunkUpload(String fileMd5, String fileType);

    /**
     * 查询某次上传已成功上传的分片，用于断点续传
     */
    List<ChunkPartVO> listUploadedChunks(String fileMd5);

    /**
     * 合并分片并入库
     *
     * @param chunkTotal 分片总数，用于校验分片是否齐全
     */
    UploadFileVO mergeChunks(Long companyId, String fileMd5, String uploadId, int chunkTotal, UploadFileBO uploadFileBO);

    /**
     * 取消分片上传，清理已上传的分片
     */
    void abortChunkUpload(String fileMd5, String uploadId);


}

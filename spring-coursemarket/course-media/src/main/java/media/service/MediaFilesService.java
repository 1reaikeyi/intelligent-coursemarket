package media.service;

import com.baomidou.mybatisplus.extension.service.IService;
import media.model.bo.UploadFileBO;

import media.model.dto.MediaFilesDTO;
import media.model.vo.UploadFileVO;
import media.model.entity.MediaFiles;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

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
     * 根据文件 MD5 检查数据库是否已有文件记录
     */
    Boolean checkFile(String fileMd5);

    /**
     * 将文件上传到 MinIO，成功后返回访问地址
     */
    String uploadFileMinIO(MultipartFile file, String objectName) throws IOException;

    /**
     * 保存文件记录
     */
    UploadFileVO uploadFileDB(MediaFilesDTO mediaFilesDTO);

    /**
     * 检查分块是否存在
     */
    Boolean checkChunk(String fileMd5, int chunkIndex);

    /**
     * 上传分块
     */
    Boolean uploadChunk(String fileMd5,int chunk,String localChunkFilePath);


    /**
     * 合并分块
     */
    Boolean mergechunks(Long companyId,String fileMd5,int chunkTotal,UploadFileBO uploadFileBO);

    /**
     * 从minio下载文件
     */
    void downloadFileFromMinIO(String bucket, String objectName);
}

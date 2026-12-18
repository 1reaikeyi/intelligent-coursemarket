package media.service;

import com.baomidou.mybatisplus.extension.service.IService;
import media.model.bo.UploadFileBO;

import media.model.vo.UploadFileVO;
import media.model.entity.MediaFiles;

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
    public UploadFileVO uploadFile(Long companyId, UploadFileBO uploadFileBO);
//
//    public MediaFiles addMediaFilesToDb(Long companyId,String fileMd5,UploadFileParamsDto uploadFileParamsDto,String bucket,String objectName);
//
//    /**
//     * 将文件上传到minio
//     * @param localFilePath 文件本地路径
//     * @param mimeType 媒体类型
//     * @param bucket 桶
//     * @param objectName 对象名
//     * @return
//     */
//    public boolean addMediaFilesToMinIO(String localFilePath,String mimeType,String bucket, String objectName);
//
//    /**
//     * @description 检查文件是否存在
//     * @param fileMd5 文件的md5
//     * @return com.xuecheng.base.model.RestResponse<java.lang.Boolean> false不存在，true存在
//     * @author Mr.M
//     * @date 2022/9/13 15:38
//     */
//    public RestResponse<Boolean> checkFile(String fileMd5);
//
//    /**
//     * @description 检查分块是否存在
//     * @param fileMd5  文件的md5
//     * @param chunkIndex  分块序号
//     * @return com.xuecheng.base.model.RestResponse<java.lang.Boolean> false不存在，true存在
//     * @author Mr.M
//     * @date 2022/9/13 15:39
//     */
//    public RestResponse<Boolean> checkChunk(String fileMd5, int chunkIndex);
//
//    /**
//     * @description 上传分块
//     * @param fileMd5  文件md5
//     * @param chunk  分块序号
//     * @param localChunkFilePath  分块文件本地路径
//     * @return com.xuecheng.base.model.RestResponse
//     * @author Mr.M
//     * @date 2022/9/13 15:50
//     */
//    public RestResponse uploadChunk(String fileMd5,int chunk,String localChunkFilePath);
//
//
//    /**
//     * @description 合并分块
//     * @param companyId  机构id
//     * @param fileMd5  文件md5
//     * @param chunkTotal 分块总和
//     * @param uploadFileParamsDto 文件信息
//     * @return com.xuecheng.base.model.RestResponse
//     * @author Mr.M
//     * @date 2022/9/13 15:56
//     */
//    public RestResponse mergechunks(Long companyId,String fileMd5,int chunkTotal,UploadFileParamsDto uploadFileParamsDto);
//
//    /**
//     * 从minio下载文件
//     * @param bucket 桶
//     * @param objectName 对象名称
//     * @return 下载后的文件
//     */
//    public File downloadFileFromMinIO(String bucket, String objectName);
}

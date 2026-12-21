package media.api;


import com.branch.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import media.model.bo.UploadFileBO;
import media.model.vo.ChunkPartVO;
import media.model.vo.UploadFileVO;
import media.service.MediaFilesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Tag(name = "大文件上传接口", description = "大文件上传接口")
@RestController
@RequestMapping("/big")
public class BigFilesController {

    private static final Long COMPANY_ID = 1232141425L;

    @Autowired
    private MediaFilesService mediaFilesService;

    @Operation(summary = "文件上传前检查文件，已存在则可秒传")
    @PostMapping("/upload/checkfile")
    public Result<Boolean> checkfile(@RequestParam("fileMd5") String fileMd5) {
        return Result.success(mediaFilesService.checkFile(fileMd5));
    }

    @Operation(summary = "分片上传，返回 uploadId；返回 null 表示可秒传")
    @PostMapping("/upload/chunkfile")
    public Result<String> init(@RequestParam("fileMd5") String fileMd5,
                               @RequestParam(value = "fileType", required = false) String fileType) {
        return Result.success(mediaFilesService.chunkUpload(fileMd5, fileType));
    }

    @Operation(summary = "查询已上传的分片，用于断点续传")
    @GetMapping("/upload/checkchunk")
    public Result<List<ChunkPartVO>> checkchunk(@RequestParam("fileMd5") String fileMd5) {
        return Result.success(mediaFilesService.listUploadedChunks(fileMd5));
    }

    @Operation(summary = "合并分片")
    @PostMapping("/upload/mergechunks")
    public Result<UploadFileVO> mergechunks(@RequestParam("fileMd5") String fileMd5,
                                            @RequestParam("uploadId") String uploadId,
                                            @RequestParam("fileName") String fileName,
                                            @RequestParam("chunkTotal") int chunkTotal,
                                            @RequestParam(value = "fileSize", required = false) Long fileSize,
                                            @RequestParam(value = "fileType", required = false) String fileType,
                                            @RequestParam(value = "tags", required = false) String tags) {
        UploadFileBO uploadFileBO = new UploadFileBO();
        uploadFileBO.setFilename(fileName);
        uploadFileBO.setFileSize(fileSize);
        uploadFileBO.setFileType(fileType);
        uploadFileBO.setTags(tags);
        uploadFileBO.setUsername("admin");
        return Result.success(mediaFilesService.mergeChunks(COMPANY_ID, fileMd5, uploadId, chunkTotal, uploadFileBO));
    }

    @Operation(summary = "取消分片上传")
    @PostMapping("/upload/abort")
    public Result cancel(@RequestParam("fileMd5") String fileMd5,
                         @RequestParam("uploadId") String uploadId) {
        mediaFilesService.abortChunkUpload(fileMd5, uploadId);
        return Result.success();
    }

}

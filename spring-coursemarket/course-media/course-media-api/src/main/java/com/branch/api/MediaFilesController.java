package com.branch.api;

import com.branch.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import com.branch.bo.UploadFileBO;
import com.branch.model.vo.UploadFileVO;
import com.branch.service.MediaFilesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * <p>
 * 媒资信息 前端控制器
 * </p>
 *
 * @author xy
 * @since 2026-12-17
 */
@RestController
@Tag(name = "文件管理", description = "文件上传、下载、查询等操作")
public class MediaFilesController {

    @Autowired
    private MediaFilesService mediaFileService;

    @Operation(summary = "上传图片", description = "传入用户信息保存，返回上传结果")
    @PostMapping(value = "/upload/courseFile",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<UploadFileVO> upload(@RequestParam("file") MultipartFile file) throws IOException {
        //准备上传文件的信息
        var uploadFileBO = new UploadFileBO();
        uploadFileBO.setFile(file);
        //原始文件名称
        uploadFileBO.setFilename(file.getOriginalFilename());
        //文件大小
        uploadFileBO.setFileSize(file.getSize());
        //文件类型
        uploadFileBO.setFileType(file.getContentType());
        //标签
        uploadFileBO.setTags("course");
        //上传人
        uploadFileBO.setUsername("admin");
        //存储名称
        uploadFileBO.setObjectName(UUID.randomUUID().toString());

        Long companyId = 1232141425L;
        //调用service上传图片
        UploadFileVO uploadFileVO = mediaFileService.uploadFile(companyId,uploadFileBO);
        return Result.success(uploadFileVO);
    }
    @Operation(summary = "下载图片", description = "下载图片")
    @GetMapping(value = "/download/courseFile",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result download(@RequestParam("objectName") String objectName, HttpServletResponse response){
        //调用service下载图片
       mediaFileService.downloadFileFromMinIO(objectName,response);
        return Result.success();
    }
}

package com.branch.api;

import com.branch.result.Result;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.branch.service.MediaFilesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Tag(name= "媒资文件管理接口", description = "媒资文件管理接口")
@RestController
public class MediaOpenController {

    @Autowired
    private MediaFilesService mediaFilesService;

    @Operation(summary = "预览文件")
    @GetMapping("/preview/{mediaId}")
    public Result getPlayUrlByMediaId(@PathVariable String mediaId) {
//        //查询媒资文件信息
//        MediaFiles mediaFiles = mediaFileService.getFileById(mediaId);
//
//        if (mediaFiles == null) {
//            return RestResponse.validfail("找不到视频");
//        }
//        //取出视频播放地址
//        String url = mediaFiles.getUrl();
//        if (StringUtils.isEmpty(url)) {
//            return RestResponse.validfail("该视频正在处理中");
//        }
//        return RestResponse.success(mediaFiles.getUrl());
        return Result.success();
    }


}

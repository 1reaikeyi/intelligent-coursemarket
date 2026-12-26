package com.branch.api;

import com.branch.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.branch.service.MediaProcessHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 媒资处理历史 前端控制器
 * </p>
 *
 * @author xy
 * @since 2026-12-17
 */
@RestController
@RequestMapping("/process/history")
@Tag(name = "上传任务")
public class MediaProcessHistoryController {
    @Autowired
    private MediaProcessHistoryService mediaProcessHistoryService;

    @Operation(summary = "查询所有任务")
    @GetMapping
    public Result processHistory() {
        return Result.success(mediaProcessHistoryService.list());
    }
}

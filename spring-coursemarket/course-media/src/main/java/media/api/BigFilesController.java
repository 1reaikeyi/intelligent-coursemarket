package media.api;


import com.branch.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import media.model.bo.UploadFileBO;
import media.service.MediaFilesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@Tag(name = "大文件上传接口", description = "大文件上传接口")
@RestController
public class BigFilesController {

    @Autowired
    private MediaFilesService mediaFilesService;

    @Operation(summary = "分块文件上传前的检测")
    @PostMapping("/check/chunk")
    public Result checkchunk(@RequestParam("fileMd5") String fileMd5, @RequestParam("chunk") int chunk) throws Exception {
        mediaFilesService.checkChunk(fileMd5,chunk);
        return Result.success();
    }

    @Operation(summary = "上传分块文件")
    @PostMapping("/upload/chunk")
    public Result uploadchunk(@RequestParam("file") MultipartFile file, @RequestParam("fileMd5") String fileMd5,
                                    @RequestParam("chunk") int chunk) throws Exception {

        return Result.success();
    }

    @Operation(summary = "合并文件")
    @PostMapping("/upload/merge")
    public Result mergechunk(@RequestParam("fileMd5") String fileMd5,
                                    @RequestParam("fileName") String fileName,
                                    @RequestParam("chunkTotal") int chunkTotal) throws Exception {
        Long companyId = 1232141425L;
        //文件信息对象
        UploadFileBO uploadFileBO = new UploadFileBO();
        mediaFilesService.mergechunks(1232141425L, fileMd5, chunkTotal, uploadFileBO);
        return Result.success();
    }


}

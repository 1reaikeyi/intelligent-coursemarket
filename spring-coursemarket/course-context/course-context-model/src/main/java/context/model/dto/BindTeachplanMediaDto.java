package context.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(name = "BindTeachplanMediaDto", description = "教学计划-媒资绑定提交数据")
public class BindTeachplanMediaDto {

    @Schema(description = "媒资文件id", requiredMode = Schema.RequiredMode.REQUIRED)
    private String mediaId;

    @Schema(description = "媒资文件名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fileName;

    @Schema(description = "课程计划标识", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long teachplanId;
}

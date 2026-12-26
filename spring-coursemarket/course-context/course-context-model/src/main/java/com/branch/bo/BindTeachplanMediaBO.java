package com.branch.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(name = "BindTeachplanMediaBO", description = "教学计划-媒资绑定提交数据（对应 Teachplan 课程计划、TeachplanMedia 课程计划媒资信息）")
public class BindTeachplanMediaBO {

    @Schema(description = "媒资文件id", requiredMode = Schema.RequiredMode.REQUIRED)
    private String mediaId;

    @Schema(description = "媒资文件名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fileName;

    @Schema(description = "课程计划标识", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long teachplanId;
}

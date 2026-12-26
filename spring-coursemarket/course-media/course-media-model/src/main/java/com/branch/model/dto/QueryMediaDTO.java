package com.branch.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "QueryMedia")
public class QueryMediaDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "媒资文件名称")
    private String filename;
    @Schema(description = "媒资类型")
    private String fileType;
    @Schema(description = "审核状态")
    private String auditStatus;
}

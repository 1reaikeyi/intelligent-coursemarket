package com.branch.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "课程计划媒资信息视图")
public class TeachplanMediaVO {

    /**
     * 主键
     */
    @Schema(description = "主键")
    private Long id;

    /**
     * 媒资文件id
     */
    @Schema(description = "媒资文件id")
    private String mediaId;

    /**
     * 课程计划标识
     */
    @Schema(description = "课程计划标识")
    private Long teachplanId;

    /**
     * 课程标识
     */
    @Schema(description = "课程标识")
    private Long courseId;

    /**
     * 媒资文件原始名称
     */
    @Schema(description = "媒资文件原始名称")
    private String mediaFilename;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createDate;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createPeople;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String changePeople;
}

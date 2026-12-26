package com.branch.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "课程计划信息视图")
public class TeachplanVO {

    /**
     * 主键
     */
    @Schema(description = "主键")
    private Long id;

    /**
     * 课程计划名称
     */
    @Schema(description = "课程计划名称")
    private String pname;

    /**
     * 课程计划父级Id
     */
    @Schema(description = "课程计划父级Id")
    private Long parentid;

    /**
     * 层级
     */
    @Schema(description = "层级，分为1、2、3级")
    private Short grade;

    /**
     * 课程类型
     */
    @Schema(description = "课程类型：1视频、2文档")
    private String mediaType;

    /**
     * 开始直播时间
     */
    @Schema(description = "开始直播时间")
    private LocalDateTime startTime;

    /**
     * 直播结束时间
     */
    @Schema(description = "直播结束时间")
    private LocalDateTime endTime;

    /**
     * 章节及课程时介绍
     */
    @Schema(description = "章节及课程时介绍")
    private String description;

    /**
     * 时长
     */
    @Schema(description = "时长，单位时:分:秒")
    private String timelength;

    /**
     * 排序字段
     */
    @Schema(description = "排序字段")
    private Integer orderby;

    /**
     * 课程标识
     */
    @Schema(description = "课程标识")
    private Long courseId;

    /**
     * 课程发布标识
     */
    @Schema(description = "课程发布标识")
    private Long coursePubId;

    /**
     * 状态
     */
    @Schema(description = "状态（1正常、0删除）")
    private Integer status;

    /**
     * 是否支持试学或预览
     */
    @Schema(description = "是否支持试学或预览（试看）")
    private String isPreview;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createDate;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    private LocalDateTime changeDate;
}

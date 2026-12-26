package com.branch.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "课程教师信息")
public class CourseTeacherDTO {

    /**
     * 主键
     */
    @Schema(description = "主键")
    private Long id;

    /**
     * 课程标识
     */
    @Schema(description = "课程标识")
    private Long courseId;

    /**
     * 教师姓名
     */
    @Schema(description = "教师姓名")
    private String teacherName;

    /**
     * 教师职位
     */
    @Schema(description = "教师职位")
    private String position;

    /**
     * 教师简介
     */
    @Schema(description = "教师简介")
    private String introduction;

    /**
     * 照片
     */
    @Schema(description = "照片")
    private String photograph;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createDate;
}

package com.branch.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "课程分类信息")
public class CourseCategoryDTO {

    /**
     * 主键
     */
    @Schema(description = "主键")
    private String id;

    /**
     * 分类名称
     */
    @Schema(description = "分类名称")
    private String name;

    /**
     * 分类标签
     */
    @Schema(description = "分类标签，默认和名称一样")
    private String label;

    /**
     * 父结点id
     */
    @Schema(description = "父结点id，第一级分类的父节点为0")
    private String parentid;

    /**
     * 是否显示
     */
    @Schema(description = "是否显示")
    private Short isShow;

    /**
     * 排序字段
     */
    @Schema(description = "排序字段")
    private Integer orderby;

    /**
     * 是否叶子节点
     */
    @Schema(description = "是否叶子节点")
    private Short isLeaf;
}

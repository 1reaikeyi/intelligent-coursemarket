package com.branch.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;


@Data
@Schema(description = "课程预览信息（对应 CourseBase 课程基础信息、CourseMarket 课程营销信息、Teachplan 课程计划、TeachplanMedia 课程计划媒资信息）")
public class CoursePreviewBO {

    /**
     * 课程基本信息，营销信息
     */
    @Schema(description = "课程基本信息，营销信息（对应 CourseBase、CourseMarket）")
    private CourseBaseInfoBO courseBase;

    /**
     * 课程计划信息
     */
    @Schema(description = "课程计划信息（对应 Teachplan、TeachplanMedia）")
    private List<TeachplanBO> teachplans;
}

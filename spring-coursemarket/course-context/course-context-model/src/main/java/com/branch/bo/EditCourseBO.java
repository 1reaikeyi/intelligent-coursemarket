package com.branch.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "修改课程信息（对应 CourseBase 课程基础信息、CourseMarket 课程营销信息）")
public class EditCourseBO extends AddCourseBO {

    @Schema(description = "课程id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;
}

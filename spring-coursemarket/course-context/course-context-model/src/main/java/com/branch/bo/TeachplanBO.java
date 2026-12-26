package com.branch.bo;

import com.branch.model.entity.Teachplan;
import com.branch.model.entity.TeachplanMedia;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "课程计划信息（对应 Teachplan 课程计划、TeachplanMedia 课程计划媒资信息）")
public class TeachplanBO extends Teachplan {

    /**
     * 与媒资管理的信息
     */
    @Schema(description = "与媒资管理的信息")
    private TeachplanMedia teachplanMedia;

    /**
     * 小章节list
     */
    @Schema(description = "小章节列表")
    private List<TeachplanBO> teachPlanTreeNodes;
}

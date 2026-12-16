package context.model.dto;

import context.model.entity.Teachplan;
import context.model.entity.TeachplanMedia;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "课程计划信息")
public class TeachplanDto extends Teachplan {

    /**
     * 与媒资管理的信息
     */
    @Schema(description = "与媒资管理的信息")
    private TeachplanMedia teachplanMedia;

    /**
     * 小章节list
     */
    @Schema(description = "小章节列表")
    private List<TeachplanDto> teachPlanTreeNodes;
}

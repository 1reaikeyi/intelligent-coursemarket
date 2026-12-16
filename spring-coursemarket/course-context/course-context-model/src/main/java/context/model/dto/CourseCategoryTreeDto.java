package context.model.dto;

import context.model.entity.CourseCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


@Data
@Schema(description = "课程分类树形结构")
public class CourseCategoryTreeDto extends CourseCategory implements Serializable {

    /**
     * 子节点
     */
    @Schema(description = "子节点")
    private List<CourseCategoryTreeDto> childrenTreeNodes;
}

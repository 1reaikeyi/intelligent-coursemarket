package context.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "修改课程信息")
public class EditCourseDto extends AddCourseDto {

    @Schema(description = "课程id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;
}

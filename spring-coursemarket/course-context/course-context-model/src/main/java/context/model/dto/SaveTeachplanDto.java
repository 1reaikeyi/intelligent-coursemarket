package context.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "课程计划保存信息")
public class SaveTeachplanDto {

    /**
     * 教学计划id
     */
    @Schema(description = "教学计划id（为空表示新增，不为空表示修改）")
    private Long id;

    /**
     * 课程计划名称
     */
    @Schema(description = "课程计划名称")
    private String pname;

    /**
     * 课程计划父级Id
     */
    @Schema(description = "课程计划父级id")
    private Long parentid;

    /**
     * 层级，分为1、2、3级
     */
    @Schema(description = "层级，分为1、2、3级")
    private Integer grade;

    /**
     * 课程类型:1视频、2文档
     */
    @Schema(description = "课程类型：1视频、2文档")
    private String mediaType;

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
     * 是否支持试学或预览（试看）
     */
    @Schema(description = "是否支持试学或预览（试看）")
    private String isPreview;
}

package context.model.dto;

import com.branch.exception.ValidationGroups;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
@Schema(name = "AddCourseDto", description = "新增课程基本信息")
public class AddCourseDto {

    @Schema(description = "课程名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "新增课程名称不能为空", groups = {ValidationGroups.Insert.class})
    @NotEmpty(message = "修改课程名称不能为空", groups = {ValidationGroups.Update.class})
    private String name;

    @Schema(description = "适用人群", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "适用人群不能为空")
    @Size(message = "适用人群内容过少", min = 10)
    private String users;

    @Schema(description = "课程标签")
    private String tags;

    @Schema(description = "大分类", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "课程分类不能为空")
    private String mt;

    @Schema(description = "小分类", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "课程分类不能为空")
    private String st;

    @Schema(description = "课程等级", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "课程等级不能为空")
    private String grade;

    @Schema(description = "教学模式（普通，录播，直播等）")
    private String teachmode;

    @Schema(description = "课程介绍")
    @Size(message = "课程描述内容过少", min = 10)
    private String description;

    @Schema(description = "课程图片")
    private String pic;

    @Schema(description = "收费规则，对应数据字典", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "收费规则不能为空")
    private String charge;

    @Schema(description = "价格")
    private Float price;

    @Schema(description = "原价")
    private Float originalPrice;

    @Schema(description = "咨询qq")
    private String qq;

    @Schema(description = "微信")
    private String wechat;

    @Schema(description = "电话")
    private String phone;

    @Schema(description = "有效期天数")
    private Integer validDays;
}

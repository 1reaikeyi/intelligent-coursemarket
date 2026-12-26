package com.branch.bo;

import com.branch.model.entity.CourseBase;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "课程基本信息（对应 CourseBase 课程基础信息、CourseMarket 课程营销信息）")
public class CourseBaseInfoBO extends CourseBase {

    /**
     * 收费规则，对应数据字典
     */
    @Schema(description = "收费规则，对应数据字典")
    private String charge;

    /**
     * 价格
     */
    @Schema(description = "价格")
    private Float price;

    /**
     * 原价
     */
    @Schema(description = "原价")
    private Float originalPrice;

    /**
     * 咨询qq
     */
    @Schema(description = "咨询qq")
    private String qq;

    /**
     * 微信
     */
    @Schema(description = "微信")
    private String wechat;

    /**
     * 电话
     */
    @Schema(description = "电话")
    private String phone;

    /**
     * 有效期天数
     */
    @Schema(description = "有效期天数")
    private Integer validDays;

    /**
     * 大分类名称
     */
    @Schema(description = "大分类名称")
    private String mtName;

    /**
     * 小分类名称
     */
    @Schema(description = "小分类名称")
    private String stName;
}

package com.branch.model;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class CheckCodeParam {

    /**
     * 验证码类型:number（数字）、pic（图片）
     */
    @NotNull(message = "type not empty")
    private String checkcodeType;

}

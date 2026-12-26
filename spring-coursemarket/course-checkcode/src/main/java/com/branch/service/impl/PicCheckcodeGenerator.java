package com.branch.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import com.branch.constant.CheckcodeConstant;
import com.branch.service.CheckCodeGenerator;
import org.springframework.stereotype.Component;

/**
 * 图片验证码生成器
 */
@Component
public class PicCheckcodeGenerator implements CheckCodeGenerator {

    @Override
    public String type() {
        return CheckcodeConstant.TYPE_PIC;
    }

    @Override
    public Content generate() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(
                CheckcodeConstant.PIC_WIDTH,
                CheckcodeConstant.PIC_HEIGHT,
                CheckcodeConstant.CODE_LENGTH,
                CheckcodeConstant.PIC_LINE_COUNT);
        return new Content(captcha.getCode(), captcha.getImageBase64Data());
    }
}

package com.branch.service.impl;

import com.branch.constant.CheckcodeConstant;
import com.branch.service.CheckCodeGenerator;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * 数字验证码生成器
 */
@Component
public class NumberCheckcodeGenerator implements CheckCodeGenerator {

    @Override
    public String type() {
        return CheckcodeConstant.TYPE_NUMBER;
    }

    @Override
    public Content generate() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder code = new StringBuilder(CheckcodeConstant.CODE_LENGTH);
        for (int i = 0; i < CheckcodeConstant.CODE_LENGTH; i++) {
            code.append(random.nextInt(10));
        }
        return new Content(code.toString(), null);
    }
}

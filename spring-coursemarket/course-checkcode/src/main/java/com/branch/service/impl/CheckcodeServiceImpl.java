package com.branch.service.impl;

import com.branch.constant.CheckcodeConstant;
import com.branch.model.CheckCodeParam;
import com.branch.model.CheckCodeResult;
import com.branch.service.CheckCodeGenerator;
import com.branch.service.CheckCodeStore;
import com.branch.service.CheckcodeService;
import com.branch.exception.BaseException;
import com.branch.exception.ErrorCode;
import com.branch.exception.ErrorConstant;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 验证码业务实现，按类型分发到对应生成策略
 */
@Service
public class CheckcodeServiceImpl implements CheckcodeService {

    private final CheckCodeStore checkCodeStore;
    private final Map<String, CheckCodeGenerator> generatorMap;

    public CheckcodeServiceImpl(CheckCodeStore checkCodeStore, List<CheckCodeGenerator> generators) {
        this.checkCodeStore = checkCodeStore;
        this.generatorMap = generators.stream()
                .collect(Collectors.toMap(CheckCodeGenerator::type, Function.identity()));
    }

    @Override
    public CheckCodeResult generate(CheckCodeParam params) {
        String type = params.getCheckcodeType();
        CheckCodeGenerator generator = generatorMap.get(type);
        if (generator == null) {
            throw new BaseException("course-checkcode", String.valueOf(ErrorCode.PARAMS_ERROR),
                    ErrorConstant.PARAMS_ERROR + ":不支持的验证码类型 " + type);
        }

        CheckCodeGenerator.Content content = generator.generate();
        String key = UUID.randomUUID().toString().replace("-", "");
        checkCodeStore.save(key, content.code(), CheckcodeConstant.EXPIRE_SECONDS);

        CheckCodeResult result = new CheckCodeResult();
        result.setKey(key);
        result.setCheckcodeType(generator.type());
        result.setExpireSeconds(CheckcodeConstant.EXPIRE_SECONDS);
        if (CheckcodeConstant.TYPE_PIC.equals(generator.type())) {
            result.setImage(content.image());
        } else {
            result.setCode(content.code());
        }
        return result;
    }

    @Override
    public boolean verify(String key, String code) {
        if (key == null || key.isBlank() || code == null || code.isBlank()) {
            return false;
        }
        String expected = checkCodeStore.get(key);
        if (expected == null) {
            return false;
        }
        // 一次性使用，无论校验结果如何都失效，避免重复暴力尝试
        checkCodeStore.remove(key);
        return expected.equalsIgnoreCase(code.trim());
    }
}

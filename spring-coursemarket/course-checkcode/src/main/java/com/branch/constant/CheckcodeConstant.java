package com.branch.constant;

public interface CheckcodeConstant {

    /**
     * 数字验证码类型
     */
    String TYPE_NUMBER = "number";

    /**
     * 图片验证码类型
     */
    String TYPE_PIC = "pic";

    /**
     * Redis key 前缀
     */
    String KEY_PREFIX = "checkcode:";

    /**
     * 验证码长度
     */
    int CODE_LENGTH = 4;

    /**
     * 验证码有效期（秒）
     */
    long EXPIRE_SECONDS = 300L;

    /**
     * 图片验证码宽度
     */
    int PIC_WIDTH = 120;

    /**
     * 图片验证码高度
     */
    int PIC_HEIGHT = 40;

    /**
     * 图片验证码干扰线数量
     */
    int PIC_LINE_COUNT = 30;
}

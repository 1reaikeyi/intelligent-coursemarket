package com.branch.constant;

public interface ToolParamConstant {
    String COURSE_ID = "课程id";
    String COURSE_PRICE = "课程价格查询";
    String COURSE_CONTEXT = "课程内容";
    String COURSE_NAME = "课程名称，模糊匹配，可选";
    String COURSE_PRICE_MIN = "课程价格下限（含），单位元，可选";
    String COURSE_PRICE_MAX = "课程价格上限（含），单位元，可选";
    String COURSE_VALID_DURATION = "课程学习有效期，单位月，精确匹配，可选";
    String COURSE_USE_PEOPLE = "适用人群，例如：初学者，模糊匹配，可选";
    String COURSE_DETAIL_KEYWORD = "课程介绍中的关键词，模糊匹配，可选";
}

package com.branch.constant;

public interface ToolDescriptionConstant {
    String QUERY_COURSE_BYID = "根据课程id查询课程详细信息";
    String QUERY_COURSE_BYPRICE = "根据课程价格查询课程";
    String QUERY_COURSE_BYCONTEXT = "根据课程内容查询课程";
    String QUERY_COURSE_BYKNOWLEDGE = "综合查询课程：可按课程id、" +
            "课程名称、价格区间、学习有效期、适用人群、课程介绍关键词等条件任意组合查询，" +
            "所有条件均可选，至少提供一个条件";
}

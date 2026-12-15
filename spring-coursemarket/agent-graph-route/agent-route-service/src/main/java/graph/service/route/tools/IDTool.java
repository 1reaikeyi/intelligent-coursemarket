package graph.service.route.tools;


import graph.constant.Constant;
import graph.constant.ToolDescriptionConstant;
import graph.constant.ToolParamConstant;
import graph.model.bo.CourseBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
public class IDTool {
    @Autowired
    private CourseService courseService;

    @Tool(description = ToolDescriptionConstant.QUERY_COURSE_BYID)
    public CourseBO queryCourse(@ToolParam(description = ToolParamConstant.COURSE_ID) Long courseId, ToolContext toolContext) {
        return Optional.ofNullable(courseId)
                .map(id -> courseService.getById(id))
                .map(CourseBO::of)
                .map(courseBO -> {
                    // 存储数据的字段名：使用Java原生String.format
                    String className = CourseBO.class.getSimpleName();
                    // 将首字母转为小写
                    String lowerClassName = className.isEmpty() ? className 
                            : Character.toLowerCase(className.charAt(0)) + className.substring(1);
                    String field = lowerClassName + "_" + courseBO.getId();
                    // 存储的key
                    String requestId = toolContext.getContext().get("requestId").toString();
                    ToolResultHolder.put(requestId, field, courseBO);
                    return courseBO;
                })
                .orElse(null);
    }
}
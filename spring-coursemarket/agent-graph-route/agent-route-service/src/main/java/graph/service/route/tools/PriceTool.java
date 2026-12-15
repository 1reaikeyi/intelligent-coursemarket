package graph.service.route.tools;

import cn.hutool.core.bean.BeanUtil;
import graph.constant.Constant;
import graph.constant.ToolDescriptionConstant;
import graph.constant.ToolParamConstant;
import graph.model.bo.CourseBO;
import graph.model.entity.Course;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class PriceTool {
    @Autowired
    private CourseService courseService;

    @Tool(description = ToolDescriptionConstant.QUERY_COURSE_BYPRICE)
    public List<CourseBO> queryCourse(@ToolParam(description = ToolParamConstant.COURSE_PRICE) Double price, ToolContext toolContext) {
    List<Course> result = courseService.lambdaQuery().eq(Course::getPrice, price).list();
    List<CourseBO> courseBOList = BeanUtil.copyToList(result, CourseBO.class);
    String requestId = toolContext.getContext().get("requestId").toString();

    for (CourseBO bo : courseBOList) {
        String field = CourseBO.class.getSimpleName() + bo.getId();
        ToolResultHolder.put(requestId, field, bo);
    }
    return courseBOList;
}
}

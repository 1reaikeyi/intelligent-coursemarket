package graph.service.route.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import java.util.Objects;

@Service
@Slf4j
public class ComprehensiveTool {

    private static final int MAX_RESULT_SIZE = 5;

    @Autowired
    private CourseService courseService;

    @Tool(description = ToolDescriptionConstant.QUERY_COURSE_BYKNOWLEDGE)
    public List<CourseBO> queryCourse(
            @ToolParam(description = ToolParamConstant.COURSE_ID, required = false) Long courseId,
            @ToolParam(description = ToolParamConstant.COURSE_NAME, required = false) String name,
            @ToolParam(description = ToolParamConstant.COURSE_PRICE_MIN, required = false) Double priceMin,
            @ToolParam(description = ToolParamConstant.COURSE_PRICE_MAX, required = false) Double priceMax,
            @ToolParam(description = ToolParamConstant.COURSE_VALID_DURATION, required = false) Integer validDuration,
            @ToolParam(description = ToolParamConstant.COURSE_USE_PEOPLE, required = false) String usePeople,
            @ToolParam(description = ToolParamConstant.COURSE_DETAIL_KEYWORD, required = false) String detailKeyword,
            ToolContext toolContext) {

        // 所有条件都为空时直接返回，避免无条件全表扫描
        if (Objects.isNull(courseId) && isBlank(name) && Objects.isNull(priceMin) && Objects.isNull(priceMax)
                && Objects.isNull(validDuration) && isBlank(usePeople) && isBlank(detailKeyword)) {
            return List.of();
        }

        LambdaQueryWrapper<Course> query = new LambdaQueryWrapper<>();
        query.eq(Objects.nonNull(courseId), Course::getId, courseId)
                .like(!isBlank(name), Course::getName, name)
                .ge(Objects.nonNull(priceMin), Course::getPrice, priceMin)
                .le(Objects.nonNull(priceMax), Course::getPrice, priceMax)
                .eq(Objects.nonNull(validDuration), Course::getValidDuration, validDuration)
                .like(!isBlank(usePeople), Course::getUsePeople, usePeople)
                .like(!isBlank(detailKeyword), Course::getDetail, detailKeyword)
                .last("limit " + MAX_RESULT_SIZE);

        List<CourseBO> result = courseService.list(query).stream()
                .map(CourseBO::of)
                .toList();

        String requestId = toolContext.getContext().get("requestId").toString();
        // requestId 缺失时只跳过旁路缓存，不影响主路把结果返回给 LLM
        if (requestId != null) {
            for (CourseBO bo : result) {
                String field = "courseBO_" + bo.getId();
                ToolResultHolder.put(requestId, field, bo);
            }
        }
        return result;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}

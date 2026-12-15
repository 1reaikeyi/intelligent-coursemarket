package context.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import context.model.entity.CoursePublish;
import context.service.CoursePublishService;
import manage.model.dto.CourseBaseInfoDto;
import manage.model.dto.CoursePreviewDto;
import manage.model.dto.TeachplanDto;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

/**
 * <p>
 * 课程发布 前端控制器
 * </p>
 *
 * @author flower
 * @since 2026-12-15
 */
@Controller
public class CoursePublishController {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Autowired
    private CoursePublishService coursePublishService;

    /**
     * 获取课程发布信息（从课程发布表还原预览数据）
     */
    @ResponseBody
    @GetMapping("/course/whole/{courseId}")
    public CoursePreviewDto getCoursePublish(@PathVariable("courseId") Long courseId) {
        CoursePreviewDto coursePreviewDto = new CoursePreviewDto();
        // 查询课程发布表
        CoursePublish coursePublish = coursePublishService.getCoursePublish(courseId);
        if (coursePublish == null) {
            return coursePreviewDto;
        }
        // 填充课程基本信息
        CourseBaseInfoDto courseBaseInfoDto = new CourseBaseInfoDto();
        BeanUtils.copyProperties(coursePublish, courseBaseInfoDto);
        // 课程计划信息（发布表中以 JSON 存储）
        String teachplanJson = coursePublish.getTeachplan();
        try {
            List<TeachplanDto> teachplanDtos = OBJECT_MAPPER.readValue(teachplanJson,
                    new TypeReference<List<TeachplanDto>>() {});
            coursePreviewDto.setTeachplans(teachplanDtos);
        } catch (Exception e) {
            e.printStackTrace();
        }
        coursePreviewDto.setCourseBase(courseBaseInfoDto);
        return coursePreviewDto;
    }

    /**
     * 课程预览页面
     */
    @GetMapping("/coursepreview/{courseId}")
    public ModelAndView preview(@PathVariable("courseId") Long courseId) {
        ModelAndView modelAndView = new ModelAndView();
        CoursePreviewDto coursePreviewInfo = coursePublishService.getCoursePreviewInfo(courseId);
        modelAndView.addObject("model", coursePreviewInfo);
        modelAndView.setViewName("course_template");
        return modelAndView;
    }

    /**
     * 提交审核
     */
    @ResponseBody
    @PostMapping("/courseaudit/commit/{courseId}")
    public void commitAudit(@PathVariable("courseId") Long courseId) {
        // TODO 获取到用户所属机构的id，暂用固定值
        Long companyId = 1232141425L;
        coursePublishService.commitAudit(companyId, courseId);
    }

    /**
     * 课程发布
     */
    @ResponseBody
    @PostMapping("/coursepublish/{courseId}")
    public void coursepublish(@PathVariable("courseId") Long courseId) {
        // TODO 获取到用户所属机构的id，暂用固定值
        Long companyId = 1232141425L;
        coursePublishService.publish(companyId, courseId);
    }

    /**
     * 查询课程发布信息
     */
    @ResponseBody
    @GetMapping("/r/coursepublish/{courseId}")
    public CoursePublish getCoursepublish(@PathVariable("courseId") Long courseId) {
        return coursePublishService.getCoursePublish(courseId);
    }

    /**
     * 公开接口：根据课程id查询课程预览信息
     */
    @ResponseBody
    @GetMapping("/open/course/whole/{courseId}")
    public CoursePreviewDto getPreviewInfo(@PathVariable("courseId") Long courseId) {
        return coursePublishService.getCoursePreviewInfo(courseId);
    }
}

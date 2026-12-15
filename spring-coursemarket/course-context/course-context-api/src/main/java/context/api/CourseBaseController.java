package context.api;

import com.branch.exception.ValidationGroups;
import com.branch.response.PageParam;
import context.model.entity.CourseBase;
import context.service.CourseBaseService;
import manage.model.dto.AddCourseDto;
import manage.model.dto.CourseBaseInfoDto;
import manage.model.dto.EditCourseDto;
import manage.model.dto.QueryCourseParamsDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 课程基本信息 前端控制器
 * </p>
 *
 * @author flower
 * @since 2026-12-15
 */
@RestController
public class CourseBaseController {

    @Autowired
    private CourseBaseService courseBaseService;

    /**
     * 课程分页查询接口
     */
    @PostMapping("/course/list")
    public PageParam<CourseBase> list(PageParam pageParams,
                                      @RequestBody(required = false) QueryCourseParamsDto queryCourseParamsDto) {
        // TODO 当前登录用户所属机构id，暂用固定值
        Long companyId = 1232141425L;
        return courseBaseService.queryCourseBaseList(companyId, pageParams, queryCourseParamsDto);
    }

    /**
     * 新增课程
     */
    @PostMapping("/course")
    public CourseBaseInfoDto createCourseBase(@RequestBody @Validated(ValidationGroups.Insert.class) AddCourseDto addCourseDto) {
        // TODO 获取到用户所属机构的id，暂用固定值
        Long companyId = 1232141425L;
        return courseBaseService.createCourseBase(companyId, addCourseDto);
    }

    /**
     * 根据课程id查询接口
     */
    @GetMapping("/course/{courseId}")
    public CourseBaseInfoDto getCourseBaseById(@PathVariable Long courseId) {
        return courseBaseService.getCourseBaseInfo(courseId);
    }

    /**
     * 修改课程
     */
    @PutMapping("/course")
    public CourseBaseInfoDto modifyCourseBase(@RequestBody @Validated(ValidationGroups.Update.class) EditCourseDto editCourseDto) {
        // TODO 获取到用户所属机构的id，暂用固定值
        Long companyId = 1232141425L;
        return courseBaseService.updateCourseBase(companyId, editCourseDto);
    }
}

package context.api;

import com.branch.exception.ValidationGroups;
import com.branch.response.PageParam;
import context.model.dto.AddCourseDto;
import context.model.dto.CourseBaseInfoDto;
import context.model.dto.EditCourseDto;
import context.model.dto.QueryCourseParamsDto;
import context.model.entity.CourseBase;
import context.service.CourseBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
public class CourseBaseController {

   @Autowired
   private CourseBaseService courseBaseService;

   /**
    * 课程分页查询接口
    */
   @PostMapping("/course/list")
   public Result list(@RequestBody QueryCourseParamsDto queryCourseParamsDto) {
       // TODO 当前登录用户所属机构id，暂用固定值
//        Long companyId = 1232141425L;
       return Result.success();
   }

   /**
    * 新增课程
    */
   @PostMapping("/course")
   public Result createCourseBase(@RequestBody @Validated(ValidationGroups.Insert.class) AddCourseDto addCourseDto) {
       // TODO 获取到用户所属机构的id，暂用固定值
       Long companyId = 1232141425L;
       return Result.success();
   }

   /**
    * 根据课程id查询接口
    */
   @GetMapping("/course/{courseId}")
   public Result getCourseBaseById(@PathVariable Long courseId) {
       return Result.success();
   }

   /**
    * 修改课程
    */
   @PutMapping("/course")
   public Result modifyCourseBase(@RequestBody @Validated(ValidationGroups.Update.class) EditCourseDto editCourseDto) {
       // TODO 获取到用户所属机构的id，暂用固定值
       Long companyId = 1232141425L;
       return Result.success();
   }
}

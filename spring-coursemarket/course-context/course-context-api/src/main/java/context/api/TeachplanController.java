package context.api;

import context.model.dto.BindTeachplanMediaDto;
import context.model.dto.SaveTeachplanDto;
import context.model.dto.TeachplanDto;
import context.service.TeachplanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teachplan")
public class TeachplanController {

   @Autowired
   private TeachplanService teachplanService;

   /**
    * 查询课程计划树形结构
    */
   @GetMapping("/{courseId}/tree-nodes")
   public Result getTreeNodes(@PathVariable Long courseId) {
       return Result.success(teachplanService.findTeachplanTree(courseId));
   }

   /**
    * 课程计划创建或修改
    */
   @PostMapping
   public Result saveTeachplan(@RequestBody SaveTeachplanDto teachplan) {
       return Result.success(teachplanService.saveTeachplan(teachplan));
   }

   /**
    * 课程计划和媒资信息绑定
    */
   @PostMapping("/association/media")
   public Result associationMedia(@RequestBody BindTeachplanMediaDto bindTeachplanMediaDto) {
       return Result.success(teachplanService.associationMedia(bindTeachplanMediaDto));
   }
}

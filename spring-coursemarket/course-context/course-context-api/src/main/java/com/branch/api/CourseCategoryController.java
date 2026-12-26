package com.branch.api;

import com.branch.result.Result;
import com.branch.service.CourseCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/course-category")
public class CourseCategoryController {

   @Autowired
   private CourseCategoryService courseCategoryService;

   /**
    * 查询课程分类树形结构
    */
   @GetMapping("/tree-nodes")
   public Result queryTreeNodes() {
       return Result.success();
   }
}

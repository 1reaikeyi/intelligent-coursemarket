package com.branch.service.route.tools;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.branch.mapper.CourseMapper;
import com.branch.model.entity.Course;
import org.springframework.stereotype.Service;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {
}
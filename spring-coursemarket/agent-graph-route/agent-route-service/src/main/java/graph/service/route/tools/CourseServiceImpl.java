package graph.service.route.tools;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import graph.mapper.CourseMapper;
import graph.model.entity.Course;
import org.springframework.stereotype.Service;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {
}
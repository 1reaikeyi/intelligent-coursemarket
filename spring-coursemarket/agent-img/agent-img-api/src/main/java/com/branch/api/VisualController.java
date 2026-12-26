package com.branch.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.branch.service.VisualService;

import java.time.Duration;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/see")
public class VisualController {

    @Autowired
    private VisualService visualService;

    @PostMapping
    public String chat(@RequestParam("file") MultipartFile file){
        return visualService.visual(file)
                .collect(Collectors.joining())
                .timeout(Duration.ofSeconds(30))
                .block(Duration.ofSeconds(40));
    }
}

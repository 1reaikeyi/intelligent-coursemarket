package com.branch.service;

import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

public interface VisualService {

    Flux<String> visual(MultipartFile file);
}

package com.branch.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 分片上传中已上传分片的信息，用于断点续传
 */
@Data
public class ChunkPartVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分片号，从 1 开始
     */
    private Integer partNumber;

    /**
     * 分片 ETag，合并时由服务端校验
     */
    private String etag;

    /**
     * 分片大小（字节）
     */
    private Long size;
}

package com.branch.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 媒资处理历史
 * </p>
 *
 * @author xy
 * @since 2026-12-17
 */
@Getter
@Setter
@TableName("media_process_history")
public class MediaProcessHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 文件标识
     */
    @TableField("media_id")
    private String mediaId;

    /**
     * 文件名称
     */
    @TableField("filename")
    private String filename;

    /**
     * 存储源
     */
    @TableField("bucket")
    private String bucket;

    /**
     * 状态,1:未处理，2：处理成功  3处理失败
     */
    @TableField("status")
    private String status;

    /**
     * 上传时间
     */
    @TableField("create_date")
    private LocalDateTime createDate;

    /**
     * 完成时间
     */
    @TableField("finish_date")
    private LocalDateTime finishDate;

    /**
     * 媒资文件访问地址
     */
    @TableField("url")
    private String url;

    /**
     * 分片上传任务ID
     */
    @TableField("upload_id")
    private String uploadId;

    /**
     * 失败原因
     */
    @TableField("errormsg")
    private String errormsg;
}

package media.model.entity;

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
 * 媒资信息
 * </p>
 *
 * @author xy
 * @since 2026-12-17
 */
@Getter
@Setter
@TableName("media_files")
public class MediaFiles implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 文件id,md5值
     */
    @TableId(value = "id", type = IdType.AUTO)
    private String id;

    /**
     * 文件名称
     */
    @TableField("filename")
    private String filename;

    /**
     * 文件类型（图片、文档，视频）
     */
    @TableField("file_type")
    private String fileType;

    /**
     * 标签
     */
    @TableField("tags")
    private String tags;

    /**
     * 存储目录
     */
    @TableField("bucket")
    private String bucket;

    /**
     * 存储路径
     */
    @TableField("file_path")
    private String filePath;

    /**
     * 文件id
     */
    @TableField("file_id")
    private String fileId;

    /**
     * 媒资文件访问地址
     */
    @TableField("url")
    private String url;

    /**
     * 上传人
     */
    @TableField("username")
    private String username;

    /**
     * 上传时间
     */
    @TableField("create_date")
    private LocalDateTime createDate;

    /**
     * 修改时间
     */
    @TableField("change_date")
    private LocalDateTime changeDate;

    /**
     * 状态,1:正常，0:不展示
     */
    @TableField("status")
    private String status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 审核状态
     */
    @TableField("audit_status")
    private String auditStatus;

    /**
     * 审核意见
     */
    @TableField("audit_mind")
    private String auditMind;

    /**
     * 文件大小
     */
    @TableField("file_size")
    private Long fileSize;
}

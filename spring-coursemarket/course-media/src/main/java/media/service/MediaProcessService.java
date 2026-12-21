package media.service;


import com.baomidou.mybatisplus.extension.service.IService;
import media.model.entity.MediaProcess;

/**
 * <p>
 * 媒资处理任务 服务类
 * </p>
 *
 * @author xy
 * @since 2026-12-17
 */
public interface MediaProcessService extends IService<MediaProcess> {

    /**
     * 任务状态：1 未处理（上传中），2 处理成功，3 处理失败
     */
    String STATUS_UNPROCESSED = "1";
    String STATUS_SUCCESS = "2";
    String STATUS_FAILED = "3";

    /**
     * 归档处理结果：结果写入历史表，同时删除任务表中该文件未完成的记录
     */
    void failedResult(String mediaId, String errorMsg);
    void successResult(String mediaId);

}

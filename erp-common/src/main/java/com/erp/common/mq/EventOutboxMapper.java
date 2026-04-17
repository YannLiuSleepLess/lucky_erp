package com.erp.common.mq;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 领域事件本地消息表 Mapper
 */
@Mapper
public interface EventOutboxMapper extends BaseMapper<EventOutboxPO> {

    /**
     * 查询待发送的事件（限制数量）
     * 定时任务使用，忽略租户隔离（因为要处理所有租户的事件）
     *
     * @param limit 最大查询数量
     * @return 待发送的事件列表
     */
    @InterceptorIgnore(tenantLine = "true")
    @Select("SELECT * FROM domain_event_outbox WHERE status = #{status} ORDER BY create_time ASC LIMIT #{limit}")
    List<EventOutboxPO> findPendingEvents(@Param("status") int status, @Param("limit") int limit);

    /**
     * 乐观锁抢占事件（原子操作）
     * 将状态从 PENDING 改为 PROCESSING
     *
     * @param id 事件ID
     * @return 影响行数（0表示已被其他实例抢占）
     */
    @Update("UPDATE domain_event_outbox SET status = #{processingStatus}, update_time = NOW() " +
            "WHERE id = #{id} AND status = #{pendingStatus}")
    int claimEvent(@Param("id") Long id,
                   @Param("pendingStatus") int pendingStatus,
                   @Param("processingStatus") int processingStatus);

    /**
     * 确认事件已发送
     *
     * @param id 事件ID
     * @return 影响行数
     */
    @Update("UPDATE domain_event_outbox SET status = #{sentStatus}, sent_at = NOW(), update_time = NOW() " +
            "WHERE id = #{id} AND status = #{processingStatus}")
    int confirmSent(@Param("id") Long id,
                    @Param("processingStatus") int processingStatus,
                    @Param("sentStatus") int sentStatus);

    /**
     * 标记事件发送失败，重置状态以便重试
     *
     * @param id           事件ID
     * @param errorMessage 错误信息
     * @return 影响行数
     */
    @Update("UPDATE domain_event_outbox SET status = #{pendingStatus}, retry_count = retry_count + 1, " +
            "error_message = #{errorMessage}, update_time = NOW() " +
            "WHERE id = #{id} AND status = #{processingStatus}")
    int resetForRetry(@Param("id") Long id,
                      @Param("processingStatus") int processingStatus,
                      @Param("pendingStatus") int pendingStatus,
                      @Param("errorMessage") String errorMessage);

    /**
     * 标记事件为永久失败（超过最大重试次数）
     *
     * @param id           事件ID
     * @param errorMessage 错误信息
     * @return 影响行数
     */
    @Update("UPDATE domain_event_outbox SET status = #{failedStatus}, error_message = #{errorMessage}, " +
            "update_time = NOW() WHERE id = #{id}")
    int markAsPermanentFailed(@Param("id") Long id,
                              @Param("failedStatus") int failedStatus,
                              @Param("errorMessage") String errorMessage);
}

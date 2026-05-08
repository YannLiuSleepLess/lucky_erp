package com.erp.inventory.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.inventory.infrastructure.po.InboundOrderPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface InboundOrderMapper extends BaseMapper<InboundOrderPO> {

    /**
     * CAS更新入库单状态
     */
    @Update("UPDATE inbound_order SET status = #{newStatus}, update_time = NOW() " +
            "WHERE id = #{id} AND status = #{expectedStatus}")
    int casUpdateStatus(@Param("id") Long id,
                        @Param("expectedStatus") Integer expectedStatus,
                        @Param("newStatus") Integer newStatus);
}

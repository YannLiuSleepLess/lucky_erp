package com.erp.auth.application.dto.resp;

import com.erp.auth.application.dto.UserDTO;
import lombok.Data;

import java.util.List;

/**
 * 用户分页响应DTO
 * 用于返回用户分页查询的结果数据
 *
 * @author ERP Team
 */
@Data
public class UserPageRespDTO {
    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 每页大小
     */
    private Integer pageSize;

    /**
     * 用户列表数据
     */
    private List<UserDTO> list;
}

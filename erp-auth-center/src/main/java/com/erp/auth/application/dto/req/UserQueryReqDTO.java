package com.erp.auth.application.dto.req;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户条件查询请求DTO
 * 用于接收用户简单条件查询的请求参数
 *
 * @author ERP Team
 */
@Data
public class UserQueryReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 查询文本（支持用户名或账号模糊查询）
     * 不传则查询全部，限制返回20条
     */
    private String keyword;
}

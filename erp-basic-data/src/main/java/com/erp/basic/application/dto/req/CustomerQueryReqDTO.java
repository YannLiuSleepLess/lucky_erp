package com.erp.basic.application.dto.req;

import lombok.Data;

import java.io.Serializable;

/**
 * 客户条件查询请求DTO
 * 用于接收客户简单条件查询的请求参数
 *
 * @author ERP Team
 */
@Data
public class CustomerQueryReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 查询文本（支持客户编码或名称模糊查询）
     * 不传则查询全部，限制返回20条
     */
    private String keyword;
}

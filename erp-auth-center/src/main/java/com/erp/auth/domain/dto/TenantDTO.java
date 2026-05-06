package com.erp.auth.domain.dto;

import lombok.Data;

@Data
public class TenantDTO {
    private Long id;
    private String tenantCustomId;
    private String tenantName;
    private String tenantCode;
    private String contact;
    private String contactPhone;
    private Integer status;
}

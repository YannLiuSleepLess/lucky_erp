package com.erp.auth.domain.entity.valueobject;

import lombok.Value;

@Value
public class LoginInfo {
    String account;
    String password;
    Integer loginStatus;
}
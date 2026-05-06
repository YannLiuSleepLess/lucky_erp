package com.erp.auth.domain.entity.valueobject;

import lombok.Value;

@Value
public class UserInfo {
    String name;
    String phone;
    String email;
    Integer gender;
}
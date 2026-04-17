package com.erp.auth.domain.entity.valueobject;

import lombok.Getter;

@Getter
public final class UserInfo {
    private final String name;
    private final String phone;
    private final String email;
    private final Integer gender;

    public UserInfo(String name, String phone, String email, Integer gender) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.gender = gender;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserInfo userInfo = (UserInfo) o;
        return name.equals(userInfo.name) && phone.equals(userInfo.phone) && email.equals(userInfo.email) && gender.equals(userInfo.gender);
    }

    @Override
    public int hashCode() {
        int result = name.hashCode();
        result = 31 * result + phone.hashCode();
        result = 31 * result + email.hashCode();
        result = 31 * result + gender.hashCode();
        return result;
    }
}
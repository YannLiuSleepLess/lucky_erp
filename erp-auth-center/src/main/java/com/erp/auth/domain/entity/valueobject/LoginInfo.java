package com.erp.auth.domain.entity.valueobject;

import lombok.Getter;

@Getter
public final class LoginInfo {
    private final String account;
    private final String password;
    private final Integer loginStatus;

    public LoginInfo(String account, String password, Integer loginStatus) {
        this.account = account;
        this.password = password;
        this.loginStatus = loginStatus;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LoginInfo loginInfo = (LoginInfo) o;
        return account.equals(loginInfo.account) && password.equals(loginInfo.password) && loginStatus.equals(loginInfo.loginStatus);
    }

    @Override
    public int hashCode() {
        int result = account.hashCode();
        result = 31 * result + password.hashCode();
        result = 31 * result + loginStatus.hashCode();
        return result;
    }
}
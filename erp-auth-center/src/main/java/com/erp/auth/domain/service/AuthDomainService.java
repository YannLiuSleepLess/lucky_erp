package com.erp.auth.domain.service;

import com.erp.auth.domain.entity.User;

public interface AuthDomainService {
    User authenticate(String account, String password, String tenantCustomId);

    String generateToken(User user);

    boolean validateToken(String token);
}

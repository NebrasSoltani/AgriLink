package com.agrilink.order.identity;

import com.agrilink.order.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;

public interface CustomerIdentityResolver {
    Long currentCustomerId(HttpServletRequest request);

    default CustomerIdentity currentCustomer(HttpServletRequest request) {
        return new CustomerIdentity(currentCustomerId(request), null);
    }

    default void requireAdmin(HttpServletRequest request) {
        throw new UnauthorizedException("Admin identity verification is unavailable");
    }
}

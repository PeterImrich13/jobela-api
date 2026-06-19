package com.jobela.jobela_api.security.util;

import com.jobela.jobela_api.common.exception.UnauthorizedException;
import com.jobela.jobela_api.security.user.CustomUserDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationFacade {

    public Long getCurrentUserId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new UnauthorizedException("User not authenticated");
        }

        return userDetails.getUser().getId();
    }
}

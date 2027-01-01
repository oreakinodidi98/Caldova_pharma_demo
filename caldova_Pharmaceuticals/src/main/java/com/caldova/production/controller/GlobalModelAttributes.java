package com.caldova.production.controller;

import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Exposes the signed-in presenter account (if any) to every Thymeleaf template
 * via the {@code remoteUser} model attribute. Templates previously relied on
 * the Thymeleaf {@code #httpServletRequest} expression utility object, which
 * is no longer reliably populated for every rendering path under Spring
 * Framework 7 / Spring Boot 4.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute("remoteUser")
    public String remoteUser(Principal principal) {
        return principal != null ? principal.getName() : null;
    }
}

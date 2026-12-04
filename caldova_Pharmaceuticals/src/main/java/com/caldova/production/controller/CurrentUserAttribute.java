package com.caldova.production.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Exposes the current signed-in user's name to every view so templates no longer
 * need the Thymeleaf-removed {@code #httpServletRequest} expression utility object.
 */
@ControllerAdvice
public class CurrentUserAttribute {
    @ModelAttribute("remoteUser")
    public String remoteUser(HttpServletRequest request) {
        return request.getRemoteUser();
    }
}

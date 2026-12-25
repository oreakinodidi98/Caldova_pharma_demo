package com.caldova.production.controller;

import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {
    @ModelAttribute("remoteUser")
    public String remoteUser(Principal principal) {
        return principal == null ? null : principal.getName();
    }
}

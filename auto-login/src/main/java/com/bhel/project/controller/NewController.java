package com.bhel.project.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Exposes controller-backed entry points for the newer SSO flow.
 */
@Controller
@RequestMapping("/new")
public class NewController {

    /**
     * Uses a controller route so the JWT filter can protect dashboard access before the static page loads.
     */
    @GetMapping("/dashboard")
    public String dashboard() {
        return "forward:/new/dashboard.html";
    }

    /**
     * Opens the HR module after JWT validation.
     */
    @GetMapping("/hr")
    public String hr() {
        return "forward:/sso-hr.html";
    }

    /**
     * Opens the reports module after JWT validation.
     */
    @GetMapping("/reports")
    public String reports() {
        return "forward:/sso-reports.html";
    }

    /**
     * Opens the internal dashboard after JWT validation.
     */
    @GetMapping("/internal-dashboard")
    public String internalDashboard() {
        return "forward:/sso-internal-dashboard.html";
    }
}

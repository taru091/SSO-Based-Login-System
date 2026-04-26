package com.bhel.project.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the gateway landing page.
 */
@Controller
public class HomeController {

    /**
     * Forwards the root route to the static home page so Spring can keep a simple entry URL.
     */
    @GetMapping("/")
    public String home() {
        return "forward:/index.html";
    }
}

package com.quickbite.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * In the Docker image the React build is served by Spring Boot from /static.
 * React Router owns these paths, so a browser refresh on /cart must still return index.html.
 */
@Controller
public class SpaController {

    @GetMapping({"/login", "/cart", "/orders"})
    public String forwardToApp() {
        return "forward:/index.html";
    }
}

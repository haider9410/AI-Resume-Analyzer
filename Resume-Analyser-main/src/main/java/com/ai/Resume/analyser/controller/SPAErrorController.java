package com.ai.Resume.analyser.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class SPAErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError() {
        // Forward all unhandled requests/errors to the frontend router (index.html)
        return "forward:/index.html";
    }
}

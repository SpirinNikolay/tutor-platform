package ru.fa.tutorplatform.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ErrorControllerPages {

    @GetMapping("/error/403")
    public String e403() {
        return "error/403";
    }

    @GetMapping("/error/404")
    public String e404() {
        return "error/404";
    }

    @GetMapping("/error/500")
    public String e500() {
        return "error/500";
    }
}

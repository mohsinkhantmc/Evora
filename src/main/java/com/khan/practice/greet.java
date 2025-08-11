package com.khan.practice;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class greet {
    @RequestMapping("hello")
    public String hello(){
        return "hello world";
    }
}

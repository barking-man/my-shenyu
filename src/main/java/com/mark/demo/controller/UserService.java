package com.mark.demo.controller;

import com.mark.demo.annotation.MyShenyuClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author mk
 * @data 2026/1/5 22:10
 * @description
 */
@MyShenyuClient(serviceName = "user-service")
@RestController
public class UserService {
    @GetMapping("/user/list")
    public String list() {
        return "用户列表";
    }

    @PostMapping("/user/add")
    public String add() {
        return "添加用户";
    }
}

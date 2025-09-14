package com.cs.controller;

import com.cs.entity.Auth;
import com.cs.entity.Result;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpUtils;
import java.util.LinkedHashMap;

@RestController
public class TestController {

    private final String SECRET = "QWE";

    @Resource
    private RestTemplate restTemplate;

    @GetMapping("/getInfo")
    public ResponseEntity<String> test(@RequestParam("code") String code, HttpSession session) {

        ResponseEntity<Result> response = restTemplate.getForEntity("http://localhost:8080/api/getToken?code={code}&secret={secret}", Result.class, code, SECRET);
        System.out.println(response.getBody().getData());

        session.setAttribute("token", ((LinkedHashMap) response.getBody().getData()).get("refreshToken"));
        return ResponseEntity.ok("hello world");
    }
}

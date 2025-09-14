package com.cs.controller;

import com.cs.entity.Auth;
import com.cs.entity.Result;
import com.cs.entity.UserVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.server.Session;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@Slf4j
public class LoginController {

    private final String SECRET = "QWE";

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
    @PostMapping("/api/login")
    public Result login(@RequestBody UserVo userVo, HttpSession session) {
        log.info("username: {}, password: {}, session: {}", userVo.getUsername(), userVo.getPassword(), session.getAttribute("username"));
        if(!(userVo.getUsername().equals("cs") && userVo.getPassword().equals("123")))
            return Result.success("账户或密码错误");

        // code refresh_token
        String uuid = UUID.randomUUID().toString().replaceAll("-", "");
        stringRedisTemplate.opsForValue().set("auth:code:" + uuid, "1", 30, TimeUnit.MINUTES);
        session.setAttribute("islogin", 1);
        return Result.success(uuid);
    }

    @CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
    @GetMapping("/api/code")
    public Result getCode() {
        String uuid = UUID.randomUUID().toString().replaceAll("-", "");
        stringRedisTemplate.opsForValue().set("auth:code:" + uuid, "1", 30, TimeUnit.MINUTES);
        return Result.success(uuid);
    }

    @GetMapping("/api/getToken")
    public Result getToken(@RequestParam("code") String code,@RequestParam("secret") String secret) {
        if (!SECRET.equals(secret)) {
           return Result.success("secret error");
        }

        if (!stringRedisTemplate.hasKey("auth:code:" + code)) {
            return Result.success("code error");
        }

        stringRedisTemplate.delete("auth:code:" + code);

        String refreshToken = UUID.randomUUID().toString().replaceAll("-", "");
        String acessToken = UUID.randomUUID().toString().replaceAll("-", "");

        stringRedisTemplate.opsForValue().set("auth:refresh_token:" + refreshToken, "1", 30, TimeUnit.DAYS);
        stringRedisTemplate.opsForValue().set("auth:access_token:" + acessToken, "1", 30, TimeUnit.MINUTES);

        return Result.success(new Auth("cs", refreshToken, acessToken));
    }

    @GetMapping("/api/refreshToken")
    public Result refreshToken(@RequestParam("refresh_token") String refresh_token) {
        if (!stringRedisTemplate.hasKey("auth:refresh_token:" + refresh_token)) {
            return Result.success("refresh_token error");
        }

        stringRedisTemplate.opsForValue().set("auth:refresh_token:" + refresh_token, "1", 30, TimeUnit.DAYS);
        String acessToken = UUID.randomUUID().toString().replaceAll("-", "");
        stringRedisTemplate.opsForValue().set("auth:access_token:" + acessToken, "1", 30, TimeUnit.MINUTES);

        return Result.success(acessToken);
    }
}

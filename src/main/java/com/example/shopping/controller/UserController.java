package com.example.shopping.controller;

import com.example.shopping.common.Result;
import com.example.shopping.entity.User;
import com.example.shopping.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户登录（API）
     */
    @PostMapping("/login")
    @ResponseBody
    public Result<User> login(@RequestParam String username,
                           @RequestParam String password,
                           HttpSession session) {
        User user = userService.login(username, password);
        session.setAttribute("user", user);
        return Result.success(user);
    }

    /**
     * 用户注册（API）
     */
    @PostMapping("/register")
    @ResponseBody
    public Result<Void> register(@RequestBody User user) {
        userService.save(user);
        return Result.success("注册成功", null);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    @ResponseBody
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.success("退出成功", null);
    }

    /**
     * 获取当前用户
     */
    @GetMapping("/current")
    @ResponseBody
    public Result<User> current(HttpSession session) {
        User user = (User) session.getAttribute("user");
        return Result.success(user);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/{id}")
    @ResponseBody
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.findById(id);
        return Result.success(user);
    }

    /**
     * 修改密码
     */
    @PostMapping("/password")
    @ResponseBody
    public Result<Void> updatePassword(@RequestParam String oldPassword,
                                @RequestParam String newPassword,
                                HttpSession session) {
        User user = (User) session.getAttribute("user");
        userService.updatePassword(user.getId(), oldPassword, newPassword);
        return Result.success("密码修改成功", null);
    }
}
package com.self.boot_board.controller;

import com.self.boot_board.dto.ResponseDto;
import com.self.boot_board.dto.UserDto;
import com.self.boot_board.model.User;
import com.self.boot_board.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerRequest", new UserDto.RegisterRequest());
        return "user/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") UserDto.RegisterRequest registerRequest,
                           BindingResult bindingResult,
                           Model model) {
        if(bindingResult.hasErrors()) {
            return "user/register";
        }

        try{
            userService.register(registerRequest);
            return "redirect:/user/login?registered";
        } catch(IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "user/register";
        }
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("loginRequest", new UserDto.LoginRequest());
        return "user/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginRequest") UserDto.LoginRequest loginRequest,
                        HttpSession session,
                        BindingResult bindingResult,
                        Model model) {

        if(bindingResult.hasErrors()) {
            return "user/login";
        }

        // NPE 방지
        Optional<User> userOptional = userService.login(loginRequest);

        if(userOptional.isPresent()) {
            User user = userOptional.get();
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            return "redirect:/board/list";
        } else {
            model.addAttribute("errorMessage", "사용자 이름 또는 비밀번호가 올바르지 않습니다.");
            return "user/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/user/login?logout";
    }

    // REST API
    @PostMapping("/api/register")
    @ResponseBody
    public ResponseDto<UserDto.Response> registerApi(@Valid @RequestBody UserDto.RegisterRequest registerRequest) {
        UserDto.Response response = userService.register(registerRequest);
        try{
            return ResponseDto.success("회원가입이 완료되었습니다.", response);
        } catch (IllegalArgumentException e) {
            return ResponseDto.fail(e.getMessage());
        }
    }

    @PostMapping("/api/login")
    @ResponseBody
    public ResponseDto<UserDto.Response> loginApi(@Valid @RequestBody UserDto.LoginRequest loginRequest, HttpSession session) {
        Optional<User> userOptional = userService.login(loginRequest);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());

            UserDto.Response response = new UserDto.Response(
                    user.getId(),
                    user.getUsername(),
                    user.getName(),
                    user.getEmail()
            );

            return ResponseDto.success("로그인이 완료되었습니다.", response);
        } else {
            return ResponseDto.fail("사용자 이름 또는 비밀번호가 올바르지 않습니다.");
        }
    }
}

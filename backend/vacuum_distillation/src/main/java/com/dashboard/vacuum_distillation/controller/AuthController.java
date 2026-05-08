package com.dashboard.vacuum_distillation.controller;

import com.dashboard.vacuum_distillation.model.AppUser;
import com.dashboard.vacuum_distillation.repository.UserRepository;
import com.dashboard.vacuum_distillation.service.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
                          UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public String register(@RequestBody Map<String, String> request){

        if(userRepository.findByUsername(request.get("username")).isPresent()){
            throw new RuntimeException("Username already exists");
        }

        AppUser user = new AppUser();
        user.setUsername(request.get("username"));
        user.setPassword(passwordEncoder.encode(request.get("password")));
        user.setRole("USER");

        userRepository.save(user);

        return "New User created";
    }
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> request){

        System.out.println("LOGIN ATTEMPT");
        System.out.println(request.get("username"));
        try{
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.get("username"),
                            request.get("password")
                    )
            );

            System.out.println("LOGIN Successful");

        }
        catch(Exception e){
            System.out.println("AUTH FAILED");

            e.printStackTrace();

            throw e;
        }


        String token = jwtService.generateToken(request.get("username"));

        return Map.of("token", token);
    }

}

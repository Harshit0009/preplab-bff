package com.preplab.bff;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.preplab.bff.response.ApiResponse;

@RestController
public class Hello {

    @GetMapping("api/v1/hello")
    public ApiResponse<String> hello() {
        return ApiResponse.success(
                "Hello from Preplab BFF!",
                "Welcome to preplab");
    }
}

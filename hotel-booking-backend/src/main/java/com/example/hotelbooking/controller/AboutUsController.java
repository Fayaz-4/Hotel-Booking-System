package com.example.hotelbooking.controller;

import com.example.hotelbooking.dto.about.AboutUsDto;
import com.example.hotelbooking.service.AboutUsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/about-us")
public class AboutUsController {

    private final AboutUsService aboutUsService;

    public AboutUsController(AboutUsService aboutUsService) {
        this.aboutUsService = aboutUsService;
    }

    @GetMapping
    public AboutUsDto getAboutUs() {
        return aboutUsService.getAboutUs();
    }
}


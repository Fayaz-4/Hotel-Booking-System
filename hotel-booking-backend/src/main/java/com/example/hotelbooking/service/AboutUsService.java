package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.about.AboutUsDto;
import com.example.hotelbooking.entity.AboutUsContent;
import com.example.hotelbooking.repository.AboutUsContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;

@Service
public class AboutUsService {

    private final AboutUsContentRepository aboutUsContentRepository;

    public AboutUsService(AboutUsContentRepository aboutUsContentRepository) {
        this.aboutUsContentRepository = aboutUsContentRepository;
    }

    @Transactional(readOnly = true)
    public AboutUsDto getAboutUs() {
        AboutUsContent content = aboutUsContentRepository.findAll()
                .stream()
                .max(Comparator.comparing(AboutUsContent::getUpdatedAt))
                .orElse(null);

        if (content == null) {
            return new AboutUsDto(
                    "About StayVibe",
                    "StayVibe helps guests discover stays with confidence.\n\nWe focus on clarity, comfort, and trust: simple search, transparent pricing, and a smooth booking journey.",
                    null
            );
        }

        return new AboutUsDto(content.getHeadline(), content.getBody(), content.getUpdatedAt());
    }
}


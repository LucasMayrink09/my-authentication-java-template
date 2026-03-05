package com.my.authentication.java.template.dto;

public record SocialUserInfo(
        String email,
        String name,
        SocialProvider provider
) {}

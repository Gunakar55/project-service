package com.humancloud.dto;

import lombok.Data;

@Data

public class CustomUserPrincipal {

    private final Long userId;
    private final String username;
    private final String role;



}
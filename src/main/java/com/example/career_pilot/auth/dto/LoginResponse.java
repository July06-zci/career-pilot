package com.example.career_pilot.auth.dto;

import java.util.List;

public record LoginResponse(String token, String username, List<String> roles) {

}

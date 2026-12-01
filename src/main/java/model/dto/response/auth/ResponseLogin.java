package model.dto.response.auth;

public record ResponseLogin(String name, String email, String role, ResponsesTokensJson tokens) { }

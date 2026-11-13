package model.dto.response.auth;

public record ResponseLogin(String name, String email, ResponsesTokensJson tokens) { }

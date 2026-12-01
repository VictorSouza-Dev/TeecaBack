package model.dto.response.auth;

public record LoginResult(ResponseLogin profile, String accessToken) { }

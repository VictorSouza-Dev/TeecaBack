package model.dto.response.auth;

/** Resultado interno do login: o perfil vira o corpo da resposta e o token vira o cookie. */
public record LoginResult(ResponseLogin profile, String accessToken) { }

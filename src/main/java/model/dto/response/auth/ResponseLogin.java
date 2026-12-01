package model.dto.response.auth;

/** Corpo da resposta do login. O token não entra aqui: vai somente no cookie httpOnly. */
public record ResponseLogin(String name, String email, String role) { }

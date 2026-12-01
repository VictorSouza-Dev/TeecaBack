package model.dto.response.auth;

// O token não entra no corpo da resposta: vai somente no cookie httpOnly.
public record ResponseLogin(String name, String email, String role) { }

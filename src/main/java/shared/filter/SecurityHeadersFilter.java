package shared.filter;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

/**
 * Mitigação de XSS (R18) na camada HTTP. Os textos são guardados como o usuário digitou e o
 * front (Angular) os escapa ao exibir por interpolação; estes headers impedem que uma resposta
 * da API, com texto controlado pelo usuário, seja interpretada pelo navegador como HTML/script
 * (abrindo a URL direto, por MIME sniffing ou dentro de um frame).
 *
 * Vale só para os recursos JAX-RS; o Swagger UI do modo dev não passa por aqui.
 */
@Provider
public class SecurityHeadersFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        var headers = response.getHeaders();

        headers.putSingle("X-Content-Type-Options", "nosniff");
        headers.putSingle("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'");
        headers.putSingle("X-Frame-Options", "DENY");
    }
}

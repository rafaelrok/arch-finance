package org.archfinance.shared;

import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

public record InternalHttp(RestClient.Builder builder, DemoAuth auth) {
    public RestClient service(String baseUrl) {
        return builder.clone().baseUrl(baseUrl).defaultHeader(DemoAuth.INTERNAL_KEY, auth.internalKey()).build();
    }

    public static <T> T read(RestClient.RequestHeadersSpec<?> request, Class<T> type) {
        try {
            T body = request.retrieve().body(type);
            if (body == null) throw new ApiFailure(HttpStatus.BAD_GATEWAY, "Resposta interna vazia.");
            return body;
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 403) {
                throw new ApiFailure(HttpStatus.FORBIDDEN, "Consentimento inválido para esta operação.");
            }
            throw new ApiFailure(HttpStatus.BAD_GATEWAY, "Falha na comunicação interna.");
        } catch (RestClientException e) {
            throw new ApiFailure(HttpStatus.BAD_GATEWAY, "Serviço interno indisponível.");
        }
    }
}

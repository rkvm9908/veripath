package com.veripath.provider.gemini;

import com.veripath.config.GeminiProperties;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

public class GeminiRestClient implements GeminiClient {

    private static final String API_KEY_HEADER = "x-goog-api-key";

    private final RestClient restClient;
    private final GeminiProperties properties;

    public GeminiRestClient(
            RestClient restClient,
            GeminiProperties properties
    ) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public Map<String, Object> generateContent(
            Map<String, Object> request
    ) {

        validateConfiguration();

        try {

            Map<String, Object> response = restClient.post()
                    .uri(
                            "/v1beta/models/{model}:generateContent",
                            properties.getModel()
                    )
                    .header(
                            API_KEY_HEADER,
                            properties.getApiKey()
                    )
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(
                            new ParameterizedTypeReference<>() {}
                    );

            if (response == null || response.isEmpty()) {
                throw GeminiProviderException.invalidResponse();
            }

            return response;

        } catch (RestClientResponseException exception) {

            HttpStatusCode status = exception.getStatusCode();

            if (status.value() == 429) {
                throw new GeminiProviderException(
                        GeminiProviderException.Reason.QUOTA_EXCEEDED,
                        "The AI provider quota is currently unavailable."
                );
            }

            if (status.value() == 401 || status.value() == 403) {
                throw new GeminiProviderException(
                        GeminiProviderException.Reason.CONFIGURATION_ERROR,
                        "The AI provider rejected the configured credentials."
                );
            }

            if (status.is5xxServerError()) {
                throw new GeminiProviderException(
                        GeminiProviderException.Reason.PROVIDER_UNAVAILABLE,
                        "The AI provider is temporarily unavailable."
                );
            }

            throw GeminiProviderException.invalidResponse();

        } catch (ResourceAccessException exception) {

            throw new GeminiProviderException(
                    GeminiProviderException.Reason.TIMEOUT,
                    "The AI provider request timed out."
            );

        } catch (RestClientException exception) {

            throw new GeminiProviderException(
                    GeminiProviderException.Reason.PROVIDER_UNAVAILABLE,
                    "The AI provider request could not be completed."
            );
        }
    }

    private void validateConfiguration() {

        if (!properties.isEnabled()) {
            throw new GeminiProviderException(
                    GeminiProviderException.Reason.DISABLED,
                    "Gemini integration is currently disabled."
            );
        }

        if (properties.getApiKey() == null
                || properties.getApiKey().isBlank()
                || properties.getModel() == null
                || !properties.getModel().matches(
                        "[a-zA-Z0-9._-]{1,100}"
                )) {

            throw new GeminiProviderException(
                    GeminiProviderException.Reason.CONFIGURATION_ERROR,
                    "Gemini provider configuration is incomplete."
            );
        }
    }
}
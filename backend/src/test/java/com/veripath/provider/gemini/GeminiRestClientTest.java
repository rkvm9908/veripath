package com.veripath.provider.gemini;

import com.veripath.config.GeminiProperties;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import java.util.Map;

class GeminiRestClientTest {

    @Test
    void shouldSendApiKeyThroughRequestHeader() {

        GeminiProperties properties = new GeminiProperties();
        properties.setEnabled(true);
        properties.setApiKey("test-only-secret");
        properties.setModel("gemini-test");

        RestClient.Builder builder = RestClient.builder()
                .baseUrl(
                        "https://generativelanguage.googleapis.com"
                );

        MockRestServiceServer server =
                MockRestServiceServer.bindTo(builder).build();

        GeminiRestClient client = new GeminiRestClient(
                builder.build(),
                properties
        );

        server.expect(
                        requestTo(
                                "https://generativelanguage.googleapis.com"
                                + "/v1beta/models/gemini-test:generateContent"
                        )
                )
                .andExpect(
                        header(
                                "x-goog-api-key",
                                "test-only-secret"
                        )
                )
                .andRespond(
                        withSuccess(
                                """
                                {
                                  "candidates": [
                                    {
                                      "content": {
                                        "parts": [
                                          {
                                            "text": "{\\"classification\\":\\"UNABLE_TO_DETERMINE\\"}"
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                                """,
                                MediaType.APPLICATION_JSON
                        )
                );

        Map<String, Object> response =
                client.generateContent(
                        Map.of("contents", java.util.List.of())
                );

        assertNotNull(response);
        assertTrue(response.containsKey("candidates"));

        server.verify();
    }

    @Test
    void shouldRejectRequestWhenGeminiIsDisabled() {

        GeminiProperties properties = new GeminiProperties();
        properties.setEnabled(false);

        GeminiRestClient client = new GeminiRestClient(
                RestClient.builder().build(),
                properties
        );

        GeminiProviderException exception = assertThrows(
                GeminiProviderException.class,
                () -> client.generateContent(Map.of())
        );

        assertEquals(
                GeminiProviderException.Reason.DISABLED,
                exception.getReason()
        );
    }
}
package com.veripath.exception;

import com.veripath.dto.ApiErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void malformedRequestBodyReturnsSafeBadRequestPayload() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/jobs/analyze");
        var response = handler.handleUnreadableBody(
                new HttpMessageNotReadableException(
                    "Malformed JSON",
                    new org.springframework.mock.http.MockHttpInputMessage(new byte[0])
                ), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(400, body.status());
        assertEquals("/api/v1/jobs/analyze", body.path());
        assertTrue(body.message().contains("invalid data"));
        assertTrue(body.fieldErrors().isEmpty());
    }

    @Test
    void unexpectedExceptionDoesNotExposeInternalMessage() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/profile");
        var response = handler.handleUnexpectedException(
                new IllegalStateException("sensitive database detail"), request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertFalse(body.message().contains("sensitive database detail"));
        assertEquals("An unexpected error occurred. Please try again later.", body.message());
    }

    @Test
    void clientResponseStatusIsPreserved() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/missing");
        var response = handler.handleResponseStatus(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Record not found", response.getBody().message());
    }
}

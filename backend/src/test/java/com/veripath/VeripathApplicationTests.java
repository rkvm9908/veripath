package com.veripath;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.veripath.controller.HealthController;

class VeripathApplicationTests {

    @Test
    void healthEndpointReturnsUpStatus() {
        var response = new HealthController().health();
        assertEquals(200, response.getStatusCode().value());
        assertEquals("UP", response.getBody().get("status"));
    }
}

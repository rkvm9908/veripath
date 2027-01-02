
package com.veripath.dto.history;

import java.time.Instant;
import java.util.UUID;

public record AiExplanationResponse(
        UUID id,
        String explanation,
        Instant createdAt
) {}

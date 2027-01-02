package com.veripath.provider.gemini;

import java.util.Map;

public interface GeminiClient {

    Map<String, Object> generateContent(
            Map<String, Object> request
    );
}
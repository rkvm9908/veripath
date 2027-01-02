
package com.veripath.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class TesterAccessPolicy {

    private final Set<String> allowedEmails;

    public TesterAccessPolicy(
            @Value("${app.access.allowed-emails:}")
            String configuredEmails
    ) {
        if (!StringUtils.hasText(configuredEmails)) {
            this.allowedEmails = Set.of();
            return;
        }

        this.allowedEmails = Arrays.stream(configuredEmails.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(email -> email.toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean isAllowed(String email) {
        if (!StringUtils.hasText(email)) {
            return false;
        }

        return allowedEmails.contains(
                email.trim().toLowerCase(Locale.ROOT)
        );
    }
}

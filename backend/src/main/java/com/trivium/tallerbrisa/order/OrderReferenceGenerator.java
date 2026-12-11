package com.trivium.tallerbrisa.order;

import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class OrderReferenceGenerator {
    private static final String PREFIX = "TB-";
    private static final int CODE_LENGTH = 8;

    public String next() {
        String code = UUID.randomUUID().toString().replace("-", "").substring(0, CODE_LENGTH);
        return PREFIX + code.toUpperCase(Locale.ROOT);
    }
}

package com.farmatrade.auth.service;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AadhaarValidationService {
    private static final int[][] D = {
            {0, 1, 2, 3, 4, 5, 6, 7, 8, 9},
            {1, 2, 3, 4, 0, 6, 7, 8, 9, 5},
            {2, 3, 4, 0, 1, 7, 8, 9, 5, 6},
            {3, 4, 0, 1, 2, 8, 9, 5, 6, 7},
            {4, 0, 1, 2, 3, 9, 5, 6, 7, 8},
            {5, 9, 8, 7, 6, 0, 4, 3, 2, 1},
            {6, 5, 9, 8, 7, 1, 0, 4, 3, 2},
            {7, 6, 5, 9, 8, 2, 1, 0, 4, 3},
            {8, 7, 6, 5, 9, 3, 2, 1, 0, 4},
            {9, 8, 7, 6, 5, 4, 3, 2, 1, 0}
    };
    private static final int[][] P = {
            {0, 1, 2, 3, 4, 5, 6, 7, 8, 9},
            {1, 5, 7, 6, 2, 8, 3, 0, 9, 4},
            {5, 8, 0, 3, 7, 9, 6, 1, 4, 2},
            {8, 9, 1, 6, 0, 4, 3, 5, 2, 7},
            {9, 4, 5, 3, 1, 2, 6, 8, 7, 0},
            {4, 2, 8, 6, 5, 7, 3, 9, 0, 1},
            {2, 7, 9, 3, 8, 0, 6, 4, 1, 5},
            {7, 0, 4, 6, 9, 1, 3, 2, 5, 8}
    };

    private final String pepper;

    public AadhaarValidationService(@Value("${aadhaar.hash.pepper:}") String pepper) {
        this.pepper = pepper;
    }

    public void validate(String aadhaar) {
        if (aadhaar == null || !aadhaar.matches("^[0-9]{12}$")) {
            throw new IllegalArgumentException("Aadhaar must contain exactly 12 digits");
        }
        if (!isVerhoeffValid(aadhaar)) {
            throw new IllegalArgumentException("Aadhaar checksum is invalid");
        }
    }

    public boolean isVerhoeffValid(String value) {
        if (value == null || !value.matches("^[0-9]+$")) {
            return false;
        }
        int checksum = 0;
        int[] digits = value.chars().map(ch -> ch - '0').toArray();
        for (int i = 0; i < digits.length; i++) {
            checksum = D[checksum][P[i % 8][digits[digits.length - i - 1]]];
        }
        return checksum == 0;
    }

    public String hash(String aadhaar) {
        validate(aadhaar);
        if (!StringUtils.hasText(pepper) || pepper.length() < 32) {
            throw new IllegalStateException("AADHAAR_HASH_PEPPER must be configured with at least 32 characters");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(pepper.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(aadhaar.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash Aadhaar", e);
        }
    }
}

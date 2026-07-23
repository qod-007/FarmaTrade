package com.farmatrade.auth;

import com.farmatrade.auth.service.AadhaarValidationService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AadhaarValidationServiceTest {
    private final AadhaarValidationService service =
            new AadhaarValidationService("test-pepper-value-with-at-least-thirty-two-chars");

    @Test
    void validatesVerhoeffChecksumForMockAadhaarFormatValue() {
        assertThat(service.isVerhoeffValid("900000000002")).isTrue();
        assertThat(service.isVerhoeffValid("911111111118")).isTrue();
    }

    @Test
    void rejectsInvalidChecksumAndFormat() {
        assertThat(service.isVerhoeffValid("900000000003")).isFalse();
        assertThat(service.isVerhoeffValid("not-aadhaar")).isFalse();

        assertThatThrownBy(() -> service.validate("900000000003"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("checksum");
        assertThatThrownBy(() -> service.validate("123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("12 digits");
    }

    @Test
    void hashesWithPepperWithoutReturningRawValue() {
        String hash = service.hash("900000000002");

        assertThat(hash).hasSize(64);
        assertThat(hash).isEqualTo(service.hash("900000000002"));
        assertThat(hash).doesNotContain("900000000002");
    }
}

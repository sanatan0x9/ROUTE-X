package com.sanatan.routex.reliability;

import com.sanatan.routex.domain.enums.CircuitState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProviderCircuitBreakerTest {

    @Test
    void opensAfterConsecutiveFailuresAndBlocksRequests() {
        ProviderCircuitBreaker cb = new ProviderCircuitBreaker(3, 60, 2);

        assertTrue(cb.allowRequest("CASHFREE"));
        cb.recordFailure("CASHFREE");
        cb.recordFailure("CASHFREE");
        assertEquals(CircuitState.CLOSED, cb.getState("CASHFREE"));

        cb.recordFailure("CASHFREE");
        assertEquals(CircuitState.OPEN, cb.getState("CASHFREE"));
        assertFalse(cb.allowRequest("CASHFREE"));
    }

    @Test
    void resetsFailuresOnSuccess() {
        ProviderCircuitBreaker cb = new ProviderCircuitBreaker(3, 60, 2);

        cb.recordFailure("PAYU");
        cb.recordFailure("PAYU");
        cb.recordSuccess("PAYU");
        cb.recordFailure("PAYU");
        assertEquals(CircuitState.CLOSED, cb.getState("PAYU"));
    }
}

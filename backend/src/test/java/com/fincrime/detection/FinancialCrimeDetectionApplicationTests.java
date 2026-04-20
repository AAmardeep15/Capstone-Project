package com.fincrime.detection;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Spring context load smoke test.
 */
@SpringBootTest
@ActiveProfiles("test")
class FinancialCrimeDetectionApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring application context starts without errors
    }
}

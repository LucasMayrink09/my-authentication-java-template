package com.my.authentication.java.template.service;

import io.github.bucket4j.Bucket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimitServiceTest {

    private RateLimitService rateLimitService;

    @BeforeEach
    void setUp() {
        rateLimitService = new RateLimitService();
    }

    @Test
    void consumeSuccessWhenWithinCapacity() {
        assertDoesNotThrow(() -> rateLimitService.consume("testKey1", 2, 60));
        assertDoesNotThrow(() -> rateLimitService.consume("testKey1", 2, 60));
    }

    @Test
    void consumeThrowsExceptionWhenCapacityExceeded() {
        rateLimitService.consume("testKey2", 1, 60);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> rateLimitService.consume("testKey2", 1, 60)
        );

        assertEquals(HttpStatus.TOO_MANY_REQUESTS.value(), exception.getStatusCode().value());
    }

    @Test
    void resolveBucketReturnsSameInstanceForSameKey() {
        Bucket firstCall = rateLimitService.resolveBucket("testKey3", 5, 60);
        Bucket secondCall = rateLimitService.resolveBucket("testKey3", 5, 60);

        assertSame(firstCall, secondCall);
    }

    @Test
    @SuppressWarnings("unchecked")
    void cleanUpExpiredBucketsRemovesOldEntries() {
        rateLimitService.resolveBucket("testKey4", 5, 60);

        Map<String, Object> buckets = (Map<String, Object>) ReflectionTestUtils.getField(rateLimitService, "buckets");
        Object wrapper = buckets.get("testKey4");

        ReflectionTestUtils.setField(wrapper, "lastAccess", Instant.now().minusSeconds(2000));
        ReflectionTestUtils.invokeMethod(rateLimitService, "cleanUpExpiredBuckets");

        assertTrue(buckets.isEmpty());
    }
}
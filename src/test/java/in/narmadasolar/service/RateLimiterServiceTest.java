package in.narmadasolar.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimiterServiceTest {

    @Test
    void enforcesPerIpWindowLimit() {
        RateLimiterService limiter = new RateLimiterService(2, 3, 15);
        assertThat(limiter.allowEnquiry("1.2.3.4")).isTrue();
        assertThat(limiter.allowEnquiry("1.2.3.4")).isTrue();
        assertThat(limiter.allowEnquiry("1.2.3.4")).isFalse();
        assertThat(limiter.allowEnquiry("5.6.7.8")).isTrue();
    }
}

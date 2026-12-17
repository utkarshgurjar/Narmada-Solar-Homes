package in.narmadasolar.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class IndianFormatTest {

    private final IndianFormat format = new IndianFormat();

    @Test
    void formatsIndianRupeeGroupingCorrectly() {
        assertThat(format.inr(500)).isEqualTo("₹500");
        assertThat(format.inr(65000)).isEqualTo("₹65,000");
        assertThat(format.inr(78000)).isEqualTo("₹78,000");
        assertThat(format.inr(new BigDecimal("130000.00"))).isEqualTo("₹1,30,000");
        assertThat(format.inr(310000)).isEqualTo("₹3,10,000");
        assertThat(format.inr(1000000)).isEqualTo("₹10,00,000");
    }
}

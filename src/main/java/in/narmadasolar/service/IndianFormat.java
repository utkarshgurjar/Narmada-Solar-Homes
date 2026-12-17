package in.narmadasolar.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component("indianFormat")
public class IndianFormat {

    public String inr(BigDecimal amount) {
        if (amount == null) {
            return "";
        }
        return inr(amount.setScale(0, RoundingMode.HALF_UP).longValue());
    }

    public String inr(Number amount) {
        if (amount == null) {
            return "";
        }
        return inr(Math.round(amount.doubleValue()));
    }

    public String inr(long amount) {
        boolean negative = amount < 0;
        long abs = Math.abs(amount);
        String digits = Long.toString(abs);
        if (digits.length() <= 3) {
            return (negative ? "-₹" : "₹") + digits;
        }
        String lastThree = digits.substring(digits.length() - 3);
        String rest = digits.substring(0, digits.length() - 3);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rest.length(); i++) {
            int posFromRight = rest.length() - i;
            sb.append(rest.charAt(i));
            if (posFromRight > 1 && posFromRight % 2 == 1) {
                sb.append(',');
            }
        }
        sb.append(',').append(lastThree);
        return (negative ? "-₹" : "₹") + sb;
    }
}

package cinex.service;

import cinex.model.Bill;
import cinex.model.Coupon;

public class BillingEngine {

    public static Bill calculate(double subtotal, Coupon coupon) {
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException("Subtotal must be finite and nonnegative");
        }
        subtotal = roundMoney(subtotal);
        Bill bill = new Bill();
        bill.setSubtotal(subtotal);

        double discount = 0;
        String code = "NONE";

        if (coupon != null && !coupon.isUsed() && !coupon.isExpired()) {
            if (coupon.isPercentage()) {
                discount = subtotal * (coupon.getDiscountValue() / 100.0);
            } else {
                discount = Math.min(coupon.getDiscountValue(), subtotal);
            }
            discount = roundMoney(Math.clamp(discount, 0, subtotal));
            code = coupon.getCode();
        }

        bill.setDiscount(discount);
        bill.setCouponUsed(code);

        double taxable = Math.max(0, subtotal - discount);
        double gst = roundMoney(taxable * Bill.GST_RATE);
        bill.setGst(gst);
        bill.setFinalAmount(roundMoney(taxable + gst));

        return bill;
    }

    public static Bill calculate(double subtotal) {
        return calculate(subtotal, null);
    }

    private static double roundMoney(double amount) {
        return java.math.BigDecimal.valueOf(amount).setScale(2, java.math.RoundingMode.HALF_UP).doubleValue();
    }
}

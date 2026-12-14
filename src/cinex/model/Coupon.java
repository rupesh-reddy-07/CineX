package cinex.model;

import java.time.LocalDateTime;

public class Coupon {

    public enum CouponType {
        MOVIE("MOVIE"), FOOD("FOOD"), ALL("ALL");

        private final String name;

        CouponType(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    private String code;
    private double discountValue;
    private boolean isPercentage;
    private CouponType type;
    private boolean isUsed;
    private LocalDateTime expiryDate;
    private String source;

    public Coupon() {
        this.isUsed = false;
        this.isPercentage = false;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public double getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(double v) {
        this.discountValue = v;
    }

    public boolean isPercentage() {
        return isPercentage;
    }

    public void setPercentage(boolean p) {
        this.isPercentage = p;
    }

    public CouponType getType() {
        return type;
    }

    public void setType(CouponType t) {
        this.type = t;
    }

    public boolean isUsed() {
        return isUsed;
    }

    public void setUsed(boolean u) {
        this.isUsed = u;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime d) {
        this.expiryDate = d;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String s) {
        this.source = s;
    }

    public boolean isExpired() {
        return expiryDate != null && !LocalDateTime.now().isBefore(expiryDate);
    }

    public String getDisplayValue() {
        return isPercentage ? (int) discountValue + "% OFF" : "Rs." + (int) discountValue + " OFF";
    }

    public String getStatus() {
        if (isUsed)
            return "USED";
        if (isExpired())
            return "EXPIRED";
        return "ACTIVE";
    }
}

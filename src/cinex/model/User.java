package cinex.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class User {

    private final String userId;
    private final String fullName;
    private final String email;
    private final String phone;
    private String password;
    private final List<Coupon> couponWallet;
    private double totalSpent;
    private boolean loggedIn;
    private int loyaltyPoints;

    public User(String fullName, String email, String phone, String password) {
        this.couponWallet = new ArrayList<>();
        this.userId = "USER" + UUID.randomUUID();
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void addLoyaltyPoints(int pts) {
        this.loyaltyPoints += pts;
    }

    public void redeemLoyaltyPoints(int pts) {
        if (pts < 0 || pts > loyaltyPoints)
            throw new IllegalArgumentException("Invalid loyalty redemption");
        loyaltyPoints -= pts;
    }

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public boolean matchesPassword(String candidate) {
        return password.equals(candidate);
    }

    public void setPassword(String pw) {
        this.password = pw;
    }

    public List<Coupon> getCouponWallet() {
        return List.copyOf(couponWallet);
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public void setLoggedIn(boolean li) {
        this.loggedIn = li;
    }

    public void addCoupon(Coupon c) {
        couponWallet.add(c);
    }

    public List<Coupon> getAvailableCoupons(Coupon.CouponType type) {
        List<Coupon> avail = new ArrayList<>();
        for (Coupon c : couponWallet) {
            if (!c.isUsed() && !c.isExpired()) {
                if (type == null || c.getType() == Coupon.CouponType.ALL || c.getType() == type) {
                    avail.add(c);
                }
            }
        }
        return avail;
    }

    public int getActiveCouponCount() {
        int count = 0;
        for (Coupon c : couponWallet) {
            if (!c.isUsed() && !c.isExpired())
                count++;
        }
        return count;
    }

    public void addSpending(double amount) {
        this.totalSpent += amount;
    }
}

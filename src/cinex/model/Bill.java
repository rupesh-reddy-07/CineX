package cinex.model;

public class Bill {

    public static final double GST_RATE = 0.05;

    private String billId;
    private double subtotal;
    private double discount;
    private double gst;
    private double finalAmount;
    private String couponUsed;

    public Bill() {
        this.billId = "BILL" + java.util.UUID.randomUUID();
        this.couponUsed = "NONE";
    }

    public String getBillId() {
        return billId;
    }

    public void setBillId(String id) {
        this.billId = id;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double s) {
        this.subtotal = s;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double d) {
        this.discount = d;
    }

    public double getGst() {
        return gst;
    }

    public void setGst(double g) {
        this.gst = g;
    }

    public double getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(double f) {
        this.finalAmount = f;
    }

    public String getCouponUsed() {
        return couponUsed;
    }

    public void setCouponUsed(String c) {
        this.couponUsed = c;
    }
}

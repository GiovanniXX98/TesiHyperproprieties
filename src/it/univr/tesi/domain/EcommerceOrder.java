package it.univr.tesi.domain;

public class EcommerceOrder {
    public final int orderId;
    public final String storeCode;

    public EcommerceOrder(int id, String code) {

        this.orderId = id;
        this.storeCode = code;

    }

    @Override
    public String toString() {
        return "Order(" + orderId + ", " + storeCode + ")";
    }
}

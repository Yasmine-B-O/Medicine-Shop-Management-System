package model;

public class CartItem {
    private Medicine medicine;
    private int quantity;
    private long totalPrice;

    public CartItem(Medicine medicine, int quantity) {
        this.medicine = medicine;
        this.quantity = quantity;
        this.totalPrice = medicine.getPrice() * quantity;
    }

    public Medicine getMedicine() { return medicine; }
    public int getQuantity() { return quantity; }
    public long getTotalPrice() { return totalPrice; }
}
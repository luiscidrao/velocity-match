package com.velocitymatch.model;

public class Order {

    private long id;
    private long price;
    private long quantity;
    private OrderSide side;

    public void set(long id, long price, long quantity, OrderSide side) {
        this.id = id;
        this.price = price;
        this.quantity = quantity;
        this.side = side;
    }

    public long getId() {
        return id;
    }

    public long getPrice() {
        return price;
    }

    public long getQuantity() {
        return quantity;
    }

    public OrderSide getSide() {
        return side;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }
}
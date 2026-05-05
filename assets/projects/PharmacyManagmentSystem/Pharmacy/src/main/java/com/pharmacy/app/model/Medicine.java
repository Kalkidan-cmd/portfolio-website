package com.pharmacy.app.model;

public class Medicine {
    private Long id;
    private String name;
    private String gram;
    private String description;
    private double price;
    private int stock;

    public Medicine(String name, double price, int stock) {
        this(null, name, "", "", price, stock);
    }

    public Medicine(Long id, String name, double price, int stock) {
        this(id, name, "", "", price, stock);
    }

    public Medicine(String name, String description, double price, int stock) {
        this(null, name, "", description, price, stock);
    }

    public Medicine(String name, String gram, String description, double price, int stock) {
        this(null, name, gram, description, price, stock);
    }

    public Medicine(Long id, String name, String description, double price, int stock) {
        this(id, name, "", description, price, stock);
    }

    public Medicine(Long id, String name, String gram, String description, double price, int stock) {
        this.id = id;
        this.name = name;
        this.gram = gram;
        this.description = description;
        this.price = price;
        this.stock = stock;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getGram() {
        return gram;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setGram(String gram) {
        this.gram = gram;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}

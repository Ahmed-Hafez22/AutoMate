package com.example.automate;

public class Product {
    private String itemId, name, price, carBrand, carModel, imageBase64;
    private int stock;

    public Product() {}

    public Product(String itemId, String name, String price, String carBrand, String carModel, int stock, String imageBase64) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.carBrand = carBrand;
        this.carModel = carModel;
        this.stock = stock;
        this.imageBase64 = imageBase64;
    }

    public String getItemId() {return itemId;}
    public String getName() {return name;}
    public String getPrice() {return price;}
    public int getStock() {return stock;}
    public String getCarBrand() {return carBrand;};
    public String getCarModel() {return carModel;};
    public String getImageBase64() {return imageBase64;}
}

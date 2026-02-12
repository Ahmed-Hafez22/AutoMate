package com.example.automate;

public class CartItem {
    private String documentId;
    private String name;
    private Object price;
    private int quantity;
    private String imageBase64;

    public CartItem() {
    }

    public CartItem(String name, Object price, int quantity, String imageBase64) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.imageBase64 = imageBase64;
    }

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() {
        if (price instanceof Double) {
            return (Double) price;
        } else if (price instanceof Long) {
            return ((Long) price).doubleValue();
        } else if (price instanceof String) {
            try {
                String cleanPrice = ((String) price).replaceAll("[^0-9.]", "");
                return Double.parseDouble(cleanPrice);
            } catch (NumberFormatException e) {
                return 0.0;
            }
        }
        return 0.0;
    }

    // Setters
    public void setPrice(Object price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getImageBase64() { return imageBase64; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }
}
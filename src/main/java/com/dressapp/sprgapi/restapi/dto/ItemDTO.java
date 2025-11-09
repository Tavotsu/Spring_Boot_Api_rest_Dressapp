package com.dressapp.sprgapi.restapi.dto;

public class ItemDTO {

    private Integer productId;
    private int cantidad;
    
    // Constructor

    public ItemDTO() {
    }

    public ItemDTO(Integer productId, int cantidad) {
        this.productId = productId;
        this.cantidad = cantidad;
    }

    // Getters y Setters
    public Integer getProductId() {
        return productId;
    }
    
    public void setProductId(Integer productId) {
        this.productId = productId;
    }
    
    public int getCantidad() {
        return cantidad;
    }
    
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}

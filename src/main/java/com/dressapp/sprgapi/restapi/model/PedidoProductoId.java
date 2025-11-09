package com.dressapp.sprgapi.restapi.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PedidoProductoId implements Serializable {

    private int pedidoId;
    private int productId;

    // Constructores

    public PedidoProductoId() {
    }

    public PedidoProductoId(int pedidoId, int productId) {
        this.pedidoId = pedidoId;
        this.productId = productId;
    }

    // Getters & Setters

    public int getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(int pedidoId) {
        this.pedidoId = pedidoId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    // Maneja varios objetos
    // Por ej en este caso verifica si pedidoId ya existe y si es igual, lo mismo con productId
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        PedidoProductoId that = (PedidoProductoId) o;
        return Objects.equals(pedidoId, that.pedidoId) &&
                Objects.equals(productId, that.productId);
    }

    // Genera un "UUID" a cada valor (por ej: a pedidoId 1 -> h32fv2c231)
    @Override
    public int hashCode() {
        return Objects.hash(pedidoId, productId);
    }
}
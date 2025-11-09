package com.dressapp.sprgapi.restapi.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedido_producto")
public class PedidoProducto{
    
    @EmbeddedId
    private PedidoProductoId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("pedidoId") 
    @JoinColumn(name = "pedido_id")
    @JsonIgnore
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("productId") 
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false)
    private int cantidad;
    
    // Constructores

    public PedidoProducto() {}

    public PedidoProducto(Pedido pedido, Product product, int cantidad) {
        this.pedido = pedido;
        this.product = product;
        this.cantidad = cantidad;
        this.id = new PedidoProductoId(pedido.getId(), product.getId());
    }

    // Getters & Setters

    public PedidoProductoId getId() {
        return id;
    }

    public void setId(PedidoProductoId id) {
        this.id = id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
        if (this.product != null && pedido != null) {
            this.id = new PedidoProductoId(pedido.getId(), this.product.getId());
        }
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
        if (this.pedido != null && product != null) {
            this.id = new PedidoProductoId(this.pedido.getId(), product.getId());
        }
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}

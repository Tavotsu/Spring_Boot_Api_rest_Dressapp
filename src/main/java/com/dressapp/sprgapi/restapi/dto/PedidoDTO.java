package com.dressapp.sprgapi.restapi.dto;

import java.util.List;
/*
    Este archivo es un DTO(Data Transfer Object)
    Sirve como una Link table(SQL)
    Hecho por Gustavo Santana
*/
public class PedidoDTO {

    private String nombre;
    private int categoria;
    private double precio;
    private String descripcion;
    private Integer usuarioId;
    private List<ItemDTO> items;

    // Getters y Setters para PedidoDTO 

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCategoria() {
        return categoria;
    }

    public void setCategoria(int categoria) {
        this.categoria = categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    // Getter y Setter para la nueva lista de items
    public List<ItemDTO> getItems() {
        return items;
    }

    public void setItems(List<ItemDTO> items) {
        this.items = items;
    }
}

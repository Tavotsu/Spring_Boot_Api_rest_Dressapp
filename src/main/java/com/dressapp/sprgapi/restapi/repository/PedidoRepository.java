package com.dressapp.sprgapi.restapi.repository;

//Hecho por Matias Caileo

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dressapp.sprgapi.restapi.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    
    List<Pedido> findByCategoriaId(int categoriaId);
    
}



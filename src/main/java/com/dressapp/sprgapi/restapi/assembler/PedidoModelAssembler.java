package com.dressapp.sprgapi.restapi.assembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.dressapp.sprgapi.restapi.controller.PedidoController;
import com.dressapp.sprgapi.restapi.model.Pedido;

@Component
public class PedidoModelAssembler implements RepresentationModelAssembler<Pedido, EntityModel<Pedido>> {

    @Override
    @org.springframework.lang.NonNull
    public EntityModel<Pedido> toModel(@org.springframework.lang.NonNull Pedido pedido) {
        return EntityModel.of(pedido,
            linkTo(methodOn(PedidoController.class).getPedidoById(pedido.getId())).withSelfRel(),
            linkTo(methodOn(PedidoController.class).getAllPedidos()).withRel("pedidos")
        );
    }
}

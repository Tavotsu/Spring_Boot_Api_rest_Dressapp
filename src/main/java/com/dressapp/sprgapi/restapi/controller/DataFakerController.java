package com.dressapp.sprgapi.restapi.controller;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dressapp.sprgapi.restapi.service.DataFakerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/datafaker")
@Tag(name = "DataFaker", description = "API para generar datos de prueba")
public class DataFakerController {

    @Autowired
    private DataFakerService dataFakerService;

    @Operation(summary = "Generar datos falsos", 
               description = "Genera datos de prueba para todas las entidades (roles, usuarios, productos, etc.)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Datos generados exitosamente"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/generar")
    public ResponseEntity<Map<String, String>> generarDatos() {
        try {
            dataFakerService.generarDatosFalsos();
            
            Map<String, String> response = new HashMap<>();
            response.put("mensaje", "Datos falsos generados exitosamente");
            response.put("estado", "success");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("mensaje", "Error al generar datos: " + e.getMessage());
            errorResponse.put("estado", "error");
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    @Operation(summary = "Limpiar todos los datos", 
               description = "Elimina todos los datos de prueba de la base de datos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Datos eliminados exitosamente"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/limpiar")
    public ResponseEntity<Map<String, String>> limpiarDatos() {
        try {
            dataFakerService.limpiarDatos();
            
            Map<String, String> response = new HashMap<>();
            response.put("mensaje", "Todos los datos han sido eliminados");
            response.put("estado", "success");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("mensaje", "Error al limpiar datos: " + e.getMessage());
            errorResponse.put("estado", "error");
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    @Operation(summary = "Regenerar datos", 
               description = "Limpia todos los datos existentes y genera nuevos datos de prueba")
    @PostMapping("/regenerar")
    public ResponseEntity<Map<String, String>> regenerarDatos() {
        try {
            dataFakerService.limpiarDatos();
            dataFakerService.generarDatosFalsos();
            
            Map<String, String> response = new HashMap<>();
            response.put("mensaje", "Datos regenerados exitosamente");
            response.put("estado", "success");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("mensaje", "Error al regenerar datos: " + e.getMessage());
            errorResponse.put("estado", "error");
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}


package com.dressapp.sprgapi.restapi.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.dressapp.sprgapi.restapi.repository.UserRepository;
import com.dressapp.sprgapi.restapi.service.DataFakerService;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private DataFakerService dataFakerService;

    @Autowired
    private UserRepository userRepository; 

    @Override
    public void run(String... args) throws Exception {
        // Comprueba si no hay usuarios
        if (userRepository.count() == 0) {
            System.out.println(">>> No se encontraron datos. Iniciando la generación de datos de prueba...");
            dataFakerService.generarDatosFalsos();
            System.out.println(">>> Generación de datos de prueba completada exitosamente.");
        } else {
            System.out.println(">>> La base de datos ya contiene datos. Se omitió la generación de datos de prueba.");
        }
    }
}
package com.mycompany.imperiumcross;

import com.mycompany.imperiumcross.model.Roles;
import com.mycompany.imperiumcross.repository.RolRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ImperiumcrossApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImperiumcrossApplication.class, args);
    }

    @Bean
    public CommandLineRunner initialData(RolRepository rolRepository) {

        return args -> {
            if (rolRepository.count() == 0) {

                Roles admin = new Roles();
                admin.setNombreRol("ADMINISTRADOR");

                Roles cliente = new Roles();
                cliente.setNombreRol("CLIENTE");

                Roles registrador = new Roles();
                registrador.setNombreRol("REGISTRADOR");

                rolRepository.save(admin);
                rolRepository.save(cliente);
                rolRepository.save(registrador);

                System.out.println("✔ Roles iniciales creados: ADMINISTRADOR, CLIENTE, REGISTRADOR");
            }

            System.out.println("✔ Inicio correcto.");
        };
    }
}

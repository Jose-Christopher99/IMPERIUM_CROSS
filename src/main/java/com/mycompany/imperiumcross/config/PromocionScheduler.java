package com.mycompany.imperiumcross.config;

import com.mycompany.imperiumcross.service.PromocionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PromocionScheduler {

    private final PromocionService promocionService;

    public PromocionScheduler(PromocionService promocionService) {
        this.promocionService = promocionService;
    }

    @Scheduled(cron = "0 5 0 * * *")
    public void actualizarPromociones() {
        promocionService.actualizarEstadosAutomaticamente();
        System.out.println("✔ Promociones actualizadas automáticamente.");
    }
}

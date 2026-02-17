package com.muneco.bot;

import com.muneco.bot.service.EconomicCalendarService;
import com.muneco.bot.service.HighImpactEventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ejemplo de uso del módulo de Calendario Económico.
 */
public class EconomicCalendarDemo {
    private static final Logger logger = LoggerFactory.getLogger(EconomicCalendarDemo.class);

    public static void main(String[] args) {
        // 1. Configuración de la API Key (placeholder o variable de entorno)
        // Se puede pasar por aquí o dejar que el servicio la tome de TE_API_KEY
        String apiKey = "TE_API_KEY"; // REEMPLAZAR CON TU API KEY REAL
        String timezone = "America/New_York";

        // 2. Crear instancia del servicio
        EconomicCalendarService calendarService = new EconomicCalendarService(apiKey, timezone);

        // 3. Registrar un listener para eventos de alto impacto
        HighImpactEventListener traderAlert = event -> {
            logger.info("--------------------------------------------------");
            logger.info("¡ALERTA DE TRADING! Evento Detectado:");
            logger.info("Evento: {}", event.getEventName());
            logger.info("País: {}", event.getCountry());
            logger.info("Impacto: ALTO (3)");
            logger.info("Fecha/Hora: {} {}", event.getDate(), event.getTime());
            logger.info("--------------------------------------------------");

            // Simulación de acciones de trading
            pauseTrading();
            adjustRisk();
        };

        calendarService.registerListener(traderAlert);

        // 4. Iniciar monitoreo
        // Polling cada 60 segundos, Alerta si el evento es en los próximos 60 minutos
        calendarService.startMonitoring(60, 60);

        logger.info("Módulo de monitoreo iniciado. Presiona Ctrl+C para terminar.");

        // Mantener el hilo activo para el ejemplo
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            logger.info("Demo terminada.");
            calendarService.stopMonitoring();
        }
    }

    private static void pauseTrading() {
        logger.warn("[ACCION] Pausando nuevas entradas de trading debido a evento inminente.");
    }

    private static void adjustRisk() {
        logger.warn("[ACCION] Ajustando Stop Loss y niveles de riesgo para posiciones abiertas.");
    }
}

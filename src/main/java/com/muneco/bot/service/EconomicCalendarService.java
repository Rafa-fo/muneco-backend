package com.muneco.bot.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muneco.bot.model.EconomicEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Servicio para conectarse a la API de Trading Economics y monitorear eventos
 * del calendario económico.
 */
public class EconomicCalendarService {
    private static final Logger logger = LoggerFactory.getLogger(EconomicCalendarService.class);
    private static final String BASE_URL = "https://api.tradingeconomics.com/calendar";

    private final String apiKey;
    private final String timezone;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final List<HighImpactEventListener> listeners = new CopyOnWriteArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "economic-calendar-monitor");
        t.setDaemon(true);
        return t;
    });

    /**
     * Constructor que permite inyectar la API Key.
     * 
     * @param apiKey   API Key de Trading Economics.
     * @param timezone Zona horaria deseada (ej. "America/New_York").
     */
    public EconomicCalendarService(String apiKey, String timezone) {
        this.apiKey = (apiKey == null || apiKey.isEmpty()) ? System.getenv("TE_API_KEY") : apiKey;
        this.timezone = (timezone == null || timezone.isEmpty()) ? "UTC" : timezone;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();

        if (this.apiKey == null || this.apiKey.isEmpty()) {
            logger.warn("TE_API_KEY no encontrada en constructor ni variable de entorno. La API retornará error.");
        }
    }

    /**
     * Consulta eventos de alto impacto para las próximas 24 horas.
     */
    public List<EconomicEvent> getUpcomingHighImpactEvents() {
        try {
            // Consulta HOY y MAÑANA para cubrir las próximas 24 horas
            String url = String.format("%s?c=%s&importance=3", BASE_URL, apiKey);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                logger.error("Error en API de Trading Economics: HTTP {} - {}", response.statusCode(), response.body());
                return List.of();
            }

            List<EconomicEvent> events = objectMapper.readValue(response.body(), new TypeReference<>() {
            });

            // Filtrar eventos en el rango de tiempo deseado (Próximas 24 horas)
            Instant now = Instant.now();
            Instant tomorrow = now.plus(Duration.ofHours(24));

            return events.stream()
                    .filter(e -> {
                        // Usar la zona horaria configurada para el cálculo
                        Instant eventInstant = e.getDate().atTime(e.getTime()).atZone(ZoneId.of(timezone)).toInstant();
                        return eventInstant.isAfter(now) && eventInstant.isBefore(tomorrow);
                    })
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error al obtener eventos del calendario económico", e);
            return List.of();
        }
    }

    /**
     * Retorna true si hay un evento de alto impacto dentro de los próximos X
     * minutos.
     */
    public boolean hasHighImpactEventWithinMinutes(int minutes) {
        List<EconomicEvent> upcoming = getUpcomingHighImpactEvents();
        Instant now = Instant.now();
        Instant limit = now.plus(Duration.ofMinutes(minutes));

        return upcoming.stream().anyMatch(e -> {
            Instant eventInstant = e.getDate().atTime(e.getTime()).atZone(ZoneId.of(timezone)).toInstant();
            return eventInstant.isAfter(now) && eventInstant.isBefore(limit);
        });
    }

    /**
     * Registra un listener para eventos de alto impacto.
     */
    public void registerListener(HighImpactEventListener listener) {
        listeners.add(listener);
    }

    /**
     * Inicia el monitoreo periódico del calendario.
     * 
     * @param checkIntervalSeconds Intervalo entre consultas a la API.
     * @param alertWindowMinutes   Ventana de tiempo previa para alertar.
     */
    public void startMonitoring(int checkIntervalSeconds, int alertWindowMinutes) {
        logger.info("Iniciando monitoreo de calendario económico (Poll: {}s, Window: {}m)", checkIntervalSeconds,
                alertWindowMinutes);

        scheduler.scheduleWithFixedDelay(() -> {
            try {
                List<EconomicEvent> highImpactEvents = getUpcomingHighImpactEvents();
                Instant now = Instant.now();
                Instant alertLimit = now.plus(Duration.ofMinutes(alertWindowMinutes));

                for (EconomicEvent event : highImpactEvents) {
                    Instant eventInstant = event.getDate().atTime(event.getTime()).atZone(ZoneId.of("UTC")).toInstant();

                    // Si el evento está dentro de la ventana de alerta, notificar
                    if (eventInstant.isAfter(now) && eventInstant.isBefore(alertLimit)) {
                        logger.warn("¡ALERTA! Evento de alto impacto inminente: {}", event.getEventName());
                        notifyListeners(event);
                    }
                }
            } catch (Exception e) {
                logger.error("Error en tarea de monitoreo de calendario", e);
            }
        }, 0, checkIntervalSeconds, TimeUnit.SECONDS);
    }

    private void notifyListeners(EconomicEvent event) {
        for (HighImpactEventListener listener : listeners) {
            try {
                listener.onHighImpactEvent(event);
            } catch (Exception e) {
                logger.error("Error al notificar listener", e);
            }
        }
    }

    public void stopMonitoring() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}

package com.muneco.bot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Representa un evento económico del calendario de Trading Economics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class EconomicEvent {

    @JsonProperty("CalendarId")
    private String calendarId;

    @JsonProperty("Event")
    private String eventName;

    @JsonProperty("Country")
    private String country;

    @JsonProperty("Date")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDate date;

    // Trading Economics API often provides Date as a full ISO string.
    // We'll extract LocalTime from it or handle separate time if available.
    @JsonProperty("UTC")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalTime time;

    @JsonProperty("Importance")
    private Integer importance;

    @JsonProperty("Actual")
    private String actual;

    @JsonProperty("Forecast")
    private String forecast;

    @JsonProperty("Previous")
    private String previous;

    @JsonProperty("Unit")
    private String unit;

    /**
     * Helper para verificar si es de alto impacto (Importance = 3)
     */
    public boolean isHighImpact() {
        return importance != null && importance == 3;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s (Imp: %d) | Actual: %s | Forecast: %s | Prev: %s",
                country, date, eventName, importance, actual, forecast, previous);
    }
}

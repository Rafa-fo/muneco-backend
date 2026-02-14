package com.muneco.bot.model;

import lombok.Data;
import lombok.Builder;
import java.time.LocalDateTime;

@Data
@Builder
public class Position {
    private String symbol; // Option symbol
    private String underlying; // e.g., AAPL
    private String type; // CALL / PUT
    private double entryPrice;
    private double maxPriceReached;
    private int quantity;
    private LocalDateTime openTime;

    public double calculateProfitPercentage(double currentPrice) {
        return ((currentPrice - entryPrice) / entryPrice) * 100.0;
    }
}

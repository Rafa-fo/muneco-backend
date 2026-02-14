package com.muneco.bot.model;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class OptionContract {
    private String symbol; // e.g., AAPL 240517C00190000
    private String underlying; // AAPL
    private String type; // CALL / PUT
    private double strike;
    private String expiration; // e.g., 2024-05-17
    private double lastPrice;
    private double delta;
    private long volume;
    private double bid;
    private double ask;
}

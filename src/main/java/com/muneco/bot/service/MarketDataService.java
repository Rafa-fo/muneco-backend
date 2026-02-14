package com.muneco.bot.service;

import com.muneco.bot.model.Bar;
import java.util.List;

public interface MarketDataService {
    List<Bar> getHistoricalData(String ticker, String timeframe, int limit);

    Bar getLatestBar(String ticker, String timeframe);
}

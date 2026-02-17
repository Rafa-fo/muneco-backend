package com.muneco.bot.service;

import com.muneco.bot.model.EconomicEvent;

/**
 * Interfaz para reaccionar a eventos de alto impacto.
 */
@FunctionalInterface
public interface HighImpactEventListener {
    /**
     * Se llama cuando se detecta un evento de alto impacto.
     * 
     * @param event El evento detectado.
     */
    void onHighImpactEvent(EconomicEvent event);
}

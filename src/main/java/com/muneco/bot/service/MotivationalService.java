package com.muneco.bot.service;

import org.springframework.stereotype.Service;
import java.util.Random;

@Service
public class MotivationalService {
    private final String[] SUCCESS_MESSAGES = {
            "Muñeco: Esta entrada fue digna de un trader de élite. Gestión impecable.",
            "Muñeco: Tu paciencia ha dado sus frutos. Sigue el plan.",
            "Muñeco: Operativa profesional detectada. ¡Felicidades!"
    };

    private final String[] STOP_MESSAGES = {
            "Muñeco: Detenerse a tiempo es lo que separa a los amateurs de los profesionales. Excelente disciplina.",
            "Muñeco: El mercado siempre estará ahí mañana. Tu capital es tu herramienta, protégelo."
    };

    private final String[] RECOVERY_MESSAGES = {
            "Muñeco: Las pérdidas controladas son parte del juego. Tu consistencia te llevará lejos.",
            "Muñeco: Disciplina ante la adversidad, eso define a un trader de éxito."
    };

    public String getMessage(String context) {
        Random rand = new Random();
        return switch (context) {
            case "SUCCESS" -> SUCCESS_MESSAGES[rand.nextInt(SUCCESS_MESSAGES.length)];
            case "STOP" -> STOP_MESSAGES[rand.nextInt(STOP_MESSAGES.length)];
            default -> RECOVERY_MESSAGES[rand.nextInt(RECOVERY_MESSAGES.length)];
        };
    }
}

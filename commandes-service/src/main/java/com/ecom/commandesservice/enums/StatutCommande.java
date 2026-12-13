package com.ecom.commandesservice.enums;

/** Cycle de vie : EN_ATTENTE_CLIENT → EN_ATTENTE_STOCK → CONFIRMEE, ou ANNULEE. */
public enum StatutCommande {
    EN_ATTENTE_CLIENT,
    EN_ATTENTE_STOCK,
    CONFIRMEE,
    ANNULEE;

    /** Rang d'avancement dans le cycle de vie ; un fait plus ancien ne peut pas le faire reculer. */
    public int rang() {
        return switch (this) {
            case EN_ATTENTE_CLIENT -> 0;
            case EN_ATTENTE_STOCK -> 1;
            case CONFIRMEE -> 2;
            case ANNULEE -> 3;
        };
    }
}

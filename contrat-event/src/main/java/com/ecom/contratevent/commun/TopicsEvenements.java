package com.ecom.contratevent.commun;

/** Les sept noms de topics imposes (Sec.4.1) : le contrat entre services. */
public final class TopicsEvenements {

    public static final String COMMANDE_CREE = "commande.cree";
    public static final String COMMANDE_CLIENT_VALIDEE = "commande.client.validee";
    public static final String COMMANDE_CLIENT_REFUSEE = "commande.client.refusee";
    public static final String COMMANDE_PRODUIT_RESERVEE = "commande.produit.reservee";
    public static final String COMMANDE_PRODUIT_REFUSEE = "commande.produit.refusee";
    public static final String COMMANDE_CONFIRMEE = "commande.confirmee";
    public static final String COMMANDE_ANNULEE = "commande.annulee";

    private TopicsEvenements() {
    }
}

package com.ecom.commandesservice.util;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * LIVRABLE V8.0 Sec.8.7 : publier apres le commit, jamais dans la transaction. Un message
 * publie dedans peut annoncer un fait qu'un rollback annule juste apres.
 */
public final class TransactionUtils {

    private TransactionUtils() {
    }

    public static void afterCommit(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        action.run();
                    }
                }
        );
    }
}

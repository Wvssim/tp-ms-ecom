# TP V8.0 — Saga chorégraphiée : rendu

Dépôt : https://github.com/Wvssim/tp-ms-ecom — branche `saga-v8` (partie du tag `v7.0`).

## Livraison, une étape par commit

| Étape | Commit | Contenu |
|---|---|---|
| 1 | `3736a54` | Module Maven pur `contrat-event` (7 événements, enveloppe, payload) + dépendance dans les 4 services |
| 2 | (cluster) | 7 topics créés (3 partitions, rf=1, `--if-not-exists`) — vérifiés par `--list` |
| 3 | `aa95de8` | Retrait de l'ancien flux de notification (`NotificationEmailRequestedEvent`, publisher, consumer, clé `app.kafka.topic.notification`) |
| 4+5 | `78caf03` | Chorégraphie complète : producteurs/consommateurs des 4 services, transition SQL conditionnelle, 202 + `Location`, compensation (libération idempotente) |
| fix | `0147a19` | `CommandePayload.dateCommande` en `String` ISO-8601 (bug trouvé au test 1, voir plus bas) |
| fix | `c3a66b8` | Bornage des timeouts du producteur (`max.block.ms`, `request/delivery.timeout.ms`) — piège T4 |

## Tests de validation (§9) — résultats

| Test | Scénario | Résultat observé |
|---|---|---|
| **Test 1** nominal | client 1, produit 6 ×2 | `POST` → **202** `EN_ATTENTE_CLIENT` (prix `null`) ; puis **CONFIRMEE**, `prixUnitaire` 99.99, `sousTotal`/`prixTotal` 199.98 ; stock 40 → 38 ; e-mail « Commande n° 33 confirmée » reçu dans Mailpit |
| **Test 2** stock refusé | client 1, produit 1 (stock 0) | **ANNULEE** ; stock inchangé (0) ; aucun e-mail |
| **Test 3** client refusé | client 3 (`etat=0`) | **ANNULEE** ; aucun message `commande.produit.*` ; stock du produit 6 non touché ; aucun e-mail |
| **T1** rejeu | republication du même `commande.client.validee` (même `eventId`) | statut inchangé **CONFIRMEE** ; stock inchangé (39) → pas de double réservation (contrainte d'unicité sur `commande_id`) |
| **Test 4** libération | `commande.annulee` publié à la main (Kafka UI) sur la commande 33 (CONFIRMEE) | **ANNULEE** ; stock recrédité 36 → 38 ; **aucune republication** par `commandes-service` : exactement 3 messages sur `commande.annulee` (clés 34, 35 et mon message manuel 33) |
| **T3** reprise | `notification-service` arrêté, commande passée | commande **CONFIRMEE** immédiatement ; e-mail « Commande n° 67 confirmée » envoyé au redémarrage, sans renvoi des précédents |
| **T4** perte | `docker stop kafka`, commande passée | **202 en 12 ms** (pas de blocage) ; commande 68 figée en `EN_ATTENTE_CLIENT` ; log `ERROR` « Echec de publication sur commande.cree pour commandeId=68 » ; après `docker start kafka`, le système repart (commande 69 CONFIRMEE) mais la 68 reste figée |

Captures (aussi réunies dans le PDF `Rendu-TP-V8.0.pdf`) : `docs/captures-v8.0/` — `mailpit-emails.jpg`, `kafka-ui-commande.confirmee.jpg` (clé = `commandeId`), `kafka-ui-commande.annulee.jpg`.

## Bug trouvé et corrigé grâce aux tests réels

Au test 1 la commande passait CONFIRMEE mais **aucun e-mail** n'arrivait : `notification-service` échouait à désérialiser `commande.confirmee`
(`Java 8 date/time type java.time.Instant not supported by default`). `CommandePayload.dateCommande` était un `Instant` ;
le `JsonDeserializer` Kafka de ce service n'a pas le module JSR-310. Correction : `String` ISO-8601, comme
`occurredAt` de l'enveloppe (commit `0147a19`). Après correction, le message en attente a été rejoué et l'e-mail est parti.

## Limites connues de V8.0 (traitées par V8.1)

- **T4** : un événement perdu après commit n'est jamais republié (commande 68 figée) → outbox transactionnelle.
- **Double effet** : rejouer `commande.confirmee` renverrait un second e-mail → journal des faits traités (inbox).
- Le `data.sql` de `catalogue-service` (`MERGE`) réinitialise le stock à chaque redémarrage (observé : 37 → 40) → amorçage idempotent prévu en V8.1.
- Le nombre exact de lignes `reservation` n'a pas été lu en base (H2 fichier verrouillé par le service) : l'unicité est établie par la contrainte `commande_id` et par l'invariance du stock au rejeu.

## Transposition au projet de l'équipe (non évaluée)

Non traitée dans cette séance, conformément à l'énoncé (§11).

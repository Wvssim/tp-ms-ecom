# Rendu TP V8.0 - Saga chorégraphiée

Wassim Lazim - 5IDSI, EMSI - J2EE Avancée - M. Salim KHALIL - 2026-2027

Branche `saga-v8`, créée à partir du tag `v7.0`. Le PDF `Rendu-TP-V8.0.pdf` contient la même chose avec les captures.

## Ce que j'ai fait

- Étape 1 (3736a54) : module `contrat-event` (7 événements, enveloppe, payload), ajouté aux 4 services.
- Étape 2 : création des 7 topics Kafka (3 partitions), vérifiés avec `--list`.
- Étape 3 (aa95de8) : suppression de l'ancien flux de notification.
- Étapes 4 et 5 (78caf03) : producteurs et consommateurs des 4 services, passage à 202, compensation à l'annulation.
- Corrections après mes tests : 0147a19 (type de `dateCommande`) et c3a66b8 (délais du producteur Kafka).

## Mes tests

| Test | Ce que j'ai fait | Ce que j'ai obtenu |
|---|---|---|
| Test 1 : cas normal | Client 1, produit 6, quantité 2 | 202 `EN_ATTENTE_CLIENT`, puis `CONFIRMEE` (total 199.98), stock 40 à 38, e-mail dans Mailpit |
| Test 2 : stock refusé | Client 1, produit 1 (stock 0) | `ANNULEE`, stock inchangé, pas d'e-mail |
| Test 3 : client refusé | Client 3 (etat = 0) | `ANNULEE`, aucun message produit, stock intact, pas d'e-mail |
| T1 : rejeu | Même `commande.client.validee` renvoyé (même eventId) | Statut `CONFIRMEE` et stock à 39 inchangés, pas de deuxième réservation |
| Test 4 : libération | `commande.annulee` publié à la main sur la commande 33 | `ANNULEE`, stock de 36 à 38, seulement 3 messages sur `commande.annulee` (pas de republication) |
| T3 : reprise | `notification-service` arrêté puis commande passée | Commande confirmée tout de suite, e-mail de la 67 envoyé au redémarrage |
| T4 : perte | Kafka arrêté puis commande passée | 202 en 12 ms, commande 68 bloquée en `EN_ATTENTE_CLIENT`, erreur dans les logs, la 69 passe après le redémarrage de Kafka |

Captures dans `docs/captures-v8.0/`.

## Un problème rencontré

Au premier test la commande passait à `CONFIRMEE` mais l'e-mail n'arrivait jamais. Les logs de `notification-service` montraient qu'il ne pouvait pas lire `commande.confirmee` : `dateCommande` était un `Instant`, que Jackson ne lit pas sans module supplémentaire. Je l'ai remplacé par une `String` ISO-8601, comme `occurredAt`, et l'e-mail est parti.

## Remarques

- T4 : la commande 68 est perdue pour de bon, c'est ce que l'outbox de V8.1 doit régler.
- Rejouer un `commande.confirmee` enverrait un deuxième e-mail, à régler avec la table des événements traités de V8.1.
- Le stock de `catalogue-service` revient à sa valeur de départ à chaque redémarrage (`data.sql`).
- Je n'ai pas lu directement la table `reservation` (base H2 verrouillée pendant que le service tourne), je me suis basé sur le stock qui ne bouge pas au rejeu.

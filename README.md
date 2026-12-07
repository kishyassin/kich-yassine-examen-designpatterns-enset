# Examen Design Patterns — Système d'Expédition de Colis

Modélisation et implémentation en Java d'un système de préparation, d'estimation de coût et de suivi des expéditions de colis entre sites logistiques, avec **AspectJ (AOP)** et **JavaFX**.

## Question 1 — Diagramme de classes UML

![Diagramme de classes UML](docs/diagramme-classe.jpg)

`Expedition` concerne un `Colis` (poids strictement positif) et compose un itinéraire ordonné d'un ou plusieurs `ITroncon` reliant des `Site` (`DEPOT`, `CENTRE_TRI`, `POINT_RELAIS`) avec continuité (`arrivee[i] == depart[i+1]`).

| Condition | Pattern | Rôle et justification |
| :---: | :--- | :--- |
| **a** | **Strategy** | `PolitiqueTarifaire` encapsule les tarifs (`Standard` : `5 + 0.08d + 1.50p`, `Express` : `10 + 0.12d + 2p`) et permet de remplacer la politique d'un `Troncon` sans le modifier. |
| **b** | **Adapter** | `TarifAdapter` implémente `PolitiqueTarifaire` et adapte `AncienCalc.prixCentimes(poidsGrammes, distanceKm)` en arrondissant le poids en grammes puis en convertissant le résultat en DH (`/ 100`). |
| **c** | **State** | `Expedition` délègue son cycle de vie à `EtatExpedition` (`EtatPreparation`, `EtatEnTransit`, `EtatLivree`). Seule la préparation autorise la modification de l'itinéraire ; les appels interdits sont refusés sans changer l'état. |
| **d** | **Observer** | Après chaque transition réussie, `Expedition` notifie les `ExpeditionObserver` abonnés (`Dashboard`, `ServiceInfoClient`), avec prise en charge de `abonner()` et `desabonner()`. |
| **e** | **Decorator** | `TronconDecorator` (`SuiviRenforce` `+3 DH`, `ManutentionSpeciale` `+7 DH`) enveloppe un `ITroncon` pour cumuler dynamiquement des options de coût et de description. |
| **f** | **AOP (Logging)** | `LoggingAspect` intercepte les appels aux méthodes du modèle applicatif et journalise le nom de la méthode ainsi que son issue (succès ou exception). |
| **g** | **AOP (Sécurité)** | `SecurityAspect` contrôle les opérations sensibles (`expedier()`, `confirmerLivraison()`) via `@SecuredBy(AGENT)` et `SecurityContext` ; un appel refusé ne modifie pas l'état. |

### Cycle de vie de l'expédition

| État de départ | Opération | Nouvel état |
| :--- | :--- | :--- |
| `Préparation` | `expedier()` (si itinéraire valide et rôle `AGENT`) | `En transit` |
| `En transit` | `confirmerLivraison()` (rôle `AGENT`) | `Livrée` |
| `Livrée` | Toute opération de modification ou transition | Refusée (état inchangé) |

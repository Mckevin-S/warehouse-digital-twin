# ADR 0002 – Architecture hexagonale, application sans framework

- Statut : accepté
- Date : 2026-11-27

## Contexte

Le cœur du produit est le modèle de l'entrepôt et ses indicateurs. Il doit être testé vite et isolément, indépendamment de la base de données et du web.

## Décision

- Le code suit l'architecture hexagonale : `domain`, `application` (cas d'usage et ports), `adapter`, `config`.
- La couche application n'a aucune dépendance vers Spring ; les cas d'usage sont instanciés dans `ApplicationConfig`, avec une horloge et un générateur d'identifiants injectés.
- Les transactions sont posées par un intercepteur déclaré dans `TransactionConfig` (méthodes publiques des classes `*Service`) ; les méthodes de lecture sont en lecture seule.
- ArchUnit vérifie ces règles à chaque build.

## Conséquences

- Les tests des cas d'usage tournent avec des adaptateurs en mémoire, sans Spring.
- La frontière transactionnelle repose sur une convention de nommage, documentée dans CONTRIBUTING.

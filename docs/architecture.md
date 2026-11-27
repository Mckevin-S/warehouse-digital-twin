# Architecture

## Vue d'ensemble

```
Navigateur ──► nginx (interface React, port 3000) ──/api──► API Spring Boot (port 8080) ──► PostgreSQL
```

L'interface est une application monopage servie par nginx, qui relaie `/api` vers le back-end. Le back-end est organisé en hexagone :

| Couche | Paquet | Dépend de |
|---|---|---|
| Domaine | `domain.engine`, `domain.model` | JDK uniquement |
| Application | `application` | domaine |
| Adaptateurs | `adapter.in.web`, `adapter.out.persistence` | application, domaine, frameworks |
| Configuration | `config` | tout : elle assemble l'hexagone |

Ces règles sont vérifiées par `HexagonalArchitectureTest` (ArchUnit) à chaque build.

## Le moteur à événements discrets

`EventScheduler` tient une file de priorité d'événements datés (en secondes depuis le début). La boucle prend l'événement le plus proche, avance l'horloge jusqu'à lui et l'exécute ; un événement peut en planifier d'autres. Deux événements au même instant sont départagés par un numéro de séquence croissant : l'ordre d'exécution ne dépend jamais de l'implémentation de la file.

`RandomSource` enveloppe un `SplittableRandom` à graine. Comme tous les tirages passent par lui et que l'ordre des événements est total, une exécution est entièrement reproductible : c'est ce qui permet de comparer deux variantes « toutes choses égales par ailleurs ».

## Le modèle de l'entrepôt

`WarehouseSimulation` décrit les flux par six événements :

| Événement | Effet |
|---|---|
| Arrivée d'un camion | tire le nombre de palettes ; met à quai ou en file ; planifie le camion suivant |
| Fin de déchargement | met en stock dans la limite de la capacité (le reste est refusé) ; libère le quai ; tente de lancer des préparations |
| Arrivée d'une commande | tire le nombre de palettes ; ajoute au carnet ; tente de lancer des préparations ; planifie la commande suivante |
| Début de préparation | dès qu'un préparateur est libre et que le stock couvre la plus ancienne commande : réserve les palettes |
| Fin de préparation | expédie, mesure le délai de la commande, libère le préparateur |
| Relevé | photographie l'état de l'entrepôt toutes les 15 minutes |

Les indicateurs sont calculés à la fin : moyennes et 95e centile (méthode du rang le plus proche), stock moyen pondéré par le temps, occupation des ressources plafonnée à la durée simulée.

Le carnet de commandes est strictement FIFO : une grosse commande qui attend du stock bloque les suivantes. C'est un choix de modélisation simple et explicable ; une règle de préparation différente serait une évolution du modèle, testable en comparant deux variantes.

## Persistance

Un scénario stocke ses paramètres en JSON dans une colonne texte. Une exécution stocke une copie de ces paramètres, ses indicateurs et ses relevés, aussi en JSON : un résultat reste lisible et rejouable même si le scénario a été modifié depuis. Supprimer un scénario supprime ses exécutions (clé étrangère en cascade). Le schéma est géré par Flyway ; Hibernate se contente de le valider.

## Interface

- `useAsync` charge les données et ignore une réponse arrivée après un changement de page : une réponse lente ne peut pas écraser une réponse plus récente.
- `WarehouseReplay` rejoue les relevés sur un plan schématique (réception, stockage, expédition). C'est l'élément central de la page d'une exécution.
- Les formats (durées, taux, heure simulée « J1 06:45 ») sont centralisés dans `lib/format.ts` et testés.

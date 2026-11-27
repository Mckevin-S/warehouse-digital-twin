# Warehouse Digital Twin

[![CI](https://github.com/Mckevin-S/warehouse-digital-twin/actions/workflows/ci.yml/badge.svg)](https://github.com/Mckevin-S/warehouse-digital-twin/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3-6db33f)
![React 18](https://img.shields.io/badge/React-18-61dafb)

Jumeau numérique d'un entrepôt logistique. On décrit un entrepôt :
- ses quais de déchargement, sa capacité de stockage et ses préparateurs ;
- le rythme des camions qui arrivent et celui des commandes à préparer.

Le moteur simule alors la journée événement par événement : arrivées, attentes à quai, déchargements, mises en stock, préparations, expéditions. Il en tire des indicateurs (attente des camions, taux de service, occupation des ressources, palettes refusées). La journée peut ensuite être rejouée sur le plan de l'entrepôt, et deux variantes comparées, par exemple « que se passe-t-il en période de pic si l'on ajoute un quai et trois préparateurs ? ».

Le projet est aussi un exercice d'ingénierie :
- un moteur de simulation à événements discrets écrit en Java pur, sans bibliothèque ;
- des exécutions déterministes : même scénario et même graine, même résultat, à l'octet près ;
- des invariants physiques vérifiés par des tests de propriétés (conservation des palettes, bornes de capacité) ;
- une architecture hexagonale vérifiée par des tests, des tests de mutation avec un seuil bloquant ;
- des décisions d'architecture tracées dans des ADR.

> Projet personnel de démonstration. L'interface s'appelle « Quai 7 » ; l'entrepôt et ses chiffres sont fictifs.

## Fonctionnalités

- **Scénarios** : création, modification et suppression d'une configuration d'entrepôt.
  - Les champs sont vérifiés dans le navigateur, puis par le domaine, avec des messages en français.
  - Le formulaire convertit les temps entre arrivées en débits (« soit 1,5 camion par heure »).
  - Trois scénarios de démonstration sont fournis : une journée de référence, un pic de fin d'année, et ce même pic avec des renforts.
- **Exécution** : un clic lance la simulation et enregistre le résultat avec une copie des paramètres utilisés. Modifier le scénario ensuite ne change pas les exécutions passées.
- **Indicateurs** :
  - camions : attente moyenne, 95e centile et maximum ;
  - occupation des quais et des préparateurs ;
  - stock moyen, maximal et final, palettes refusées faute de place ;
  - commandes expédiées et en attente, délai moyen et 95e centile, taux de service (part des commandes expédiées en 4 h ou moins).
  - Les valeurs préoccupantes sont signalées : taux de service sous 90 %, palettes refusées, attente des camions au 95e centile au-delà d'une heure.
- **Relecture de la journée** : un curseur parcourt la simulation, relevée toutes les 15 minutes. Le plan de l'entrepôt montre à chaque instant :
  - les quais et les préparateurs occupés ;
  - les camions et les commandes en attente ;
  - le remplissage du stock.
  - La lecture peut aussi avancer seule.
- **Courbes** : évolution du stock et des files d'attente sur toute la durée simulée.
- **Comparaison** de deux exécutions, indicateur par indicateur :
  - l'écart, et un verdict selon le sens d'amélioration de l'indicateur (amélioré, dégradé, inchangé) ;
  - pour les taux d'occupation et le stock, qui n'ont pas de « bon sens », une simple variation.
- **Interface adaptée au mobile**, navigation au clavier, mouvements réduits respectés.

## Stack

| Couche | Technologies |
|---|---|
| Back-end | Java 21, Spring Boot 3.3 (Web, Validation, Data JPA, Actuator), Flyway, springdoc-openapi |
| Base de données | PostgreSQL 16 |
| Front-end | React 18, TypeScript, Vite, React Router, Recharts |
| Qualité | JUnit 5, AssertJ, jqwik (tests de propriétés), PIT (tests de mutation), ArchUnit, Testcontainers, JaCoCo, Vitest, Testing Library, ESLint, Playwright |
| Livraison | Docker, Docker Compose, nginx, GitHub Actions |

## Architecture

Architecture hexagonale (ports et adaptateurs).
- Le moteur de simulation et le modèle de l'entrepôt sont du Java pur : ils ne dépendent que du JDK.
- Les cas d'usage n'utilisent aucun framework, pas même Spring : ce sont de simples classes Java, assemblées dans la configuration.
- Les transactions sont déclarées autour des cas d'usage, sans annotation dans leur code.
- ArchUnit fait échouer le build si une dépendance va dans le mauvais sens.

```
backend/src/main/java/com/mckevin/warehousetwin
├── domain/
│   ├── engine/        Ordonnanceur à événements discrets, générateur aléatoire à graine
│   └── model/         Entrepôt simulé, paramètres, indicateurs, comparaison, scénario, exécution
├── application/       Cas d'usage (gérer les scénarios, exécuter, rejouer, comparer) et ports
├── adapter/
│   ├── in/web/        Contrôleurs REST, erreurs RFC 7807
│   └── out/persistence/  JPA, paramètres et résultats sérialisés en JSON
└── config/            Assemblage, frontière transactionnelle

frontend/src
├── pages/             Scénarios, formulaire, scénario, exécution, comparaison
├── components/        Plan de l'entrepôt (relecture), indicateurs, courbes, tableau de comparaison
├── api/               Client typé et types de l'API
└── lib/               Formats (durées, taux, heure simulée), valeurs par défaut, chargement des données
```

L'interface n'appelle que `/api` sur sa propre origine : en production, nginx relaie ces appels vers l'API Spring Boot ; en développement, c'est le serveur Vite. Il n'y a donc ni CORS ni adresse d'API dans le navigateur.

Plus de détails : [docs/architecture.md](docs/architecture.md) et les décisions d'architecture dans [docs/adr](docs/adr).

### Le modèle simulé

1. Les camions arrivent selon un processus de Poisson (temps entre arrivées de loi exponentielle). Chacun apporte un nombre de palettes tiré uniformément entre un minimum et un maximum.
2. Un camion se met à quai dès qu'un quai est libre ; sinon il attend dans une file unique, premier arrivé, premier servi.
3. Le déchargement dure un temps fixe par palette. À la fin, les palettes entrent en stock dans la limite de la capacité ; le surplus est refusé et compté.
4. Les commandes arrivent elles aussi selon un processus de Poisson, avec un nombre de palettes tiré uniformément. Elles attendent dans un carnet, premier arrivé, premier servi.
5. Un préparateur libre prend la plus ancienne commande dès que le stock la couvre. Les palettes sont réservées au début de la préparation et expédiées à la fin.
6. Le taux de service est la part des commandes expédiées en 4 h ou moins. Il porte sur les commandes déjà tranchées : expédiées, ou en attente depuis plus de 4 h à la fin de la simulation.
7. L'occupation d'une ressource est son temps de travail rapporté au temps disponible, sans compter le travail qui déborde après la fin.

Deux événements prévus au même instant s'exécutent dans l'ordre où ils ont été planifiés, et tous les tirages viennent d'un seul générateur à graine : une exécution est entièrement reproductible.

## API

Documentation interactive : http://localhost:8080/swagger-ui.html

| Méthode | Route | Rôle |
|---|---|---|
| GET | `/api/scenarios` | Scénarios, du plus récent au plus ancien |
| POST | `/api/scenarios` | Créer un scénario |
| GET | `/api/scenarios/{id}` | Consulter un scénario |
| PUT | `/api/scenarios/{id}` | Modifier un scénario |
| DELETE | `/api/scenarios/{id}` | Supprimer un scénario et ses exécutions |
| POST | `/api/scenarios/{id}/runs` | Exécuter le scénario |
| GET | `/api/scenarios/{id}/runs` | Exécutions du scénario, de la plus récente à la plus ancienne |
| GET | `/api/runs/{id}` | Détail d'une exécution : paramètres, indicateurs, relevés |
| GET | `/api/runs/compare?reference=&variant=` | Écarts entre deux exécutions |

Exemple :

```bash
# Exécuter le scénario de référence fourni avec les données de démonstration
curl -s -X POST http://localhost:8080/api/scenarios/6f1d2b8e-0001-4c3a-9a51-2d7e1c000001/runs | jq .kpis
```

Les erreurs suivent le format Problem Details (RFC 7807), avec la liste des problèmes dans `errors` :

| Code | Cas |
|---|---|
| 400 | Scénario incohérent (par exemple « Il faut au moins un quai. »), champ manquant, requête illisible |
| 404 | Scénario ou exécution introuvable |
| 409 | Nom de scénario déjà utilisé (à la casse près) |

## Lancer le projet

### Avec Docker (le plus simple)

```bash
docker compose up --build
```

- Application : http://localhost:3000
- API et Swagger : http://localhost:8080/swagger-ui.html

Les trois scénarios de démonstration sont créés par les migrations au premier démarrage. Pour une première visite :
1. Ouvrez « Pic de fin d'année » et lancez la simulation.
2. Faites de même avec « Pic avec renforts ».
3. Comparez les deux exécutions depuis la page de l'une d'elles.

### En développement

Prérequis : Java 21, Maven 3.9, Node 20, Docker (pour PostgreSQL et les tests d'intégration).

```bash
# Base de données
docker compose up -d db

# Back-end
cd backend
mvn spring-boot:run

# Front-end (relais /api → localhost:8080), sur http://localhost:3000
cd frontend
npm install
npm run dev
```

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Connexion PostgreSQL | `jdbc:postgresql://localhost:5432/warehousetwin`, `warehousetwin`, `warehousetwin` |
| `PORT` | Port de l'API | `8080` |
| `BACKEND_URL` (front, serveur de développement) | Adresse de l'API pour le relais `/api` | `http://localhost:8080` |

## Tests

```bash
cd backend && mvn verify                                   # unitaires, propriétés, architecture, intégration (Docker requis)
cd backend && mvn -Pmutation org.pitest:pitest-maven:mutationCoverage   # tests de mutation, après mvn verify
cd frontend && npm run lint && npm run typecheck && npm run test:ci
cd frontend && npm run e2e                                 # bout en bout, application lancée avec docker compose
```

- **Moteur de simulation** :
  - `EventSchedulerTest` : ordre chronologique, ordre de planification pour les événements simultanés, limite de fin incluse ;
  - `RandomSourceTest` : même graine, même suite ; bornes ; moyenne empirique de la loi exponentielle.
- **Modèle de l'entrepôt** :
  - `WarehouseSimulationTest` : rejeu identique, saturation d'un quai, entrepôt plein qui refuse des palettes, rupture de stock, relevés toutes les 15 minutes. Un dernier test, sur plusieurs graines, vérifie qu'ajouter un quai ne fait jamais attendre les camions plus longtemps ;
  - `ScenarioParametersTest` : chaque règle de validation et ses valeurs limites ;
  - `KpiComparisonTest`, `StatisticsTest`.
- **Propriétés (jqwik)** : `WarehouseSimulationPropertiesTest` vérifie, sur des centaines de scénarios tirés au hasard :
  - que le rejeu est déterministe et que les palettes sont conservées ;
  - que le stock reste entre zéro et la capacité, et que les ressources occupées ne dépassent jamais leur nombre ;
  - que chaque camion et chaque commande sont comptés une fois, et que les taux restent entre 0 et 1.
- **Mutation (PIT)** : le domaine et les cas d'usage sont mutés automatiquement ; la CI échoue si moins de 80 % des mutants sont détectés. Rapport : `backend/target/pit-reports/index.html`.
- **Cas d'usage** : `ScenarioServiceTest` et `SimulationServiceTest`, avec des adaptateurs en mémoire.
- **Architecture (ArchUnit)** :
  - le domaine ne dépend que du JDK ;
  - l'application ne dépend d'aucun framework ;
  - les adaptateurs ne se connaissent pas entre eux.
- **Intégration (Testcontainers PostgreSQL)** : `ApiIntegrationIT` parcourt l'API sur une vraie base : migrations et données de démonstration, cycle complet d'un scénario, exécutions passées protégées des modifications, codes d'erreur.
- **Front-end (Vitest, Testing Library)** : client API et erreurs, formats, formulaire et ses vérifications, relecture de la journée, tableau de comparaison, pages.
- **Bout en bout (Playwright)** : exécution et relecture du scénario de référence, création d'un scénario avec correction d'une erreur, comparaison du pic d'activité avec la version renforcée.

La CI GitHub Actions exécute toutes ces suites à chaque push et sur chaque pull request. Les rapports JaCoCo et PIT sont publiés en artefacts.

## Organisation du dépôt

Les messages de commit suivent Conventional Commits. Le détail figure dans [CONTRIBUTING.md](CONTRIBUTING.md), les versions dans [CHANGELOG.md](CHANGELOG.md).

## Pistes d'évolution

- Créneaux d'ouverture des quais et équipes de préparateurs par poste (matin, après-midi, nuit)
- Profils d'arrivée variables dans la journée (pics du matin)
- Réplications multiples d'un scénario, avec intervalles de confiance sur les indicateurs
- Optimisation : recherche automatique du nombre de quais et de préparateurs qui atteint un taux de service cible
- Branchement sur des données réelles (historique d'un WMS) pour calibrer les lois d'arrivée

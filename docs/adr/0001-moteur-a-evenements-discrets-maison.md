# ADR 0001 – Un moteur à événements discrets écrit dans le projet

- Statut : accepté
- Date : 2026-11-27

## Contexte

Le jumeau numérique doit simuler une journée d'entrepôt en quelques millisecondes, de façon reproductible, et rester explicable en entretien comme en revue de code. Des bibliothèques existent (DESMO-J, JSL, SimPy côté Python), mais elles apportent un vocabulaire et des dépendances qui dépassent le besoin.

## Décision

- Le moteur tient en deux classes du domaine : `EventScheduler` (file de priorité, horloge, ordre total des événements) et `RandomSource` (générateur à graine).
- Le temps est un entier de secondes : pas d'erreur d'arrondi sur l'horloge.
- Les égalités de date sont départagées par l'ordre de planification.

## Conséquences

- Le domaine ne dépend que du JDK et reste la cible des tests de mutation.
- Les invariants (ordre, déterminisme, conservation des palettes) sont vérifiables par des tests de propriétés, ce qui serait plus difficile à garantir à travers une bibliothèque tierce.
- Les fonctions avancées d'un moteur générique (ressources préemptives, statistiques intégrées, animation) sont à écrire si le besoin apparaît.

# Journal des versions

Le format suit [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/) et le projet respecte [SemVer](https://semver.org/lang/fr/).

## [Non publié]

### Ajouté

- Moteur de simulation à événements discrets et modèle d'entrepôt (réception, stockage, préparation, expédition).
- Indicateurs : attentes, 95e centiles, occupations, stock moyen, palettes refusées, taux de service.
- Scénarios et exécutions enregistrés dans PostgreSQL, API REST documentée, trois scénarios de démonstration.
- Interface « Quai 7 » : scénarios, exécution, relecture de la journée sur le plan de l'entrepôt, courbes, comparaison.
- Tests unitaires, de propriétés, de mutation, d'architecture, d'intégration, de l'interface et de bout en bout ; CI GitHub Actions.

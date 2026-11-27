# Contribuer

## Branches et commits

- `main` contient les versions livrées et taguées.
- Les évolutions se font sur des branches `feature/...`, `fix/...` ou `chore/...`, fusionnées après une CI verte.
- Les messages suivent [Conventional Commits](https://www.conventionalcommits.org/fr/) : `feat(domaine): ...`, `fix(api): ...`, `test: ...`, `docs: ...`.

## Règles de code

- Le domaine (`domain`) ne dépend que du JDK. Toute nouvelle règle du modèle commence par un test, de préférence un invariant vérifié par jqwik.
- Un nouveau cas d'usage est une classe `*Service` du paquet `application` : c'est cette convention qui le place dans une transaction (voir `TransactionConfig`). Ajoutez ses méthodes de lecture à la liste `QUERIES`.
- Toute modification du schéma passe par une migration Flyway ; ne modifiez jamais une migration déjà livrée.
- Les messages d'erreur destinés à l'utilisateur sont en français et disent comment corriger.

## Avant de pousser

```bash
cd backend && mvn verify && mvn -Pmutation org.pitest:pitest-maven:mutationCoverage
cd frontend && npm run lint && npm run typecheck && npm run test:ci && npm run build
```

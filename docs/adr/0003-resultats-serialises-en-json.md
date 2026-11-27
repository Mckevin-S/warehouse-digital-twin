# ADR 0003 – Paramètres et résultats stockés en JSON

- Statut : accepté
- Date : 2026-11-27

## Contexte

Une exécution produit une vingtaine d'indicateurs et une centaine de relevés par journée simulée. Ils sont toujours lus ensemble, jamais filtrés ni agrégés en SQL. Les paramètres d'un scénario évolueront avec le modèle.

## Décision

- Les paramètres, les indicateurs et les relevés sont sérialisés en JSON (records Java ↔ Jackson) dans des colonnes texte.
- Une exécution garde sa propre copie des paramètres.

## Conséquences

- Ajouter un paramètre ou un indicateur ne demande pas de migration de schéma ; les anciens enregistrements restent lisibles si le nouveau champ a une valeur par défaut.
- Les indicateurs ne sont pas interrogeables en SQL. Si un tableau de bord multi-exécutions devient nécessaire, une colonne `jsonb` indexée ou une table dédiée aux indicateurs serait à introduire.

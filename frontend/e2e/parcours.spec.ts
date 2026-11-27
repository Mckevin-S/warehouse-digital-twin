import { expect, test } from '@playwright/test';

test("exécuter le scénario de référence et rejouer la journée", async ({ page }) => {
  await page.goto('/');
  await expect(page.getByRole('heading', { level: 1, name: 'Scénarios' })).toBeVisible();
  await page.getByRole('link', { name: 'Journée de référence' }).click();

  await page.getByRole('button', { name: 'Lancer la simulation' }).click();

  await expect(page).toHaveURL(/\/executions\//);
  await expect(page.getByRole('heading', { name: 'Indicateurs' })).toBeVisible();
  await expect(page.getByText('Taux de service (expédiées en 4 h ou moins)')).toBeVisible();
  await expect(page.locator('.replay-clock')).toHaveText('J1 00:00');

  await page.getByLabel('Instant').fill('48');
  await expect(page.locator('.replay-clock')).toHaveText('J1 12:00');
});

test('créer un scénario, le corriger puis le lancer', async ({ page }) => {
  const name = `Entrepôt de test ${Date.now()}`;
  await page.goto('/scenarios/nouveau');
  await page.getByLabel('Nom du scénario').fill(name);
  await page.getByLabel('Préparateurs de commandes').fill('0');
  await page.getByRole('button', { name: 'Créer le scénario' }).click();
  await expect(page.getByRole('alert')).toContainText('Il faut au moins un préparateur.');

  await page.getByLabel('Préparateurs de commandes').fill('5');
  await page.getByLabel('Durée simulée (heures)').fill('8');
  await page.getByRole('button', { name: 'Créer le scénario' }).click();

  await expect(page.getByRole('heading', { level: 1, name })).toBeVisible();
  await expect(page.getByText("Ce scénario n'a pas encore été exécuté.")).toBeVisible();
  await page.getByRole('button', { name: 'Lancer la simulation' }).click();
  await expect(page.getByText(/8 h simulées/)).toBeVisible();
});

test("comparer le pic d'activité à la version avec renforts", async ({ page }) => {
  await page.goto('/');
  await page.getByRole('link', { name: "Pic de fin d'année" }).click();
  await page.getByRole('button', { name: 'Lancer la simulation' }).click();
  await expect(page).toHaveURL(/\/executions\//);
  const picUrl = page.url();

  await page.goto('/');
  await page.getByRole('link', { name: 'Pic avec renforts' }).click();
  await page.getByRole('button', { name: 'Lancer la simulation' }).click();
  await expect(page).toHaveURL(/\/executions\//);

  // Les renforts deviennent la référence ; on y compare le pic sans renforts.
  await page.getByLabel("Identifiant ou lien de l'exécution à comparer").fill(picUrl);
  await page.getByRole('button', { name: 'Comparer', exact: true }).click();

  await expect(page.getByRole('heading', { level: 1, name: 'Comparaison' })).toBeVisible();
  const leadTime = page.getByRole('row', { name: /Délai moyen de commande/ });
  await expect(leadTime.getByText('Dégradé')).toBeVisible();

  await page.getByRole('link', { name: 'Inverser référence et variante' }).click();
  await expect(page.getByRole('row', { name: /Délai moyen de commande/ }).getByText('Amélioré')).toBeVisible();
});

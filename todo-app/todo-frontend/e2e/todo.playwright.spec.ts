import { test, expect } from '@playwright/test';

test('Page has title and adds a todo', async ({ page }) => {
  await page.goto('/');

  await expect(page).toHaveTitle(/Tagwerk/);


  await page.fill('input[name="new-todo"]', 'Playwright Test Todo');
  await page.click('button#add-todo');


 const todo = page.locator('text=Playwright Test Todo').first();
 await expect(todo).toBeVisible();
});


test('Todo can be added and then deleted', async ({ page }) => {
  await page.goto('/');

  const todoText = 'Playwright Delete Test ' + Date.now();

  await page.fill('input[name="new-todo"]', todoText);
  await page.click('button#add-todo');

  const todoItem = page.locator('li', { hasText: todoText }).first();
  await expect(todoItem).toBeVisible();

  await todoItem.getByRole('button', { name: 'Löschen' }).click();
  await expect(todoItem).toHaveCount(0);
});

test('Jeder Besucher hat seine eigene Liste', async ({ page, browser }) => {
  await page.goto('/');
  await page.fill('input[name="new-todo"]', 'Nur für mich');
  await page.keyboard.press('Enter');
  await expect(page.locator('li', { hasText: 'Nur für mich' })).toBeVisible();

  // Nach dem Neuladen ist die Aufgabe noch da
  await page.reload();
  await expect(page.locator('li', { hasText: 'Nur für mich' })).toBeVisible();

  const other = await (await browser.newContext()).newPage();
  await other.goto(page.url());
  await expect(other.getByText('Noch nichts geplant')).toBeVisible();
});


import { writeFile } from 'node:fs/promises';

const apiUrl = process.env.VITE_API_URL?.trim().replace(/\/+$/, '');
const snapshotUrl = new URL('../src/data/productsSnapshot.json', import.meta.url);
const timeoutMs = 120000;

async function fetchProducts() {
  const response = await fetch(`${apiUrl}/products`, { signal: AbortSignal.timeout(timeoutMs) });
  if (!response.ok) {
    throw new Error(`el backend respondió ${response.status}`);
  }
  const products = await response.json();
  if (!Array.isArray(products) || products.length === 0) {
    throw new Error('el backend no devolvió productos');
  }
  return products;
}

async function updateSnapshot() {
  if (!apiUrl) {
    console.warn('VITE_API_URL no está definida: se mantiene la copia actual de productos.');
    return;
  }
  try {
    const products = await fetchProducts();
    await writeFile(snapshotUrl, `${JSON.stringify(products, null, 2)}\n`);
    console.log(`Copia de productos actualizada: ${products.length} productos.`);
  } catch (error) {
    console.warn(`No se pudo actualizar la copia de productos (${error.message}): se mantiene la actual.`);
  }
}

await updateSnapshot();
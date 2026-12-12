import { useEffect, useState } from 'react';
import { fetchProducts, getInitialProducts } from '../services/productService';

export function useProducts() {
  const [products, setProducts] = useState(getInitialProducts);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    fetchProducts()
      .then((freshProducts) => {
        if (active) setProducts(freshProducts);
      })
      .catch((exception) => {
        if (active) setError(exception.message);
      });
    return () => {
      active = false;
    };
  }, []);

  return { products, error };
}
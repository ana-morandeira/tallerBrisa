import Header from '../components/Header';
import ProductArtwork from '../components/ProductArtwork';
import { useCart } from '../context/CartContext';
import { useProducts } from '../hooks/useProducts';
import { formatEuros } from '../utils/format';

export default function ShopPage() {
  const { products, error } = useProducts();
  const { dispatch } = useCart();

  return (
    <>
      <Header />
      <main className="main shop-page">
        <section className="intro">
          <p className="eyebrow">Objetos de barro / Serie 2026</p>
          <h1>Piezas para vivir despacio.</h1>
        </section>
        {error && products.length === 0 && <p className="error" role="alert">{error}</p>}
        <section className="product-grid" aria-label="Catálogo de cerámica">
          {products.map((product) => (
            <article className={`product-card${product.slug === 'fuente-ceniza' ? ' product-card--ceniza' : ''}`} key={product.id}>
              <div className="product-art">
                <ProductArtwork product={product} />
              </div>
              <div className="product-info">
                <div>
                  <h2>{product.name}</h2>
                  <p>{product.description}</p>
                </div>
                <strong>{formatEuros(product.priceCents)}</strong>
                <button type="button" onClick={() => dispatch({ type: 'ADD', product })}>
                  Añadir al carrito
                </button>
              </div>
            </article>
          ))}
        </section>
      </main>
    </>
  );
}1
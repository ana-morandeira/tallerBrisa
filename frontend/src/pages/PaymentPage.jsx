import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Header from '../components/Header';
import { useCart } from '../context/CartContext';
import { placeOrder } from '../services/orderService';
import { formatEuros } from '../utils/format';

const emptyCustomer = { name: '', email: '' };

export default function PaymentPage() {
  const { items, subtotalCents, dispatch } = useCart();
  const navigate = useNavigate();
  const [customer, setCustomer] = useState(emptyCustomer);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const shippingCents = subtotalCents >= 6000 ? 0 : 490;

  function updateCustomer(event) {
    const { name, value } = event.target;
    setCustomer((current) => ({ ...current, [name]: value }));
  }

  async function confirmDemoOrder(event) {
    event.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const order = await placeOrder(customer, items);
      dispatch({ type: 'CLEAR' });
      navigate('/gracias', { state: { ...order, email: customer.email.trim() } });
    } catch (exception) {
      setError(exception.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <>
      <Header />
      <main className="main checkout-page">
        <p className="eyebrow">Último paso</p>
        <h1>Revisar tu pedido</h1>
        <p className="checkout-notice">
          Compra de demostración para el portfolio: no se realizará ningún cobro ni se pedirán datos bancarios.
        </p>
        {items.length === 0 ? (
          <section className="checkout-card checkout-empty">
            <p>Tu carrito está vacío. Añade alguna pieza antes de continuar.</p>
            <Link className="button" to="/">Explorar la tienda</Link>
          </section>
        ) : (
          <div className="checkout-layout">
            <section className="checkout-card" aria-labelledby="order-summary-title">
              <h2 id="order-summary-title">Resumen del pedido</h2>
              <ul className="checkout-items">
                {items.map(({ product, quantity }) => (
                  <li className="checkout-item" key={product.slug}>
                    <span>{product.name} × {quantity}</span>
                    <strong>{formatEuros(product.priceCents * quantity)}</strong>
                  </li>
                ))}
              </ul>
              <div className="checkout-totals">
                <p><span>Subtotal</span><strong>{formatEuros(subtotalCents)}</strong></p>
                <p><span>Envío</span><strong>{shippingCents === 0 ? 'Gratis' : formatEuros(shippingCents)}</strong></p>
                <p className="checkout-grand-total">
                  <span>Total</span>
                  <strong>{formatEuros(subtotalCents + shippingCents)}</strong>
                </p>
              </div>
            </section>
            <section className="checkout-card checkout-confirmation" aria-labelledby="demo-payment-title">
              <h2 id="demo-payment-title">Pago de prueba</h2>
              <p>Déjanos tu nombre y tu email y te enviaremos la confirmación del pedido.</p>
              <form className="checkout-form" onSubmit={confirmDemoOrder}>
                <label className="checkout-field">
                  <span>Nombre</span>
                  <input
                    type="text"
                    name="name"
                    autoComplete="name"
                    maxLength={80}
                    required
                    value={customer.name}
                    onChange={updateCustomer}
                  />
                </label>
                <label className="checkout-field">
                  <span>Email</span>
                  <input
                    type="email"
                    name="email"
                    autoComplete="email"
                    maxLength={150}
                    required
                    value={customer.email}
                    onChange={updateCustomer}
                  />
                </label>
                {error && <p className="error" role="alert">{error}</p>}
                {submitting && (
                  <p className="checkout-status" role="status">
                    Enviando tu pedido… La primera vez puede tardar hasta un minuto.
                  </p>
                )}
                <div className="checkout-actions">
                  <button className="button" type="submit" disabled={submitting}>
                    {submitting ? 'Enviando…' : 'Confirmar pedido de prueba'}
                  </button>
                  <Link to="/carrito">Volver al carrito</Link>
                </div>
              </form>
            </section>
          </div>
        )}
      </main>
    </>
  );
}

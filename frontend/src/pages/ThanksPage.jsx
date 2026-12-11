import { Link, useLocation } from 'react-router-dom';
import Header from '../components/Header';

function ConfirmationMessage({ order }) {
  if (!order) {
    return <p>La compra se ha simulado correctamente. No se ha realizado ningún cobro.</p>;
  }

  return (
    <>
      <p>Tu pedido <strong>{order.reference}</strong> se ha simulado correctamente. No se ha realizado ningún cobro.</p>
      {order.confirmationSent ? (
        <p>Te hemos enviado la confirmación a <strong>{order.email}</strong>. Si no la ves, revisa la carpeta de spam.</p>
      ) : (
        <p>No hemos podido enviar el email de confirmación ahora mismo, pero tu pedido de prueba se ha registrado.</p>
      )}
    </>
  );
}

export default function ThanksPage() {
  const { state: order } = useLocation();

  return (
    <>
      <Header />
      <main className="main narrow">
        <p className="eyebrow">Pedido de prueba confirmado</p>
        <h1>¡Gracias por tu pedido!</h1>
        <ConfirmationMessage order={order} />
        <Link className="button" to="/">Volver a la tienda</Link>
      </main>
    </>
  );
}

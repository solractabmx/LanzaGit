export default function Home() {
  return (
    <main className="page">
      <div className="shell">
        <div className="brand">SolracTabMX · GitHub tools</div>
        <h1>LanzaGit</h1>
        <p className="lead">
          Sube proyectos completos a GitHub sin perder la estructura de carpetas.
          Prepara archivos, revisa el contenido y publica con control.
        </p>
        <section className="panel">
          <h2>Prepara tu próximo envío</h2>
          <p>La primera versión incluirá selección de carpetas, extracción de ZIP y una vista previa antes de publicar.</p>
          <div className="actions">
            <button className="action" type="button" disabled>Seleccionar carpeta · Próximamente</button>
            <button className="action secondary" type="button" disabled>Elegir ZIP · Próximamente</button>
          </div>
          <p className="note">La autenticación con GitHub se realizará de forma segura desde el servidor. Esta pantalla es el punto de partida de la aplicación.</p>
        </section>
      </div>
    </main>
  );
}

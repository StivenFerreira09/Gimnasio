// Pantalla provisional para las rutas que todavía no tienen su pantalla real.
// Cada responsable reemplaza su uso en App.jsx por la pantalla que construya.
function EnConstruccion({ titulo }) {
  return (
    <section>
      <h1>{titulo}</h1>
      <p>Esta pantalla está en construcción.</p>
    </section>
  )
}

export default EnConstruccion
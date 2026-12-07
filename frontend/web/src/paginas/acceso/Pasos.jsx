// Indicador de avance de la recuperación de contraseña: barras verdes + "Paso X de Y"
function Pasos({ actual, total = 3 }) {
  return (
    <div className="pasos">
      {Array.from({ length: total }, (_, indice) => (
        <span key={indice} className={indice < actual ? 'pasos-barra completa' : 'pasos-barra'} />
      ))}
      <span className="pasos-texto">
        Paso {actual} de {total}
      </span>
    </div>
  )
}

export default Pasos
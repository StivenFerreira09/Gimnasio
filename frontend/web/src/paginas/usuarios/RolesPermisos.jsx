import { useEffect, useState } from 'react'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import Boton from '../../componentes/Boton.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import { GRUPOS_PERMISOS, PERMISOS_EXCLUSIVOS } from './permisos.js'
import './RolesPermisos.css'

// Devuelve true si las dos listas tienen los mismos ids, sin importar el orden
function mismosPermisos(listaA, listaB) {
    if (listaA.length !== listaB.length) return false
    return listaA.every((id) => listaB.includes(id))
}

// Roles y permisos. Solo la ve el Administrador.
// Muestra una pestaña por rol y los permisos agrupados con casillas.
// "Guardar cambios" reemplaza los permisos del rol seleccionado en ms-autenticacion.
function RolesPermisos() {
    const [roles, setRoles] = useState([]) // roles con sus permisos actuales (GET /roles)
    const [permisos, setPermisos] = useState([]) // todos los permisos del sistema (GET /permisos)
    const [idRol, setIdRol] = useState(null) // pestaña seleccionada
    const [marcados, setMarcados] = useState([]) // ids de los permisos marcados en pantalla

    const [cargando, setCargando] = useState(true)
    const [guardando, setGuardando] = useState(false)
    const [error, setError] = useState('')
    const [exito, setExito] = useState('')

    // Al abrir la pantalla se piden los roles y los permisos al mismo tiempo
    useEffect(() => {
        async function cargarDatos() {
            try {
                const [respuestaRoles, respuestaPermisos] = await Promise.all([
                    cliente.get('/autenticacion/roles'),
                    cliente.get('/autenticacion/permisos'),
                ])
                const listaRoles = respuestaRoles.data.data
                setRoles(listaRoles)
                setPermisos(respuestaPermisos.data.data)
                // Se selecciona el primer rol (Administrador) con sus permisos
                if (listaRoles.length > 0) {
                    setIdRol(listaRoles[0].idRol)
                    setMarcados(listaRoles[0].permisos.map((permiso) => permiso.idPermiso))
                }
            } catch (e) {
                setError(obtenerMensajeError(e))
            } finally {
                setCargando(false)
            }
        }
        cargarDatos()
    }, [])

    const rolActual = roles.find((rol) => rol.idRol === idRol)
    const esAdministrador = rolActual && rolActual.nombre === 'Administrador'
    const permisosGuardados = rolActual ? rolActual.permisos.map((permiso) => permiso.idPermiso) : []
    const hayCambios = rolActual && !mismosPermisos(marcados, permisosGuardados)

    // Mientras haya cambios sin guardar, se avisa también al salir de la pantalla:
    // - Al tocar un enlace del menú (u otro enlace de la página): se pregunta antes de salir.
    //   El evento se escucha en "captura" sobre todo el documento, así se revisa antes de que
    //   React Router cambie de pantalla; si el usuario cancela, el clic se detiene ahí.
    // - Al recargar (F5) o cerrar la pestaña: el navegador muestra su propio aviso.
    useEffect(() => {
        if (!hayCambios) return

        function alTocarEnlace(evento) {
            const enlace = evento.target.closest('a')
            if (!enlace) return
            if (!window.confirm(`Hay cambios sin guardar en el rol ${rolActual.nombre}. ¿Salir sin guardar?`)) {
                evento.preventDefault()
                evento.stopPropagation()
            }
        }

        function alSalirDelNavegador(evento) {
            evento.preventDefault()
            evento.returnValue = '' // necesario en algunos navegadores para que muestre el aviso
        }

        document.addEventListener('click', alTocarEnlace, true)
        window.addEventListener('beforeunload', alSalirDelNavegador)
        // Al guardar, al descartar o al salir de la pantalla se quitan los avisos
        return () => {
            document.removeEventListener('click', alTocarEnlace, true)
            window.removeEventListener('beforeunload', alSalirDelNavegador)
        }
    }, [hayCambios, rolActual])

    // Cambia de pestaña. Si hay cambios sin guardar, pregunta antes de descartarlos.
    // Devuelve false si el usuario decidió quedarse en la pestaña actual.
    function seleccionarRol(rol) {
        if (rol.idRol === idRol) return true
        if (hayCambios && !window.confirm(`Hay cambios sin guardar en el rol ${rolActual.nombre}. ¿Descartarlos?`)) {
            return false
        }
        setIdRol(rol.idRol)
        setMarcados(rol.permisos.map((permiso) => permiso.idPermiso))
        setError('')
        setExito('')
        return true
    }

    // Marca o desmarca un permiso
    function cambiarPermiso(idPermiso) {
        if (marcados.includes(idPermiso)) {
            setMarcados(marcados.filter((id) => id !== idPermiso))
        } else {
            setMarcados([...marcados, idPermiso])
        }
    }

    // Envía la lista de permisos marcados; el backend reemplaza los que tenía el rol
    async function guardarCambios() {
        setError('')
        setExito('')
        setGuardando(true)
        try {
            const respuesta = await cliente.put(`/autenticacion/roles/${idRol}/permisos`, {
                idsPermisos: marcados,
            })
            const rolGuardado = respuesta.data.data
            // Se reemplaza el rol en la lista para que "hayCambios" vuelva a false
            setRoles(roles.map((rol) => (rol.idRol === rolGuardado.idRol ? rolGuardado : rol)))
            setExito(`Permisos del rol ${rolGuardado.nombre} actualizados.`)
        } catch (e) {
            // Ej.: PERMISO_EXCLUSIVO o sin permiso para administrar roles
            setError(obtenerMensajeError(e))
        } finally {
            setGuardando(false)
        }
    }

    // Busca el permiso del backend por su nombre (para saber su id)
    function buscarPermiso(nombre) {
        return permisos.find((permiso) => permiso.nombre === nombre)
    }

    // Permisos del backend que no están en GRUPOS_PERMISOS: se muestran en "Otros"
    const nombresConocidos = GRUPOS_PERMISOS.flatMap((grupo) => grupo.permisos.map((p) => p.nombre))
    const otros = permisos
        .filter((permiso) => !nombresConocidos.includes(permiso.nombre))
        .map((permiso) => ({ nombre: permiso.nombre, texto: permiso.descripcion }))
    const grupos = otros.length > 0 ? [...GRUPOS_PERMISOS, { titulo: 'Otros', permisos: otros }] : GRUPOS_PERMISOS

    // Pestañas con el teclado: flechas izquierda/derecha, Inicio y Fin (patrón de pestañas de WAI-ARIA)
    function moverConTeclado(evento) {
        const indice = roles.findIndex((rol) => rol.idRol === idRol)
        let siguiente = null
        if (evento.key === 'ArrowRight') siguiente = (indice + 1) % roles.length
        if (evento.key === 'ArrowLeft') siguiente = (indice - 1 + roles.length) % roles.length
        if (evento.key === 'Home') siguiente = 0
        if (evento.key === 'End') siguiente = roles.length - 1
        if (siguiente === null) return
        evento.preventDefault()
        if (seleccionarRol(roles[siguiente])) {
            document.getElementById(`pestana-rol-${roles[siguiente].idRol}`).focus()
        }
    }

    if (cargando) {
        return <p className="roles-mensaje">Cargando roles y permisos...</p>
    }

    // Si no se pudieron cargar los roles no hay nada que editar: solo el título y el error
    if (roles.length === 0) {
        return (
            <section className="roles">
                <div className="roles-encabezado">
                    <h1>Roles y permisos</h1>
                </div>
                <Aviso tipo="error">{error || 'No hay roles para mostrar.'}</Aviso>
            </section>
        )
    }

    return (
        <section className="roles">
            <div className="roles-encabezado">
                <h1>Roles y permisos</h1>
                {/* El encabezado queda fijo arriba al bajar: "Guardar cambios" siempre está a la vista */}
                <div className="roles-guardar">
                    {hayCambios && <span className="roles-sin-guardar">Cambios sin guardar</span>}
                    <Boton onClick={guardarCambios} disabled={!hayCambios || guardando}>
                        {guardando ? 'Guardando...' : 'Guardar cambios'}
                    </Boton>
                </div>
            </div>

            {error && <Aviso tipo="error">{error}</Aviso>}

            {/* Pestañas: una por rol */}
            <div className="roles-pestanas" role="tablist" aria-label="Roles" onKeyDown={moverConTeclado}>
                {roles.map((rol) => (
                    <button
                        key={rol.idRol}
                        id={`pestana-rol-${rol.idRol}`}
                        type="button"
                        role="tab"
                        aria-selected={rol.idRol === idRol}
                        aria-controls="panel-rol"
                        tabIndex={rol.idRol === idRol ? 0 : -1}
                        className={rol.idRol === idRol ? 'roles-pestana activa' : 'roles-pestana'}
                        onClick={() => seleccionarRol(rol)}
                    >
                        {rol.nombre}
                    </button>
                ))}
            </div>

            {/* Tarjetas de permisos agrupados */}
            {rolActual && (
                <div className="roles-grupos" id="panel-rol" role="tabpanel" aria-labelledby={`pestana-rol-${idRol}`}>
                    {grupos.map((grupo) => (
                        <fieldset key={grupo.titulo} className="roles-grupo">
                            <legend>{grupo.titulo}</legend>
                            {grupo.permisos.map((item) => {
                                const permiso = buscarPermiso(item.nombre)
                                if (!permiso) return null // el backend no tiene este permiso
                                // Los exclusivos no se pueden cambiar: el Administrador siempre los tiene
                                const exclusivo = PERMISOS_EXCLUSIVOS.includes(item.nombre)
                                return (
                                    <label key={item.nombre} className="roles-permiso" title={permiso.descripcion}>
                                        <input
                                            type="checkbox"
                                            checked={marcados.includes(permiso.idPermiso)}
                                            onChange={() => cambiarPermiso(permiso.idPermiso)}
                                            disabled={exclusivo}
                                        />
                                        <span>
                                            {item.texto}
                                            {/* Se explica por qué la casilla no se puede cambiar */}
                                            {exclusivo && (
                                                <span className="roles-nota">
                                                    {esAdministrador ? 'Siempre activo en este rol' : 'Solo Administrador'}
                                                </span>
                                            )}
                                        </span>
                                    </label>
                                )
                            })}
                        </fieldset>
                    ))}
                </div>
            )}

            {exito && (
                <Aviso tipo="exito" alCerrar={() => setExito('')} className="roles-aviso-flotante">
                    {exito}
                </Aviso>
            )}
        </section>
    )
}

export default RolesPermisos
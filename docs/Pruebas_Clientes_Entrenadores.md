# Pruebas automatizadas - Clientes y Entrenadores

## 1. Objetivo

Implementar pruebas automatizadas del frontend de los
modulos de Clientes y Entrenadores del sistema Gymrat,
atendiendo el hallazgo TEST-09 de la auditoria tecnica
del 9 de diciembre de 2026.

## 2. Herramientas utilizadas

- Java 25.
- Maven Wrapper.
- JUnit y Mockito.
- React.
- Vitest.
- React Testing Library.
- Testing Library Jest DOM.
- Testing Library User Event.
- jsdom.

## 3. Resultados

Fecha de verificacion: 10 de diciembre de 2026.

| Grupo de pruebas | Ejecutadas | Superadas | Fallidas |
|---|---:|---:|---:|
| Backend Clientes | 22 | 22 | 0 |
| Backend Entrenadores | 27 | 27 | 0 |
| Configuracion de testing | 2 | 2 | 0 |
| Frontend Clientes | 40 | 40 | 0 |
| Frontend Entrenadores | 52 | 52 | 0 |
| Total | 143 | 143 | 0 |

Se verificaron 49 pruebas existentes del backend y
se incorporaron 94 pruebas nuevas del frontend.

## 4. Pruebas del frontend de Clientes

| Funcionalidad | Pruebas |
|---|---:|
| Listado y busqueda | 7 |
| Registro y validaciones | 9 |
| Edicion de datos | 7 |
| Consulta de detalles | 5 |
| Desactivacion y reactivacion | 6 |
| Permisos por rol | 6 |
| Total | 40 |

## 5. Pruebas del frontend de Entrenadores

| Funcionalidad | Pruebas |
|---|---:|
| Listado | 5 |
| Registro y validaciones | 9 |
| Edicion de datos | 7 |
| Consulta de detalles | 5 |
| Desactivacion y reactivacion | 6 |
| Registro de horarios | 3 |
| Validaciones de horarios | 4 |
| Entrenador asignado | 3 |
| Permisos por rol | 10 |
| Total | 52 |

## 6. Ejecucion de pruebas del frontend

Desde la raiz del repositorio:

    cd frontend/web
    npm ci
    npm test

Para ejecutar las pruebas en modo de observacion:

    npm run test:watch

Para ejecutar un archivo de pruebas especifico:

    npm test -- src/__tests__/Clientes.test.jsx

## 7. Ejecucion de pruebas del backend

Desde la raiz del repositorio:

    cd backend/ms-clientes
    bash mvnw test

Posteriormente:

    cd ../ms-entrenadores
    bash mvnw test

## 8. Verificaciones adicionales

Desde frontend/web:

    npm run build
    npm run lint

Resultados obtenidos:

- Compilacion exitosa.
- ESLint sin errores reportados.
- 15 archivos de pruebas del frontend superados.
- 94 pruebas del frontend superadas.
- 49 pruebas del backend superadas.

## 9. Metodologia

Las pruebas del frontend utilizan componentes originales
de React y respuestas HTTP simuladas mediante mocks.

Se verifican formularios, validaciones, mensajes de
error, estados de carga, permisos y acciones del usuario.

Las pruebas se ejecutaron sin iniciar Docker, MySQL
ni los microservicios.

El desarrollo se realizo en la rama:

    test/clientes-entrenadores

Cada funcionalidad se incorporo mediante commits
independientes y pruebas previamente verificadas.

## 10. Alcance y limitaciones

- No se modifico el codigo funcional de los modulos.
- No se modificaron las configuraciones de Docker,
  MySQL, JWT, CORS ni vite.config.js.
- Las pruebas no modifican registros reales de MySQL.
- Los permisos del frontend no sustituyen la
  autorizacion del backend.
- La integracion real del componente EntrenadorAsignado
  con Programacion de Actividades queda pendiente.
- Las pruebas E2E y de integracion real quedan fuera
  del alcance de este trabajo.
- El porcentaje de pruebas superadas no representa
  el porcentaje de cobertura del codigo.

## 11. Conclusion

Las 143 pruebas ejecutadas finalizaron satisfactoriamente.
Se atiende el hallazgo TEST-09 dentro del alcance de
los modulos de Clientes y Entrenadores, incorporando
una infraestructura de testing reutilizable para
los demas integrantes del proyecto.

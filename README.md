# La Cueva del Tintal - Modulo de Productos e Inventario

Evidencia **GA7-220501096-AA2-EV01** - Codificacion de modulos del software segun requerimientos del proyecto.
SENA - Tecnologo en Analisis y Desarrollo de Software. Proyecto: *Sistema de Informacion para Bar y Servicios de Licor La Cueva del Tintal*.

Aprendiz: Natty Geimar Arias. Grupo 4 (John Alexander Toro Ramirez, Natty Geimar Arias, Juliana Restrepo Patino).

## Funcionalidades (CRUD con JDBC)

| Operacion | Productos | Categorias |
|-----------|-----------|------------|
| Insercion | Registra el producto y su inventario en una sola transaccion | Registra la categoria |
| Consulta | Lista todos, busca por codigo y por nombre (`LIKE`), alerta de stock bajo | Lista todas |
| Actualizacion | Actualiza producto e inventario en una sola transaccion | Actualiza nombre y descripcion |
| Eliminacion | Elimina el producto (el inventario se borra en cascada) | Elimina si no tiene productos |

Todas las consultas usan `PreparedStatement` para evitar inyeccion SQL.

## Tecnologias

- Java 21, Java Swing (interfaz grafica)
- MySQL Server 8 (MySQL80) + MySQL Connector/J 9.1.0 (JDBC)
- Maven (se abre directamente en NetBeans)
- Git y GitHub (versionamiento)

## Arquitectura (3 capas, MVC + DAO + Factory)

```
src/main/java/com/cuevadeltintal/
├── conexion/      ConexionDB (JDBC), DAOFactory
├── modelo/        Categoria, Producto
├── dao/           CategoriaDAO, ProductoDAO (interfaces)
│   └── impl/      CategoriaDAOImpl, ProductoDAOImpl (JDBC)
├── servicio/      CategoriaService, ProductoService, ValidacionException (reglas de negocio)
├── controlador/   CategoriaController, ProductoController
├── vista/         VentanaPrincipal, PanelProductos, PanelCategorias (Swing)
└── principal/     Main (aplicacion), PruebaCrudConsola (prueba CRUD por consola)
database/cueva_tintal.sql   Script con las 13 tablas del modelo logico y datos iniciales
```

## Estandares de codificacion

- **Paquetes:** minusculas con dominio invertido (`com.cuevadeltintal.dao.impl`).
- **Clases e interfaces:** PascalCase y sustantivos (`ProductoDAOImpl`, `ConexionDB`).
- **Metodos:** camelCase y verbos (`registrarProducto`, `buscarPorNombre`).
- **Variables y atributos:** camelCase descriptivo (`cantidadDisponible`, `precioVenta`).
- **Constantes:** MAYUSCULAS con guion bajo (`SQL_INSERTAR_PRODUCTO`).
- **Componentes Swing:** prefijo del tipo (`txtNombre`, `cmbCategoria`, `btnGuardar`, `tblProductos`).

## Como ejecutar

1. En MySQL Workbench abra y ejecute `database/cueva_tintal.sql` (crea el schema `cueva_tintal`).
2. En `src/main/resources/configuracion.properties` escriba la contrasena de su usuario `root` en `db.contrasena`.
3. En NetBeans: **File > Open Project** y seleccione la carpeta `LaCuevaDelTintal` (NetBeans la reconoce como proyecto Maven y descarga el driver JDBC).
4. Clic derecho en el proyecto > **Clean and Build** y luego **Run** (clase principal `com.cuevadeltintal.principal.Main`).
5. Opcional: clic derecho en `PruebaCrudConsola.java` > **Run File** para ver las 4 operaciones CRUD en consola.

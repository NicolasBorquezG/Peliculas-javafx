# VideoClub CineClic

Aplicación de escritorio para administrar el catálogo de películas de un videoclub. Está desarrollada con JavaFX, Maven y Oracle Database, y permite gestionar películas físicas y digitales, sus clientes y el flujo de estados de alquiler.

## Funcionalidades

- Registrar películas físicas o digitales.
- Asociar una película a un cliente mediante RUT.
- Reutilizar clientes existentes al introducir un RUT conocido.
- Buscar por código, RUT o nombre del cliente.
- Filtrar el catálogo por tipo de película.
- Editar los datos de una película.
- Avanzar el estado de alquiler:
  `Disponible` -> `Reservada` -> `En alquiler` -> `Devuelta`.
- Eliminar películas que todavía no han sido devueltas.
- Mostrar cantidad de películas, costo total y descuentos aplicados.
- Aplicar un descuento del 10% a las películas de clientes con tres o más registros.
- Diferenciar visualmente los estados mediante colores.

## Tecnologías

- Java 17
- JavaFX 21
- Maven
- Oracle Database
- JDBC y Oracle JDBC (`ojdbc11`)
- Oracle Wallet (`oraclepki`)
- Lombok
- FXML y CSS

## Requisitos

- JDK 17 o superior.
- Maven 3.8 o superior.
- Acceso a una instancia de Oracle Database.
- Wallet de Oracle configurado, si la conexión usa TNS.
- Conectividad de red hacia el servidor Oracle.

Comprueba las herramientas instaladas:

```bash
java -version
mvn -version
```

## Configuración de la base de datos

El script [`scripts/peliculas_oracle.sql`](scripts/peliculas_oracle.sql) crea las tablas `cliente` y `pelicula`, sus restricciones y datos de prueba.

Ejecuta el script en el esquema de desarrollo con SQL Developer, SQLcl o SQL*Plus:

```sql
@scripts/peliculas_oracle.sql
```

El script elimina las tablas existentes antes de crear las nuevas. Úsalo únicamente en una base de datos de desarrollo.

La conexión se define en [`ConexionBD.java`](src/main/java/cl/elprofecarreno/app/conexion/ConexionBD.java):

```java
private static final String RUTA_WALLET = "...";
private static final String URL = "jdbc:oracle:thin:@<alias>?TNS_ADMIN=" + RUTA_WALLET;
private static final String USUARIO = "...";
private static final String CLAVE = "...";
```

Reemplaza estos valores por los de tu entorno. La ruta del wallet debe apuntar al directorio que contiene `tnsnames.ora`, y el alias debe existir en ese archivo.

> **Seguridad:** el archivo actual contiene una ruta de wallet y credenciales específicas del entorno. Antes de compartir el proyecto, reemplázalos por variables de entorno o por un archivo de configuración local excluido del control de versiones. Nunca publiques credenciales reales ni archivos del wallet.

## Ejecución

Desde la raíz del proyecto:

```bash
mvn clean javafx:run
```

La clase principal configurada en `pom.xml` es:

```text
cl.elprofecarreno.app/cl.elprofecarreno.app.App
```

## Estado actual del repositorio

El controlador y el módulo hacen referencia a clases de los paquetes `dao` y `dao.entity`, pero esas clases no están incluidas en `src/main/java`. Por esta razón, una compilación limpia falla actualmente con errores de símbolos no encontrados.

Para que el proyecto compile, deben añadirse al repositorio las clases fuente correspondientes a:

- `PeliculaDAO` y `PeliculaDAOImpl`.
- `ClienteDAO` y `ClienteDAOImpl`.
- `DAOException`.
- Las entidades `Pelicula`, `PeliculaFisica`, `PeliculaDigital`, `Cliente` y sus enumeraciones.

Puedes verificar el estado de compilación con:

```bash
mvn clean compile
```

## Reglas de negocio

Las reglas están concentradas en [`ReglasNegocio.java`](src/main/java/cl/elprofecarreno/app/util/ReglasNegocio.java):

- Máximo de 5 películas por cliente.
- Máximo de 8 películas físicas no devueltas.
- Máximo de 6 películas digitales no devueltas.
- Descuento del 10% desde 3 películas por cliente.

La interfaz también aplica estas reglas:

- El código debe tener formato `PEL` seguido de cuatro dígitos.
- El año debe estar entre 1900 y 2100.
- La duración debe estar entre 1 y 300 minutos.
- Las horas de alquiler deben estar entre 1 y 72.
- Solo se puede avanzar al estado siguiente.
- Las películas devueltas no se pueden editar, eliminar ni avanzar.

## Modelo de datos

### `cliente`

- `id_cliente`: identificador generado automáticamente.
- `rut`: RUT único del cliente.
- `nombre_completo`: nombre del cliente.
- `telefono`: teléfono de nueve dígitos.

### `pelicula`

- `id_pelicula`: identificador generado automáticamente.
- `codigo`: código único con formato `PEL0001`.
- `titulo`, `anio`, `duracion_minutos`, `genero`, `estado`, `tipo`.
- `id_cliente`: referencia al cliente.
- Campos de película física: `formato_disco`, `estado_conservacion`.
- Campos de película digital: `resolucion`, `horas_alquiler`.

## Estructura del proyecto

```text
src/main/java/
├── module-info.java
└── cl/elprofecarreno/app/
    ├── App.java                    # Punto de entrada JavaFX
    ├── conexion/                   # Conexión JDBC con Oracle
    ├── controller/
    │   ├── HomeController.java     # Interfaz y operaciones principales
    │   └── dto/                    # Objetos para la vista
    └── util/
        └── ReglasNegocio.java      # Constantes de reglas de negocio

src/main/resources/
├── styles/styles.css
└── views/home.fxml

scripts/
└── peliculas_oracle.sql            # Esquema y datos de prueba
```

Los paquetes `dao` y `dao.entity` aparecen referenciados por el controlador, pero actualmente no están presentes en el árbol fuente.

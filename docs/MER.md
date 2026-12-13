# Modelo entidad-relación – Disquería "El Popular"

![MER](MER.png)

(El archivo `mer.mmd` es el código fuente del diagrama, en Mermaid.)

## Cómo se obtuvo y por qué está en 3FN

* **Una tabla por entidad**: `cliente` y `lanzamiento`. Cada cliente puede tener muchos lanzamientos asociados
  (1:N, `lanzamiento.rut_cliente`). La clave primaria de `cliente` es el RUT; la de `lanzamiento`, el código de catálogo.
* **Herencia a tablas**: lo común a los tres tipos vive en `lanzamiento` y lo propio de cada tipo en
  `vinilo`, `cd` y `formato_digital`. La clave primaria de cada tabla hija es también clave foránea hacia
  `lanzamiento.codigo` (relación 1 a 0..1) con `ON DELETE CASCADE`. Así ningún campo propio de un tipo queda como
  columna vacía en los otros dos tipos. Como el código es la clave de todas las tablas, no puede repetirse entre tipos.
* **Revisable**: el detalle del daño (`detalle_revision`, puede ser nulo) está solo en `vinilo` y `cd`, que son los
  únicos tipos que implementan la interfaz; `formato_digital` no lo tiene.
* **1FN**: todos los atributos son atómicos (no hay listas dentro de una columna).
* **2FN**: no hay dependencias parciales: todas las claves primarias son de una sola columna.
* **3FN**: no hay dependencias transitivas. Los datos del cliente (nombre, teléfono) están en `cliente` y no se
  repiten en cada lanzamiento; el costo **no** se guarda porque se calcula a partir de los datos del tipo y de la
  cantidad de lanzamientos del cliente (evita redundancia).
* **Integridad**: `PRIMARY KEY` en `cliente.rut` y `lanzamiento.codigo`; `CHECK ... IN (...)` para las listas
  cerradas (tipo, estado, velocidad, estuche, calidad) y `CHECK` para los rangos (año, unidades, gramaje, discos,
  días de licencia, largo del nombre y del teléfono). Son las mismas reglas que valida el modelo en Java.

El script `sql/01_crear_tablas.sql` implementa exactamente este modelo.

# Disquería "El Popular" – Arriendo de música

Aplicación de escritorio (JavaFX + MySQL) para registrar y controlar el arriendo de lanzamientos musicales
(vinilos, CD y formatos digitales) de una disquería. Proyecto de la Evaluación Final Transversal
DSY1102 – Programación Orientada a Objetos.

> Todos los datos (clientes, RUT, teléfonos, lanzamientos) son **ficticios**.

## 1. Qué necesitas instalado

| Herramienta | Versión | Para qué |
|---|---|---|
| JDK | 21 | compilar y ejecutar |
| IntelliJ IDEA (o Maven 3.9+) | cualquiera reciente | abrir el proyecto y bajar dependencias |
| Docker Desktop | cualquiera reciente | levantar MySQL sin instalarlo |

## 2. Cómo ponerlo a andar (primera vez)

1. **Abre una terminal en esta carpeta** (donde está `docker-compose.yml`) y levanta la base de datos:
   ```bash
   docker compose up -d
   ```
2. **Espera ~20 segundos** la primera vez. MySQL crea la base, las tablas y los datos de ejemplo
   leyendo los scripts de la carpeta `sql/`. Para ver que terminó:
   ```bash
   docker compose logs mysql | grep "ready for connections"
   ```
   (debe aparecer dos veces; la segunda es la definitiva).
3. **Abre el proyecto en IntelliJ** (`File > Open` y elige la carpeta o el `pom.xml`) y espera a que Maven
   baje las dependencias.
4. **Ejecuta la clase `com.disqueria.App`**: clic derecho > *Run 'App.main()'*.
   También sirve desde la terminal: `mvn javafx:run`.

Al abrir la ventana debe aparecer la tabla con 10 lanzamientos y el mensaje verde
*"Datos cargados desde la base de datos."*

## 3. Datos de conexión (están en `ConexionBD.java` y en `docker-compose.yml`)

| Dato | Valor |
|---|---|
| Servidor | `localhost` |
| Puerto | `3309` (el 3306 queda libre por si tienes otro MySQL; si ya usas el 3309, cámbialo en los dos archivos) |
| Base de datos | `disqueria` |
| Usuario de la app | `disqueria_app` (solo SELECT, INSERT, UPDATE, DELETE) |
| Clave | `Disqueria2026` |
| Root (solo administración) | `RootDisqueria2026` |

Para mirar la base con Workbench/DBeaver usa esos mismos datos.

## 4. Comandos útiles

```bash
docker compose up -d          # encender la base
docker compose stop           # apagarla (los datos se conservan)
docker compose down -v        # BORRA todo y vuelve a crear la base con los datos de ejemplo
docker compose logs -f mysql  # ver qué está haciendo MySQL
```

> Los scripts de `sql/` se ejecutan **solo cuando el volumen está vacío**. Si cambias un script,
> haz `docker compose down -v` y luego `docker compose up -d`.

## 5. Problemas frecuentes

| Mensaje / síntoma | Causa y solución |
|---|---|
| *"No se pudo leer la base de datos. ¿Está encendido Docker?"* | Docker apagado o MySQL aún arrancando. `docker compose up -d`, espera y reabre la app. |
| `Communications link failure` | Igual que arriba, o el puerto 3309 está ocupado: cambia `127.0.0.1:3309:3306` en `docker-compose.yml` **y** el puerto en `ConexionBD.java`. |
| `Access denied for user 'disqueria_app'` | Quedó un volumen antiguo con otra clave. `docker compose down -v` y de nuevo `up -d`. |
| `Public Key Retrieval is not allowed` | En `ConexionBD.URL` agrega al final `?allowPublicKeyRetrieval=true&useSSL=false`. |
| Las tildes o la ñ salen como `?` o `Ã³` | Falta `SET NAMES utf8mb4` o el volumen se creó con otra codificación: `down -v` y `up -d`. |
| `Error: JavaFX runtime components are missing` | El proyecto no se abrió como proyecto Maven (sin `pom.xml`/`module-info.java` IntelliJ no pone JavaFX en el module path). Ábrelo con `File > Open` sobre el `pom.xml` y recarga Maven. |

## 6. Estructura del proyecto

```
DisqueriaElPopular/
├── docker-compose.yml          MySQL 8.4 en Docker
├── pom.xml                     dependencias: JavaFX 21 y mysql-connector-j
├── sql/
│   ├── 01_crear_tablas.sql     esquema (PK, FK, CHECK) y permisos mínimos
│   └── 02_datos_ejemplo.sql    5 clientes y 10 lanzamientos ficticios
├── docs/                       ficha aprobada (.docx) y modelo entidad-relación (MER.md, MER.png)
└── src/main/
    ├── java/module-info.java            módulo: requires javafx.*, java.sql, mysql.connector.j
    ├── java/com/disqueria/
    │   ├── App.java                     arranque (main -> launch())
    │   ├── model/                       LanzamientoMusical (abstracta), Vinilo, CD, FormatoDigital,
    │   │                                Cliente, Revisable (interfaz); validan sus propios datos
    │   ├── dao/                         ConexionBD, interfaces LanzamientoDao/ClienteDao y sus MySql*
    │   ├── repository/                  LanzamientoRepository (reglas R2/R3), ClienteRepository
    │   └── controller/                  MainController, LanzamientoFormController
    └── resources/com/disqueria/view/    main-view.fxml, lanzamiento-form-view.fxml, estilos.css
```

Flujo de una operación (por ejemplo, guardar un lanzamiento):

```
Formulario (FXML) → LanzamientoFormController.onGuardar() → constructor del modelo (valida con IllegalArgumentException)
   → LanzamientoRepository.insertar() (reglas R2/R3) → MySqlLanzamientoDao (tabla padre y luego tabla hija)
   → MySQL → lista en memoria → MainController.refrescarTabla() → ObservableList → TableView
```

Los errores de validación y de reglas del negocio salen como `IllegalArgumentException` con el formato
`"Campo: mensaje"` y los errores de la base de datos como `SQLException`; los dos se muestran en pantalla.

**Padre e hija sin transacciones.** `lanzamiento` (padre) y `vinilo`/`cd`/`formato_digital` (hijas) se escriben con
dos sentencias seguidas. Si falla la segunda al insertar, el DAO borra la fila padre recién creada; si falla al
actualizar, el repositorio vuelve a escribir los datos anteriores. Si en ese momento también se pierde la conexión,
la base podría quedar con un cambio a medias (la validación en Java replica los `CHECK`, por lo que ese es el único caso).

## 7. Reglas del negocio

| Tema | Regla |
|---|---|
| Vinilo | $6.000; +$1.500 si pesa 180 g o más. Gramaje de 120 a 200 g; velocidad 33, 45 o 78 RPM |
| CD | $3.000; +$1.000 por cada disco adicional al primero. Estuche: Jewel Case, Digipack o Edición especial; de 1 a 4 discos |
| Formato digital | $2.000; +$1.500 si la calidad es FLAC o WAV; −$500 si la licencia dura 3 días o menos. Licencia de 1 a 30 días |
| Estado (en este orden) | Disponible, Arrendado, En revisión, Dado de baja (todo lanzamiento nuevo parte en *Disponible*) |
| Código | Vinilo y CD: 4 letras + 2 dígitos (`VINL12`) o 2 letras + 4 dígitos (`CD0415`). Digital: 3 letras + 3 dígitos (`DIG104`). No se repite entre tipos y no se modifica |
| Revisable | Solo vinilos y CD pueden registrar un daño (pasan a *En revisión*); el formato digital no |
| R2 | Máximo 4 lanzamientos *Arrendados* por cliente |
| R3 | Máximo arrendados a la vez: 4 vinilos, 8 CD y 10 formatos digitales |
| R4 | Si un cliente tiene 3 o más lanzamientos asociados, cada uno de ellos cuesta 10 % menos (se cuentan todos sus lanzamientos, sin importar el estado) |
| I1 | Tema vinilo: fondo `#1C1C1C`, paneles crema `#F3E9D2`, acentos rojo `#C0392B` y mostaza `#E1A940` en botones y encabezados de tabla (`estilos.css`) |

Los precios son los de la ficha del caso; no son una tarifa oficial.

## 8. Trabajo con Git (reglas del profesor)

- El repositorio en GitHub es **público** y se agrega al compañero como colaborador (y al docente, si lo pide).
- Cada integrante hace sus *commits* en **su propia rama** (por ejemplo `alumno1` y `alumno2`). Nadie trabaja en `main`/`master`.
- Uno de los dos abre el **Pull Request** hacia `main` cuando el trabajo está listo; `main`/`master` no se toca directamente.
- La cuenta de GitHub se crea con correo personal (no el institucional).
- Los archivos de `target/`, `.idea/` y `*.iml` no se suben (`.gitignore`).

```bash
# El repositorio se crea en GitHub (público, con README) para que exista la rama main.
git clone https://github.com/<usuario>/DisqueriaElPopular.git
cd DisqueriaElPopular
git checkout -b alumno1          # (el compañero: git checkout -b alumno2)
# ... copiar/crear los archivos del proyecto ...
git add .
git commit -m "Descripcion corta de lo que hice"
git push -u origin alumno1
# Luego, en GitHub: Compare & pull request  (base: main  <-  compare: alumno1)
```

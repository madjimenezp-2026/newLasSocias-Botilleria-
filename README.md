# LasSocias – Botillería

Aplicación de escritorio (JavaFX + MySQL) para registrar y controlar el inventario de una botillería:
cervezas, vinos y destilados, cada uno con su proveedor. Proyecto de la Evaluación Final Transversal
DSY1102 – Programación Orientada a Objetos (caso propuesto por la pareja Javiera Connell y Madelin Jiménez).

> Todos los datos (proveedores, RUT, teléfonos, licores) son **ficticios**.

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
4. **Ejecuta la clase `com.lassocias.App`**: clic derecho > *Run 'App.main()'*.
   También sirve desde la terminal: `mvn javafx:run`.

Al abrir la ventana debe aparecer la tabla con 12 licores (5 cervezas, 3 vinos y 4 destilados) y el mensaje verde
*"Datos cargados desde la base de datos."*

## 3. Datos de conexión (están en `ConexionBD.java` y en `docker-compose.yml`)

| Dato | Valor |
|---|---|
| Servidor | `localhost` |
| Puerto | `3310` (el 3306 queda libre por si tienes otro MySQL) |
| Base de datos | `lassocias` |
| Usuario de la app | `lassocias_app` (solo SELECT, INSERT, UPDATE, DELETE) |
| Clave | `Socias2026` |
| Root (solo administración) | `RootSocias2026` |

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
| `Communications link failure` | Igual que arriba, o el puerto 3310 está ocupado: cambia `127.0.0.1:3310:3306` en `docker-compose.yml` **y** el puerto en `ConexionBD.java`. |
| `Access denied for user 'lassocias_app'` | Quedó un volumen antiguo con otra clave. `docker compose down -v` y de nuevo `up -d`. |
| `Public Key Retrieval is not allowed` | En `ConexionBD.URL` agrega al final `?allowPublicKeyRetrieval=true&useSSL=false`. |
| Las tildes o la ñ salen como `?` o `Ã³` | Falta `SET NAMES utf8mb4` o el volumen se creó con otra codificación: `down -v` y `up -d`. |
| `Error: JavaFX runtime components are missing` | El proyecto no se abrió como proyecto Maven (sin `pom.xml`/`module-info.java` IntelliJ no pone JavaFX en el module path). Ábrelo con `File > Open` sobre el `pom.xml` y recarga Maven. |

## 6. Estructura del proyecto

```
LasSocias/
├── docker-compose.yml          MySQL 8.4 en Docker
├── pom.xml                     dependencias: JavaFX 21 y mysql-connector-j
├── sql/
│   ├── 01_crear_tablas.sql     esquema (PK, FK, UNIQUE, CHECK) y permisos mínimos
│   └── 02_datos_ejemplo.sql    5 proveedores y 12 licores ficticios
├── docs/                       ficha aprobada (.docx) y modelo entidad-relación (MER.md, MER.png)
└── src/main/
    ├── java/module-info.java            módulo: requires javafx.*, java.sql, mysql.connector.j
    ├── java/com/lassocias/
    │   ├── App.java                     arranque (main -> launch())
    │   ├── model/                       Licor (abstracta), Cerveza, Vino, Destilado,
    │   │                                Proveedor, Refrigerable (interfaz). Cada clase valida sus propios datos
    │   ├── dao/                         ConexionBD, interfaces LicorDao/ProveedorDao y sus MySql*
    │   │                                (un DAO por tabla: licor y proveedor)
    │   ├── repository/                  LicorRepository (regla R4), ProveedorRepository
    │   └── controller/                  MainController, LicorFormController
    └── resources/com/lassocias/view/    main-view.fxml, licor-form-view.fxml, estilos.css
```

Los valores que antes eran listas cerradas (estado, estilo, formato, cepa, crianza, categoría)
son `String` con sus opciones en un arreglo dentro de la clase del modelo; cuando algo no es válido se lanza
`IllegalArgumentException` con el mensaje (`"Campo: qué corregir"`) y los errores de base de datos viajan
como `SQLException`. No hay `enum` ni excepciones propias.

Flujo de una operación (por ejemplo, guardar un licor):

```
Formulario (FXML) → LicorFormController.onGuardar() → new Cerveza(...) (el modelo valida)
   → LicorRepository.validarReglas() → LicorRepository.insertar()
   → LicorDao (MySqlLicorDao) → MySQL → lista en memoria → MainController.refrescarTabla()
   → ObservableList → TableView
```

## 7. Reglas del negocio

| Tema | Regla |
|---|---|
| Precio de venta | Se calcula a partir del costo base y se redondea al peso más cercano |
| Cerveza | costo base × 1,25; +$500 si es IPA; +$2.000 si el formato es barril |
| Vino | costo base × 1,35; +$3.000 si es Reserva; +$8.000 si es Gran Reserva |
| Destilado | costo base × 1,45; +$1.500 por cada año de añejamiento |
| Estado (en este orden) | Por recibir, En bodega, En exhibición, Vendido (todo licor nuevo parte en *Por recibir*) |
| Código | Prefijo según el tipo, guion y cuatro dígitos: `CER-0123`, `VIN-0045`, `DES-0007`. No se repite y no se modifica |
| Rangos | Volumen 50 a 5.000 ml; grado alcohólico 0,5 a 70 (un decimal); costo base $500 a $500.000; cosecha 1990 hasta el año actual; añejamiento 0 a 30 años |
| Proveedor | RUT con dígito verificador, nombre de la empresa y teléfono de 9 dígitos. Un proveedor abastece muchos licores |
| R4 | Si un proveedor tiene 3 o más licores registrados, el precio de cada uno de ellos baja 10 % |
| C3 | Cerveza y vino son refrigerables (interfaz `Refrigerable`): cerveza 4 °C; vino blanco 8 °C y tinto 16 °C. El destilado no |
| I1 | Colores de la botillería: burdeos, dorado, crema y carbón (`estilos.css`) |

Los precios y costos son estimaciones razonables para una botillería en Chile; no son una tarifa oficial.

## 8. Trabajo con Git (reglas del profesor)

- El repositorio en GitHub es **público** y se agrega a la compañera como colaboradora (y al docente, si lo pide).
- Cada integrante hace sus *commits* en **su propia rama**: `alumno1` (Javiera) y `alumno2` (Madelin). Nadie trabaja en `main`/`master`.
- Uno de los dos abre el **Pull Request** hacia `main` cuando el trabajo está listo; `main`/`master` no se toca directamente.
- La cuenta de GitHub se crea con correo personal (no el institucional).
- Los archivos de `target/`, `.idea/` y `*.iml` no se suben (`.gitignore`).

```bash
# El repositorio se crea en GitHub (público, con README) para que exista la rama main.
git clone https://github.com/<usuario>/LasSocias.git
cd LasSocias
git checkout -b alumno1          # (la compañera: git checkout -b alumno2)
# ... copiar/crear los archivos del proyecto ...
git add .
git commit -m "Descripcion corta de lo que hice"
git push -u origin alumno1
# Luego, en GitHub: Compare & pull request  (base: main  <-  compare: alumno1)
```

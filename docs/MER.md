# Modelo entidad-relación – LasSocias (Botillería)

![MER](MER.png)

(El archivo `mer.mmd` es el código fuente del diagrama, en Mermaid.)

## Cómo se obtuvo y por qué está en 3FN

* **Dos tablas**, tal como pide la ficha aprobada ("tablas `licor` y `proveedor`, con clave foránea del licor al
  proveedor"): `proveedor` y `licor`. La clase abstracta `Licor` y sus tres subclases (`Cerveza`, `Vino`,
  `Destilado`) se guardan **en la misma tabla `licor`**; la columna `tipo` dice de cuál clase es cada fila.
* **Datos propios de cada tipo**: las columnas `estilo`/`formato` (cerveza), `cepa`/`anio_cosecha`/`crianza` (vino)
  y `categoria`/`anios_anejamiento` (destilado) aceptan `NULL`, porque solo se usan en las filas de su tipo.
  Los `CHECK` `chk_licor_cerveza`, `chk_licor_vino` y `chk_licor_destilado` exigen que, según el `tipo`, sus
  columnas estén completas y con valores válidos; así la base no deja guardar una cerveza sin estilo.
* **Relación 1:N**: un proveedor abastece muchos licores (`proveedor_id` es clave foránea en `licor`).
  Un licor tiene un solo proveedor.
* **1FN**: todos los atributos son atómicos (no hay listas dentro de una columna).
* **2FN**: no hay dependencias parciales: las dos claves primarias son de una sola columna (`id`).
* **3FN**: no hay dependencias transitivas. Los datos del proveedor (RUT, nombre de la empresa, teléfono) están
  en `proveedor` y no se repiten en cada licor; el precio de venta **no** se guarda porque se calcula con el
  costo base y los datos del tipo (evita redundancia), y el descuento R4 depende de cuántos licores tiene el
  proveedor, así que tampoco se guarda.
* **Integridad**: `UNIQUE` en `proveedor.rut` y en `licor.codigo` (así el código es único entre los tres tipos,
  porque están en la misma tabla); `CHECK` para rangos y listas cerradas (volumen, grado, costo, estado, tipo y
  los datos de cada tipo).
* **Qué valida el programa y no la base**: que el prefijo del código coincida con el tipo (`CER` para cerveza,
  `VIN` para vino, `DES` para destilado) y que el RUT tenga dígito verificador correcto. Esas reglas están en
  las clases del modelo (`Licor`, `Proveedor`).

El script `sql/01_crear_tablas.sql` implementa exactamente este modelo.

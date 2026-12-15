# Modelo Entidad-Relación (MER) — Cafetería y Pastelería Zeppeli

## 1. Diagrama Entidad-Relación (Cardinalidad `1 : N`)

```text
+-----------------------------------+
|              CLIENTE              |
+-----------------------------------+
| PK | rut             | VARCHAR(12)|
|    | nombre_completo | VARCHAR(100)|
|    | telefono        | VARCHAR(9) |
|    | correo          | VARCHAR(100)|
+-----------------------------------+
                 | 1
                 |
                 | solicita
                 |
                 | N
+---------------------------------------------------------------+
|                        SERVICIO_EVENTO                        |
+---------------------------------------------------------------+
| PK | codigo            | VARCHAR(8)                           |
| FK | rut_cliente       | VARCHAR(12) -> CLIENTE(rut)          |
|    | tipo_servicio     | ENUM('COFFEE_BREAK','CAJA_CATERING') |
|    | nombre            | VARCHAR(120)                         |
|    | cantidad          | INT                                  |
|    | estado            | ENUM('SOLICITADO','EN_PREPARACION',  |
|    |                   |      'EN_MONTAJE_O_DESPACHO',        |
|    |                   |      'FINALIZADO')                   |
|    | asistentes        | INT NULL           (CoffeeBreak)     |
|    | tipo_cafe         | VARCHAR(30) NULL   (CoffeeBreak)     |
|    | modalidad_montaje | VARCHAR(30) NULL   (CoffeeBreak)     |
|    | variedad_surtido  | VARCHAR(30) NULL   (CajaCatering)    |
|    | tipo_empaque      | VARCHAR(30) NULL   (CajaCatering)    |
+---------------------------------------------------------------+
```

## 2. Diccionario de Datos y Reglas de Integridad

### Tabla `cliente`
- **`rut`** (`VARCHAR(12)`, `PK`): Identificador único del cliente (formato chileno de 7 u 8 dígitos + guion + dígito verificador, ej. `7654321-5`, `18456789-K`).
- **`nombre_completo`** (`VARCHAR(100)`, `NOT NULL`): Nombre y apellido del cliente (mínimo 3 caracteres validados en la aplicación).
- **`telefono`** (`VARCHAR(9)`, `NOT NULL`): Teléfono de contacto de 9 dígitos numéricos.
- **`correo`** (`VARCHAR(100)`, `NOT NULL`): Correo electrónico válido del cliente.

### Tabla `servicio_evento`
- **`codigo`** (`VARCHAR(8)`, `PK`): Código único del servicio con formato `ZEP-0000` (ej. `ZEP-0104`, `ZEP-2089`).
- **`rut_cliente`** (`VARCHAR(12)`, `FK`, `NOT NULL`): Referencia a `cliente(rut)` con `ON UPDATE CASCADE` (propaga cambios de RUT si ocurrieran) y `ON DELETE RESTRICT` (impide eliminar un cliente con servicios asociados).
- **`tipo_servicio`** (`ENUM('COFFEE_BREAK', 'CAJA_CATERING')`, `NOT NULL`): Discriminador de herencia en tabla única (*Single Table Inheritance*) para instanciar `CoffeeBreak` o `CajaCatering`.
- **`nombre`** (`VARCHAR(120)`, `NOT NULL`): Nombre descriptivo del servicio o evento.
- **`cantidad`** (`INT`, `NOT NULL`): Cantidad de unidades/servicios contratados (rango de negocio `1..50`).
- **`estado`** (`ENUM(...)`, `NOT NULL`, `DEFAULT 'SOLICITADO'`): Flujo secuencial de estados (`SOLICITADO` -> `EN_PREPARACION` -> `EN_MONTAJE_O_DESPACHO` -> `FINALIZADO`).
- **Columnas específicas de `CoffeeBreak`** (`NULL` cuando `tipo_servicio = 'CAJA_CATERING'`):
  - `asistentes` (`INT NULL`): Número de asistentes (`10..100`).
  - `tipo_cafe` (`VARCHAR(30) NULL`): `"Grano Tradicional"`, `"Espresso Gourmet"`, `"Descafeinado"` o `"Mixto"`.
  - `modalidad_montaje` (`VARCHAR(30) NULL`): `"Autoservicio"` o `"Con Barista"`.
- **Columnas específicas de `CajaCatering`** (`NULL` cuando `tipo_servicio = 'COFFEE_BREAK'`):
  - `variedad_surtido` (`VARCHAR(30) NULL`): `"Dulce"`, `"Salado"` o `"Mixto"`.
  - `tipo_empaque` (`VARCHAR(30) NULL`): `"Estándar"` o `"Corporativo Premium"`.

> **Nota sobre precios base:** La tabla `servicio_evento` no almacena `precio_base`, ya que las tarifas base son constantes de negocio definidas en el dominio (`$25.000` para `CoffeeBreak` y `$14.000` para `CajaCatering`) y los totales se calculan polimórficamente en Java.

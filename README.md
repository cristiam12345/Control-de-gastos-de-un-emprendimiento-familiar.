# Cajita Familiar

> **Slogan:** *"Control inteligente para tu emprendimiento familiar"*

**Cajita Familiar** es una aplicación Android nativa desarrollada en **Java** con **Material Design 3**, diseñada para que los emprendimientos familiares puedan registrar, organizar y controlar sus gastos operativos, presupuestos por categoría y proveedores de forma sencilla, visual y sin conexión a internet mediante **SQLite** y **SharedPreferences**.

---

## Tabla de Contenidos

1. [Identidad Visual](#identidad-visual)
2. [Problemática que Resuelve](#problemática-que-resuelve)
3. [Características Principales](#características-principales)
4. [Arquitectura y Estructura del Proyecto](#arquitectura-y-estructura-del-proyecto)
5. [Flujo de Navegación (Activities)](#flujo-de-navegación-activities)
6. [Modelo de Base de Datos (SQLite)](#modelo-de-base-de-datos-sqlite)
7. [Módulos CRUD Funcionales](#módulos-crud-funcionales)
8. [Persistencia de Sesión y Preferencias](#persistencia-de-sesión-y-preferencias)
9. [Validación de Formularios](#validación-de-formularios)
10. [Instalación y Ejecución](#instalación-y-ejecución)
11. [Credenciales Demo](#credenciales-demo)

---

## Identidad Visual

- **Nombre del aplicativo:** Cajita Familiar
- **Slogan:** *"Control inteligente para tu emprendimiento familiar"*
- **Logo:** Emblema vectorial personalizado (`res/drawable/ic_app_logo.xml` y `ic_launcher_*`) compuesto por una alcancía/caja comercial familiar en tonos **Verde Esmeralda (`#0F766E`)** y **Ámbar Dorado (`#F59E0B`)**, simbolizando el cuidado conjunto de las finanzas del negocio.
- **Paleta de colores:**
  - Primario: Verde Esmeralda (`#0F766E` / `#14B8A6`)
  - Secundario: Ámbar Dorado (`#F59E0B` / `#D97706`)
  - Acento Proveedores: Índigo (`#4F46E5`)
  - Alertas / Pendientes: Coral (`#E11D48`)
  - Superficies: Fondo menta neutro (`#F1F6F5`) con tarjetas elevadas blancas (`#FFFFFF`)

---

## Problemática que Resuelve

Muchos emprendimientos familiares mezclan gastos del hogar con egresos del negocio, olvidan pagos pendientes a proveedores o desconocen cuánto gastan mensualmente en insumos, empaques o servicios. **Cajita Familiar** centraliza el control financiero diario en una interfaz clara y colorida para tomar mejores decisiones.

---

## Características Principales

- **Splash Screen animado** con logo, nombre, slogan y verificación automática de sesión.
- **Registro e Inicio de Sesión** con validación de campos, verificación de duplicados y persistencia en SQLite.
- **Panel Principal (Dashboard)** con indicadores en tiempo real:
  - Total gastado acumulado.
  - Monto total pendiente por pagar.
  - Barra de progreso de consumo frente al presupuesto mensual global.
  - Selector de moneda (`$`, `S/`, `COP`, `MX$`, `€`) persistido en `SharedPreferences`.
- **Tres módulos CRUD completos** (Crear, Consultar/Listar, Actualizar, Eliminar y Buscar/Filtrar).
- **Retroalimentación inmediata** mediante mensajes `Toast` y diálogos de confirmación Material 3.

---

## Arquitectura y Estructura del Proyecto

```text
app/src/main/java/com/cajitafamiliar/app/
├── MainActivity.java                 # Menú principal y resumen financiero (Dashboard)
├── adapter/
│   ├── ExpenseAdapter.java           # Adaptador RecyclerView para Gastos
│   ├── CategoryAdapter.java          # Adaptador RecyclerView para Categorías
│   └── SupplierAdapter.java          # Adaptador RecyclerView para Proveedores
├── data/
│   ├── DatabaseHelper.java           # Gestor SQLiteOpenHelper (tablas, seed y consultas CRUD)
│   └── SessionManager.java           # Gestor SharedPreferences (sesión, moneda y filtros)
├── model/
│   ├── User.java                     # Entidad Usuario
│   ├── Category.java                 # Entidad Categoría y presupuesto
│   ├── Supplier.java                 # Entidad Proveedor
│   └── Expense.java                  # Entidad Gasto
├── ui/
│   ├── SplashActivity.java           # Pantalla de inicio animada
│   ├── LoginActivity.java            # Inicio de sesión + botón demo
│   ├── RegisterActivity.java         # Registro de usuario y emprendimiento
│   ├── ExpensesActivity.java         # Módulo CRUD 1: Control de Gastos
│   ├── CategoriesActivity.java       # Módulo CRUD 2: Categorías y Presupuestos
│   └── SuppliersActivity.java        # Módulo CRUD 3: Proveedores
└── util/
    └── ValidationUtils.java          # Validaciones de formularios y formateo de moneda/fecha
```

---

## Flujo de Navegación (Activities)

La aplicación cuenta con **7 Activities** conectadas mediante `Intent`:

```mermaid
flowchart LR
    Splash["SplashActivity"] -->|"Sesión recordada"| Main["MainActivity (Menú Principal)"]
    Splash -->|"Sin sesión activa"| Login["LoginActivity"]
    Login -->|"Crear cuenta"| Register["RegisterActivity"]
    Register -->|"Registro exitoso"| Main
    Login -->|"Login exitoso"| Main
    Main -->|"Módulo 1"| Expenses["ExpensesActivity (Gastos)"]
    Main -->|"Módulo 2"| Categories["CategoriesActivity (Categorías)"]
    Main -->|"Módulo 3"| Suppliers["SuppliersActivity (Proveedores)"]
    Main -->|"Cerrar sesión"| Login
```

---

## Modelo de Base de Datos (SQLite)

Base de datos local: `cajita_familiar.db` (versión 1) gestionada por `DatabaseHelper`.

```mermaid
erDiagram
    USUARIOS {
        INTEGER id PK
        TEXT nombre
        TEXT correo UK
        TEXT contrasena
        TEXT emprendimiento
        TEXT fecha_creacion
    }
    CATEGORIAS {
        INTEGER id PK
        TEXT nombre
        TEXT descripcion
        REAL presupuesto
        TEXT color_hex
    }
    PROVEEDORES {
        INTEGER id PK
        TEXT nombre
        TEXT telefono
        TEXT correo
        TEXT rubro
        TEXT direccion
        TEXT notas
    }
    GASTOS {
        INTEGER id PK
        TEXT concepto
        REAL monto
        TEXT fecha
        INTEGER categoria_id FK
        INTEGER proveedor_id FK
        TEXT metodo_pago
        TEXT estado
        TEXT notas
        TEXT usuario_registro
    }

    CATEGORIAS ||--o{ GASTOS : "clasifica"
    PROVEEDORES ||--o{ GASTOS : "suministra"
```

Al crearse la base de datos por primera vez (`onCreate`), se cargan datos iniciales de ejemplo (usuario demo, 5 categorías, 4 proveedores y 6 gastos) para facilitar la evaluación inmediata.

---

## Módulos CRUD Funcionales

### 1. Control de Gastos (`ExpensesActivity`)
- **Crear:** Formulario modal con concepto, monto, selector de fecha (`DatePickerDialog`), categoría, proveedor opcional, método de pago (`Efectivo`, `Transferencia`, `Tarjeta`, `Billetera Digital`), estado (`Pagado` / `Pendiente`) y notas.
- **Consultar / Listar:** Lista en tarjetas con indicador de color por categoría, estado visual y totales filtrados.
- **Actualizar:** Edición completa tocando la tarjeta o el botón de editar.
- **Eliminar:** Confirmación mediante `MaterialAlertDialogBuilder` y actualización en tiempo real.
- **Buscar / Filtrar:** Búsqueda en vivo por concepto, categoría, proveedor o notas + chips por estado (`Todos`, `Pagado`, `Pendiente`) + filtro desplegable por categoría.

### 2. Categorías y Presupuestos (`CategoriesActivity`)
- **Crear:** Nombre, presupuesto mensual, descripción y color distintivo.
- **Consultar / Listar:** Muestra gasto acumulado (`SUM` dinámico desde SQLite), presupuesto asignado y barra de progreso porcentual con alerta en rojo cuando se excede el límite.
- **Actualizar:** Modificación de nombre, presupuesto, descripción y color.
- **Eliminar:** Eliminación segura (`ON DELETE SET NULL` para conservar el historial de gastos).
- **Buscar / Filtrar:** Búsqueda por nombre/descripción + chips (`Todas`, `En presupuesto`, `Excedidas`).

### 3. Proveedores (`SuppliersActivity`)
- **Crear:** Nombre/razón social, teléfono/WhatsApp, correo opcional, rubro principal, dirección y notas.
- **Consultar / Listar:** Tarjetas con avatar inicial, insignia de rubro, teléfono y dirección.
- **Actualizar:** Edición completa de la ficha del proveedor.
- **Eliminar:** Confirmación antes de eliminar (`ON DELETE SET NULL` en gastos asociados).
- **Buscar / Filtrar:** Búsqueda por nombre, teléfono, rubro, dirección o notas + chips por rubro (`Todos`, `Insumos`, `Empaques`, `Servicios`, `Transporte`, `Otros`).

---

## Persistencia de Sesión y Preferencias

Gestionada en `SessionManager.java` mediante `SharedPreferences` (`cajita_familiar_prefs`):
- `is_logged_in`: Indica si existe una sesión iniciada.
- `remember_session`: Controla si `SplashActivity` omite el login en el siguiente arranque.
- `user_id`, `user_name`, `user_email`, `business_name`: Datos del usuario autenticado mostrados en el encabezado del Dashboard.
- `currency_symbol`: Símbolo monetario preferido (`$`, `S/`, `COP`, `MX$`, `€`).
- `last_expense_filter`: Último filtro de estado seleccionado en el módulo de Gastos.

---

## Validación de Formularios

Implementada en `ValidationUtils.java` con retroalimentación visual en `TextInputLayout.setError(...)` y `Toast`:
- Campos obligatorios y longitud mínima (`validateRequired`, `validateMinLength`).
- Formato válido de correo electrónico (`Patterns.EMAIL_ADDRESS`).
- Contraseña mínima de 6 caracteres y coincidencia exacta en el registro.
- Verificación de correo único en SQLite al registrar usuario.
- Montos y presupuestos numéricos estrictamente mayores a cero (`validatePositiveAmount`).
- Teléfono con mínimo 7 dígitos numéricos (`validatePhone`).

---

## Instalación y Ejecución

1. Clonar o abrir la carpeta `CajitaFamiliar` en **Android Studio**.
2. Esperar la sincronización de **Gradle** (`compileSdk = 37`, `minSdk = 24`, Java 11).
3. Ejecutar el módulo `:app` en un emulador o dispositivo físico Android (`Run > Run 'app'`), o compilar desde terminal:
   ```bash
   ./gradlew assembleDebug
   ```

---

## Credenciales Demo

En la pantalla de inicio de sesión puedes registrar una cuenta nueva o presionar **"Usar cuenta demo"**:
- **Correo:** `familia@cajitafamiliar.com`
- **Contraseña:** `123456`

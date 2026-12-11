 
 # Suggest Microservice

## 1. Objetivo

El microservicio Suggest tiene como finalidad recomendar productos a un cliente en función de su histórico de compras.

Cuando un usuario disponga de información de compras previas, las recomendaciones se basarán en las categorías de los productos adquiridos.

Cuando no exista información histórica, el sistema recomendará los productos con mayor stock disponible para favorecer la rotación del inventario.

---

# 2. Alcance

## Incluido

- Consulta de compras históricas.
- Obtención de categorías compradas.
- Recomendación de productos por categoría.
- Recomendación por stock para usuarios sin historial.
- Configuración de múltiples bases de datos.
- Validación de parámetros.
- Gestión de errores.
- Pruebas unitarias.

## No incluido

- Machine Learning.
- Recomendaciones colaborativas.
- Sistema de puntuación avanzada.
- Personalización basada en navegación.

---

# 3. Requisitos Funcionales

## RF-001 Solicitar recomendaciones

Como cliente

Quiero solicitar recomendaciones de productos

Para obtener sugerencias relacionadas con mis compras anteriores.

### Entrada

| Campo | Obligatorio | Descripción |
|---------|---------|-------------|
| userName | Sí | Usuario solicitante |
| lastPurchases | No | Compras a analizar |
| limitProducts | No | Máximo de productos |

### Salida

Lista de productos recomendados.

---

## RF-002 Usuario sin compras

Como sistema

Quiero recomendar los productos con mayor stock

Para maximizar la rotación de inventario.

### Reglas

- Buscar usuario.
- Si no existen compras:
    - Determinar límite.
    - Obtener productos con mayor stock.
    - Devolver resultado.

---

## RF-003 Usuario con compras

Como sistema

Quiero utilizar el histórico reciente

Para recomendar productos de categorías similares.

### Reglas

- Obtener últimas compras.
- Obtener categorías.
- Buscar productos pertenecientes a dichas categorías.
- Ordenar por stock.
- Aplicar límite.

---

# 4. Casos de Uso

## CU-001 Obtener recomendaciones

### Actor

Cliente

### Flujo principal

1. Cliente solicita recomendaciones.
2. Sistema valida parámetros.
3. Sistema busca compras.
4. Sistema identifica categorías.
5. Sistema obtiene productos.
6. Sistema devuelve sugerencias.

### Flujo alternativo

Usuario sin compras:

1. No se encuentran órdenes.
2. Sistema obtiene productos con más stock.
3. Sistema devuelve resultado.

### Flujo de error

1. Parámetros inválidos.
2. Sistema devuelve error.
3. Proceso finaliza.

---

# 5. Historias de Usuario

## US-001 Consultar recomendaciones

Como cliente

Quiero recibir recomendaciones

Para encontrar productos relacionados con mis intereses.

### Criterios de aceptación

- Se devuelven productos relacionados.
- La respuesta es exitosa.
- Se respeta el límite solicitado.

---

## US-002 Cliente sin historial

Como cliente nuevo

Quiero recibir recomendaciones

Para descubrir productos disponibles.

### Criterios de aceptación

- Se ignora la lógica de categorías.
- Se muestran productos con mayor stock.

---

## US-003 Validación de parámetros

Como sistema

Quiero validar los parámetros

Para evitar solicitudes inválidas.

### Criterios de aceptación

- userName obligatorio.
- userName <= 100 caracteres.
- lastPurchases entre 0 y 20.
- limitProducts entre 0 y 20.

---

# 6. Ambigüedades Detectadas

## A-001 lastPurchases = 0

No está definido:

- devolver vacío
- usar valor por defecto
- devolver error

Pendiente de decisión.

---

## A-002 limitProducts = 0

No está definido:

- devolver lista vacía
- usar valor por defecto
- devolver error

Pendiente de decisión.

---

## A-003 Productos previamente comprados

No está definido si deben excluirse de la recomendación.

Pendiente de decisión.

---

## A-004 Productos sin stock

No está definido si se pueden recomendar.

Pendiente de decisión.

---

## A-005 Empate por stock

No existe criterio secundario de ordenación.

Pendiente de decisión.

---

## A-006 Definición de compra reciente

No se indica qué fecha utilizar:

- fecha creación
- fecha pago
- fecha confirmación
- fecha entrega

Pendiente de decisión.

---

## A-007 Seguridad

No se define:

- JWT
- OAuth2
- Azure AD
- autenticación delegada

Pendiente de decisión.

---

# 7. Arquitectura

## Bases de datos

### Orders DB

Responsabilidad:

- Órdenes
- Compras
- Cliente

Tablas principales:

- shop_order
- order_product

### Products DB

Responsabilidad:

- Productos
- Categorías
- Stock

Tablas principales:

- product
- category

---

# 8. Componentes

## Controller Layer

### SuggestController

Responsabilidad:

Exponer endpoint REST.

---

## Service Layer

### SuggestService

Contrato principal.

### SuggestServiceImpl

Implementación de reglas de negocio.

---

## Repository Layer

### OrderRepository

Consulta órdenes del cliente.

### OrderProductRepository

Consulta productos comprados.

### ProductRepository

Consulta productos recomendables.

### CategoryRepository

Consulta categorías.

---

## DTO Layer

### SuggestRequestDTO

Entrada.

### ProductSuggestionDTO

Producto recomendado.

### SuggestResponseDTO

Respuesta.

### ErrorResponseDTO

Errores.

---

# 9. Configuración MultiDatasource

## OrdersDatasourceConfig

Configuración JPA Orders.

## ProductsDatasourceConfig

Configuración JPA Products.

Separación de:

- DataSource
- EntityManager
- TransactionManager

---

# 10. Gestión de Errores

## HTTP 400

Parámetros inválidos.

## HTTP 401

Usuario no autenticado.

## HTTP 403

Usuario sin permisos.

## HTTP 500

Error inesperado.

## HTTP 503

Base de datos no disponible.

---

# 11. Estrategia de Implementación

## Fase 1

Análisis del proyecto existente.

## Fase 2

Diseño de entidades.

## Fase 3

Configuración de múltiples datasource.

## Fase 4

Implementación repositorios.

## Fase 5

Implementación servicios.

## Fase 6

Implementación endpoint.

## Fase 7

Manejo de errores.

## Fase 8

Pruebas unitarias.

## Fase 9

Pruebas de integración.

---

# 12. Casos de Prueba

## CP-001 Usuario sin compras

Resultado esperado:

Top productos por stock.

## CP-002 Usuario con compras

Resultado esperado:

Productos de las mismas categorías.

## CP-003 userName vacío

Resultado esperado:

HTTP 400.

## CP-004 limitProducts fuera de rango

Resultado esperado:

HTTP 400.

## CP-005 lastPurchases fuera de rango

Resultado esperado:

HTTP 400.

## CP-006 Aplicación de valores por defecto

Resultado esperado:

5 compras y 5 productos.

## CP-007 Productos sin stock

Validar comportamiento definido por negocio.

## CP-008 Empate de stock

Validar criterio secundario.

## CP-009 Error Orders DB

HTTP 503.

## CP-010 Error Products DB

HTTP 503.
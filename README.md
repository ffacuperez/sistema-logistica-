# Sistema de Logística de Rutas y Transportes

Sistema backend basado en **arquitectura de microservicios** que, a partir de una solicitud de entrega, calcula el recorrido óptimo considerando depósitos disponibles, tramos y costos operativos — y lleva ese cálculo a la práctica gestionando el ciclo completo de la ruta.

Desarrollado como Trabajo Práctico Integrador grupal en el marco de la carrera de Ingeniería en Sistemas de Información (UTN).

## 🧩 Arquitectura

El sistema está compuesto por tres servicios independientes, orquestados con Docker:

| Servicio | Responsabilidad |
|---|---|
| **gateway** | Punto de entrada único. Gestiona la autenticación (Keycloak) y propaga el token de identidad a los microservicios internos. |
| **ms-inventario** | Administra camiones, clientes y contenedores. |
| **ms-logistica** | Núcleo del negocio: gestión de depósitos, rutas, tramos, tarifas y cálculo de costos. Integra la API de Google Maps para la estimación de distancias y tiempos reales. |

## 🛠️ Stack Tecnológico

- **Backend:** Java, Spring Boot, Spring Cloud Gateway
- **Autenticación:** Keycloak (OAuth2 / JWT)
- **Base de datos:** SQL (bases relacionales por servicio)
- **Infraestructura:** Docker & Docker Compose
- **Testing:** Tests de integración con WireMock (mock de la API de Google Maps)
- **Integraciones externas:** Google Maps API (cálculo de distancias y rutas)

## ⚙️ Cómo funciona

1. Se recibe una solicitud de entrega con origen, destino y características de la carga.
2. `ms-logistica` calcula el recorrido más corto disponible, considerando depósitos intermedios y tramos posibles.
3. Se estima el costo operativo del recorrido en base a distancia real (vía Google Maps API), tarifas configuradas y gestión logística de estadías en depósito.
4. `ms-inventario` valida disponibilidad de camiones y contenedores para ejecutar la ruta.
5. El sistema lleva el seguimiento del estado de la ruta hasta su finalización.

## 📁 Estructura del proyecto
TPI/
├── gateway/ # Autenticación y enrutamiento
├── ms-inventario/ # Gestión de camiones, clientes y contenedores
├── ms-logistica/ # Rutas, tarifas, depósitos y cálculo de costos
├── database/ # Scripts de inicialización SQL
├── ops/wiremock/ # Mocks de servicios externos para testing
├── scripts/dev/ # Scripts auxiliares usados durante el desarrollo para debugging y pruebas manuales de endpoints
└── docker-compose.yml


## 🚀 Cómo correrlo localmente

> Requiere Docker y Docker Compose instalados.

```bash
git clone https://github.com/ffacuperez/sistema-logistica-.git
cd sistema-logistica-/TPI
docker-compose up --build
```

Esto levanta los tres servicios junto con Keycloak y las bases de datos necesarias.

## 👥 Autores

Trabajo Práctico grupal — Ingeniería en Sistemas de Información, UTN.

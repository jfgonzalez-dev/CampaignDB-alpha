# CampaignDB — Gestor de Campañas y Personajes de Rol (TTRPG)

Aplicación web desarrollada con **Spring Boot 3**, **Spring Data JPA (MySQL)**, **Thymeleaf**, **Bootstrap 6** y **Spring Security (OAuth2 / OpenID Connect con Google)** para la gestión integral de partidas de rol de mesa (*Tabletop RPG*).

Permite administrar campañas, personajes jugadores (PJ) y no jugadores (PNJ), jugadores, recursos asociados, estadísticas de juego, búsquedas con filtros y auditoría completa de acciones.

---

## Temática y Funcionalidades Principales

* **Gestión de Campañas (`/campaign`):** CRUD completo con paginación, estados (`WIP`, `ACTIVE`, `ONHOLD`, `FINISHED`), tiempo de juego acumulado y vista de detalle con gestión de personajes asignados y disponibles.
* **Gestión de Personajes (`/gameCharacter`):** CRUD completo con avatares, nivel, trasfondo, distinción PJ/PNJ y asignación/desasignación dinámica a campañas.
* **Buscador Avanzado (`/search`):** Búsqueda multicriterio unificada para campañas (por nombre, sistema de juego, estado y propietario) y personajes (por nombre, campaña, filtro exclusivo de PJ y comparación de nivel `=`, `>`, `<`), además de búsqueda rápida desde la barra de navegación.
* **Estadísticas (`/stats`):** Panel de métricas globales (total de campañas, personajes y jugadores), desglose de campañas por estado y ranking **Top 10** de campañas por tiempo jugado filtrable por sistema de juego.
* **Registro de Auditoría (`/logs`):** Trazabilidad automática (`CREATE`, `UPDATE`, `DELETE`, `LOGIN`), entidad afectada, identificador y descripción detallada.
* **Autenticación OAuth2 / OIDC (`/profile`):** Inicio de sesión con Google, aprovisionamiento automático de `Player` en base de datos y vista de perfil con campañas y personajes propios.
* **Confirmación de Borrado:** Diálogos modales reutilizables en Bootstrap 6 (`fragments/deleteModal.html`) para prevenir eliminaciones accidentales.

---

## Diagrama Entidad-Relación (ER)

```mermaid
erDiagram
    PLAYER ||--o{ CAMPAIGN : "owns (owner_id)"
    PLAYER ||--o{ GAME_CHARACTER : "owns (owner_id)"
    PLAYER ||--o{ WIKI_ARTICLE : "authors (author_id)"
    CAMPAIGN ||--o{ GAME_CHARACTER : "includes (campaign_id)"
    CAMPAIGN ||--o{ RESOURCE : "has (campaign_id)"
    CAMPAIGN ||--o{ FEATURE : "has (campaign_id)"
    CAMPAIGN ||--o{ ITEM : "has (campaign_id)"
    CAMPAIGN ||--o{ WIKI_ARTICLE : "has (campaign_id)"

    PLAYER {
        UUID id PK
        string name
        string email UK
        boolean is_admin
    }

    CAMPAIGN {
        UUID id PK
        string name
        string description
        string game_system
        string status
        int seconds_played
        UUID owner_id FK
    }

    GAME_CHARACTER {
        UUID id PK
        string name
        string background
        boolean pc
        int level
        string avatar_url
        UUID campaign_id FK
        UUID owner_id FK
    }

    RESOURCE {
        UUID id PK
        UUID campaign_id FK
    }

    FEATURE {
        UUID id PK
        UUID campaign_id FK
    }

    ITEM {
        UUID id PK
        UUID campaign_id FK
    }

    WIKI_ARTICLE {
        UUID id PK
        UUID campaign_id FK
        UUID author_id FK
    }

    AUDIT_LOG {
        UUID id PK
        datetime timestamp
        string action
        string entity_name
        string entity_id
        string details
    }
```

## Instrucciones de Instalación y Ejecución
**Requisitos Previos**
- Java 21 (o JDK compatible con la versión configurada en pom.xml)
- Maven 3.9+ (o usar el wrapper ./mvnw / mvnw.cmd incluido)
- MySQL 8.0+ ejecutándose en localhost:3306

### 1. Configurar la Base de Datos

Crea la base de datos en MySQL:
```SQL
CREATE DATABASE campaigndb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
Las tablas se generan y actualizan automáticamente mediante Hibernate (spring.jpa.hibernate.ddl-auto=update).
### 2. Configurar Variables de Entorno / application.properties
Edita src/main/resources/application.properties o define las variables de entorno correspondientes:
```conf
spring.datasource.url=jdbc:mysql://localhost:3306/campaigndb
spring.datasource.username=root
spring.datasource.password=toor

spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}
```
(En Google Cloud Console, asegúrate de tener registrada la URI de redirección http://localhost:8080/login/oauth2/code/google.)
### 3. Ejecutar la Aplicación
```bash
./mvnw spring-boot:run
```
Abre el navegador en http://localhost:8080/campaign.
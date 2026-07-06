# Research: US-01 · Reserva de Cita en Línea 24/7

**Feature**: `specs/001-reserva-cita-online`
**Date**: 2026-07-05

---

## 1. Tech Stack Confirmado

**Decision**: Java 17 + Spring Boot 4.1.0 + Gradle 9.6.0 + Spring Data JPA + H2 (tests) /
PostgreSQL (producción).

**Rationale**: Stack ya declarado en `build.gradle`. Spring Boot 4.x usa Jakarta EE 11
(namespace `jakarta.*`). Gradle 9.6.0 es el build tool; no existe `pom.xml`, por lo que la
constitución debe interpretarse en clave Gradle (ver punto 4).

**Alternatives considered**: Maven (descartado — el proyecto ya usa Gradle).

---

## 2. Notificación WhatsApp

**Decision**: Puerto de dominio `NotificacionPort` con implementación adaptadora sobre
**Twilio WhatsApp Business API**.

**Rationale**: Twilio es el proveedor más maduro y documentado para WhatsApp Business en
aplicaciones Java/Spring. El diseño de Clean Architecture exige que la implementación concreta
quede en la capa `infrastructure/notification/`; el dominio y los casos de uso solo conocen
la interfaz `NotificacionPort`. Esto permite sustituir el proveedor sin afectar la lógica
de negocio.

**Alternatives considered**:
- Meta Cloud API directa: más económica a escala, pero mayor complejidad de integración y
  gestión de tokens; descartada para v1.
- Email/SMS fallback: fuera del alcance de US-01.

**Dependency to add**:
```groovy
implementation 'com.twilio.sdk:twilio:10.6.4'
```

---

## 3. Manejo de Concurrencia (double-booking)

**Decision**: **Optimistic locking** con `@Version` sobre la entidad JPA `DisponibilidadJpaEntity`.

**Rationale**: Las colisiones son raras (dos pacientes eligiendo la misma franja al mismo tiempo).
El bloqueo optimista evita degradación de rendimiento bajo carga normal, y la excepción
`OptimisticLockingFailureException` de Spring se captura en el adaptador de repositorio y se
traduce a la excepción de dominio `FranjaNoDisponibleException`, manteniendo la capa de aplicación
agnóstica de JPA.

**Alternatives considered**:
- Pessimistic locking (`SELECT FOR UPDATE`): garantía más fuerte pero penaliza todas las lecturas;
  innecesario para la tasa de colisiones esperada.
- Idempotency key + upsert: añade complejidad de API sin ventaja para este volumen.

---

## 4. OpenAPI Generator — Gradle Plugin (adaptación de la Constitución)

**Decision**: Usar `org.openapi.generator` Gradle plugin en lugar del Maven plugin mencionado
en la Constitución (Principio IV).

**Rationale**: El proyecto es Gradle puro. La Constitución especifica el concepto (API First +
generación desde contrato); la herramienta concreta debe ser el equivalente Gradle.

**Plugin to add** (`build.gradle`):
```groovy
id 'org.openapi.generator' version '7.13.0'
```

**Generated sources**: `build/generated/sources/openapi/` (equivalente a `target/generated-sources/`).
Se excluyen del análisis de cobertura JaCoCo del mismo modo.

**Generator target**: `spring` (genera interfaces de controller con Spring WebMVC annotations
que el controller concreto implementa).

---

## 5. BDD Testing Stack

**Decision**: JUnit 5 + Mockito + **Cucumber 7.x** + Spring Boot Test.

**Rationale**:
- **Unidad**: JUnit 5 + Mockito (ya disponibles vía `spring-boot-starter-*-test`).
- **Integración**: `@SpringBootTest` + `MockMvc` + H2 en memoria.
- **Funcional/Aceptación**: Cucumber con steps mapeados a `MockMvc` calls; ficheros `.feature`
  en `src/test/resources/features/`.

**Dependencies to add**:
```groovy
testImplementation 'io.cucumber:cucumber-java:7.23.0'
testImplementation 'io.cucumber:cucumber-spring:7.23.0'
testImplementation 'io.cucumber:cucumber-junit-platform-engine:7.23.0'
```

---

## 6. JaCoCo — Gradle Plugin

**Decision**: Plugin `jacoco` de Gradle (builtin) configurado con reglas de cobertura ≥ 80%.

**Configuration approach**:
```groovy
plugins { id 'jacoco' }

jacocoTestReport {
    dependsOn test
    reports { xml.required = true; html.required = true }
    afterEvaluate {
        classDirectories.setFrom(files(classDirectories.files.collect {
            fileTree(dir: it, exclude: ['**/generated/**', '**/infrastructure/notification/**Mock*'])
        }))
    }
}

jacocoTestCoverageVerification {
    violationRules {
        rule {
            limit { counter = 'LINE'; value = 'COVEREDRATIO'; minimum = 0.80 }
            limit { counter = 'BRANCH'; value = 'COVEREDRATIO'; minimum = 0.80 }
        }
        rule {
            element = 'CLASS'
            excludes = ['*.generated.*', '*JpaEntity', '*JpaRepository']
            limit { counter = 'LINE'; value = 'COVEREDRATIO'; minimum = 0.80 }
            limit { counter = 'BRANCH'; value = 'COVEREDRATIO'; minimum = 0.80 }
        }
    }
}
check.dependsOn jacocoTestCoverageVerification
```

**Reports output**: `build/reports/jacoco/test/html/index.html` (equivalente a `target/site/jacoco/`).

---

## 7. Lombok

**Decision**: Mantener Lombok para `@Data`, `@Builder`, `@AllArgsConstructor` en DTOs y JPA entities.
NO usar en clases de dominio puro (entidades de dominio deben tener constructores explícitos
para hacer invariantes visibles).

---

## Summary of Unknowns Resolved

| Unknown | Resolution |
|---------|-----------|
| WhatsApp provider | Twilio SDK 10.6.4 |
| Concurrency strategy | Optimistic locking (@Version) |
| OpenAPI generator tool | openapi-generator Gradle plugin 7.13.0 |
| BDD framework | Cucumber 7.23.0 + JUnit 5 |
| Coverage tooling | JaCoCo Gradle plugin (built-in) |
| Spring Boot version naming | 4.1.0 (Jakarta EE 11, package `jakarta.*`) |

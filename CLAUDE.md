# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
./mvnw                            # Run in dev mode (default: spring-boot:run, port 8080)
./mvnw clean package              # Production build (JAR in target/)
./mvnw test                       # Run all tests
./mvnw test -Dtest=ClassName      # Run a single test class
```

## Architecture

Manufacturing quality control system built with **Vaadin 25 + Spring Boot 4** on **Java 25**.

- **Admin views:** Vaadin Flow (server-side Java, `@Route`)
- **Public views:** Hilla React, file-based routing under `src/main/frontend/views/` — not `routes.tsx`
- **Business logic:** Spring `@Service` classes per feature package
- **Data access:** Spring Data repositories per feature package
- **UI state:** Signals (non-shared for per-user state; shared signals + `@Push` for cross-session real-time)
- **Security:** Spring Security with `VaadinSecurityConfigurer`; `@AnonymousAllowed` for public routes, `@RolesAllowed("ADMIN")` for admin Flow routes; login via Vaadin `LoginForm` at `/login`

Feature packages follow this layout:
```
com.example/
  [feature]/
    [Feature]View.java        — Vaadin @Route view
    [Feature]Service.java     — Spring @Service
    [Feature]Repository.java  — Spring Data
```

## Spec-Driven Workflow

All features are defined in `spec/use-cases/use-case-NNN-*.md` before implementation. The `spec/` directory is the single source of truth — do not invent features or data models not defined there.

- `spec/project-context.md` — vision, users, constraints
- `spec/architecture.md` — tech stack (do not modify without asking)
- `spec/datamodel/datamodel.md` — entity definitions
- `spec/design-system.md` — Aura theme standards
- `spec/use-cases/` — 7 use cases (inspection, defects, batch traceability, supplier nonconformance, corrective actions, SPC charts, certificate of analysis)

Do not modify `pom.xml`, `vite.config.ts`, or `spec/architecture.md` without explicit user approval.

## Design System

This project uses the **Vaadin Aura** theme — **not Lumo**. The two are incompatible.

- Use `--aura-*` variables for Aura-specific properties (typography, shadows)
- Use `--vaadin-*` variables for base properties (spacing, radius, colors)
- Never use `--lumo-*` variables
- Never hard-code `px`, `rem`, `em`, or hex values when an Aura/Vaadin token exists
- Custom overrides go in `src/main/resources/META-INF/resources/styles.css`

Key token groups: `--aura-font-size-{xs..xl}`, `--vaadin-gap-{xs..xl}`, `--vaadin-padding-{xs..xl}`, `--vaadin-radius-{s,m,l}`, `--aura-shadow-{xs,s,m}`.

Responsive breakpoints: mobile < 640px (single column), tablet 640–1024px (two-column), desktop > 1024px (multi-column).

# Agent Guide

## Scope
- This Maven parent project aggregates the shared Home Stack libraries: DTOs, exceptions, entities, utilities, constants, and security.
- The parent POM targets Java 21 and declares all six child modules.

## Development
- Run `./mvnw clean install` from this repository root to build the aggregate and make the artifacts available locally to dependent services.
- Run `./mvnw test` when changing behavior, and inspect the POM's test-skip settings because the current parent configuration may skip tests.
- Treat public DTOs, entities, constants, and security helpers as cross-service contracts; check downstream compatibility before changing signatures or serialized fields.
- Do not deploy/publish artifacts as part of local verification.
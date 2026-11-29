# Combate Supremo

Mod Fabric para Minecraft Java Edition 1.21.11.

## Objetivo

Añadir una pestaña creativa dedicada a un kit de combate con lanza, élitras y armadura, siguiendo la especificación del proyecto.

## Estado

- [x] Estructura inicial de Fabric
- [x] Configuración de compilación con Loom
- [x] Workflow de GitHub Actions
- [x] Kit de combate encantado en la pestaña creativa
- [x] Armadura de netherita con trim Rib y material Redstone (patrón/material vanilla)
- [ ] Validación dentro de Minecraft 1.21.11 (pendiente)
- [ ] JAR de release probado (pendiente)

El JAR no se considera listo hasta que una compilación real termine correctamente y el archivo se compruebe.

## Requisitos de compilación

- Java 21
- Gradle 9.2.0 (la versión configurada en GitHub Actions)
- Minecraft 1.21.11
- Fabric Loader 0.18.1 o compatible
- Fabric API 0.141.6+1.21.11

El repositorio todavía no incluye Gradle Wrapper. En GitHub Actions se instala Gradle 9.2.0 automáticamente.

## Compilar localmente

Con Gradle 9.2.0 instalado:

```bash
gradle --no-daemon build
```

El JAR remapeado se genera en `build/libs/`. El archivo que no termina en `-sources.jar` es el mod que se instala en la carpeta `mods`.

## Build automático

Cada push a `main` inicia GitHub Actions. Cuando el job finalice correctamente, abre la pestaña **Actions**, entra al build y descarga el artefacto `CombateSupremo-<commit>`.

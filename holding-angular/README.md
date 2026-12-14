# Holding Empresarial — Frontend Angular

Aplicación web construida con **Angular** (arquitectura standalone, signals e inyección con `inject`) y **Angular CLI** (`21.2.9`), pensada para trabajar sobre una API REST de Spring Boot.

## Qué hace este proyecto

El sistema organiza el trabajo del holding según el rol de quien inicia sesión y protege las rutas y vistas correspondientes:

* **Administrador (`ADMIN`):** gestión de países, áreas de mercado, empresas del holding, vendedores y asesores con sus asignaciones.
* **Vendedor (`VENDEDOR`):** acceso a su portal y perfil comercial.
* **Asesor (`ASESOR`):** acceso a su portal, perfil y asignaciones.

A nivel visual, la interfaz usa un sistema de diseño centralizado con variables CSS del holding (`--holding-primary`, `--holding-primary-hover`, `--holding-bg-azul`) y una paleta diferenciada por sección/portal, además de un manejo centralizado de errores de API.

## Puesta en marcha en desarrollo

Para levantar el servidor local, ejecutá:

```bash
ng serve
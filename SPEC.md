# Spec: Gestor de Tareas (SDD: primero la especificacion, luego el codigo)

## Objetivo

Crear y consultar tareas; notificar por correo cuando se crea una; consultar los datos con un agente de IA.

## Componentes

* Backend: Spring Boot 3 + JPA en Azure App Service; PostgreSQL en Neon
* Frontend: HTML/JS estatico (Cloudflare Workers Assets)
* Serverless: Cloudflare Worker que envia correo con Resend
* Agente: CrewAI con 2 herramientas que llaman al backend

## Requisitos funcionales

* RF1: POST /api/tareas {titulo} crea una tarea con estado PENDIENTE
* RF2: GET /api/tareas lista todas las tareas
* RF3: PUT /api/tareas/{id}/hecha cambia el estado a HECHA
* RF4: GET /api/tareas/resumen devuelve el conteo por estado
* RF5: Al crear una tarea, el backend llama al Worker y este envia un correo
* RF6: El agente responde preguntas usando las herramientas listar\_tareas y resumen\_tareas

## Criterios de aceptacion

* CA1: Crear una tarea en el frontend -> aparece en la lista y llega un correo
* CA2: Preguntar al agente "cuantas tareas pendientes hay?" -> responde con datos reales del backend
* CA3: Backend, frontend y Worker estan desplegados usando CLI (la BD se creo en Neon)



## Fuera de alcance

Login, roles, edicion de titulo, borrado.


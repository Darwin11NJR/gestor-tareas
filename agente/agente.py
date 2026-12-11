"""Agente CrewAI con 2 herramientas que leen datos del backend de tareas."""
import os

import requests
from crewai import Agent, Crew, LLM, Task
from crewai.tools import tool
from dotenv import load_dotenv

load_dotenv()
API = os.getenv("API_URL", "http://localhost:8080").rstrip("/")


@tool("listar_tareas")
def listar_tareas() -> str:
    """Devuelve la lista completa de tareas (id, titulo y estado) desde el backend."""
    return requests.get(f"{API}/api/tareas", timeout=60).text


@tool("resumen_tareas")
def resumen_tareas() -> str:
    """Devuelve cuantas tareas hay en estado PENDIENTE y en estado HECHA."""
    return requests.get(f"{API}/api/tareas/resumen", timeout=60).text


llm = LLM(model=os.getenv("MODEL"), api_key=os.getenv("API_KEY"))

agente = Agent(
    role="Asistente de tareas",
    goal="Responder preguntas sobre las tareas usando siempre las herramientas",
    backstory="Consultas el backend para dar datos reales y nunca inventas informacion.",
    tools=[listar_tareas, resumen_tareas],
    llm=llm,
    verbose=False,
)

print("Agente listo. Escribe tu pregunta (o 'salir').")
while True:
    pregunta = input("\nPregunta: ").strip()
    if pregunta.lower() in ("salir", "exit", ""):
        break
    tarea = Task(
        description=pregunta,
        expected_output="Respuesta corta y clara en espanol",
        agent=agente,
    )
    resultado = Crew(agents=[agente], tasks=[tarea]).kickoff()
    print("\nRespuesta:", resultado)

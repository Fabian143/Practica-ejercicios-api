import math
import random
from typing import Literal

from sqlmodel import Session, select
from datetime import datetime, timedelta, timezone

from app.models import Ejercicio, EstadoEjercicio, Fuente, Realizacion, Seccion, Sesion, TipoPreparacion

Modo = Literal["normal", "facil", "dificil"]
LIMITE_IMPROBABLE = 0.001  # 0.1 %


def dificultad_estimada(numero_ejercicio: int, aumento: float) -> float:
    return min(numero_ejercicio * aumento, 10)


def dificultad_efectiva(ejercicio: Ejercicio, aumento: float) -> float:
    if ejercicio.dificultad is not None:
        return float(ejercicio.dificultad)
    return dificultad_estimada(ejercicio.numero_ejercicio, aumento)


def calcular_centro(ejercicios: list[Ejercicio], aumento: float) -> float:
    elegidos = [e for e in ejercicios if e.dificultad is not None]
    no_elegidos = [e for e in ejercicios if e.dificultad is None]
    total = len(ejercicios)

    aporte_elegida = len(elegidos) / total
    aporte_estimada = len(no_elegidos) / total
    media_elegida = sum(e.dificultad for e in elegidos) / len(elegidos) if elegidos else 0
    media_estimada = (
        sum(dificultad_estimada(e.numero_ejercicio, aumento) for e in no_elegidos) / len(no_elegidos)
        if no_elegidos
        else 0
    )
    return aporte_elegida * media_elegida + aporte_estimada * media_estimada


def calcular_sigma(centro: float) -> float:
    def probabilidades(sigma: float) -> list[float]:
        pesos = [math.exp(-((k - centro) ** 2) / (2 * sigma**2)) for k in range(11)]
        total = sum(pesos)
        return [p / total for p in pesos]

    bajo, alto = 0.01, 10.0
    for _ in range(60):
        medio = (bajo + alto) / 2
        if min(probabilidades(medio)) <= LIMITE_IMPROBABLE:
            bajo = medio
        else:
            alto = medio
    return bajo


def peso_dificultad(dificultad: float, centro: float, sigma: float, modo: Modo) -> float:
    desplazamiento = {"normal": 0, "facil": -sigma, "dificil": sigma}[modo]
    c = min(max(centro + desplazamiento, 0), 10)
    return math.exp(-((dificultad - c) ** 2) / (2 * sigma**2))


def seleccionar_ejercicios(
    session: Session,
    fuente_ids: list[int],
    cantidad: int,
    aumento: float,
    modo: Modo,
) -> list[Ejercicio]:
    secciones = session.exec(select(Seccion).where(Seccion.fuente_id.in_(fuente_ids))).all()

    candidatos: list[Ejercicio] = []
    pesos: list[float] = []
    for seccion in secciones:
        todos = session.exec(select(Ejercicio).where(Ejercicio.seccion_id == seccion.id)).all()
        if not todos:
            continue

        centro = calcular_centro(todos, aumento)
        sigma = calcular_sigma(centro)
        fuente = session.get(Fuente, seccion.fuente_id)
        for ejercicio in todos:
            if ejercicio.estado not in (EstadoEjercicio.DEFAULT, EstadoEjercicio.REALIZADO_MAL):
                continue
            peso_dif = peso_dificultad(dificultad_efectiva(ejercicio, aumento), centro, sigma, modo)
            candidatos.append(ejercicio)
            pesos.append(max(fuente.peso_probabilidad * seccion.peso_probabilidad * peso_dif, 1e-12))

    elegidos: list[Ejercicio] = []
    for _ in range(min(cantidad, len(candidatos))):
        indice = random.choices(range(len(candidatos)), weights=pesos, k=1)[0]
        elegidos.append(candidatos.pop(indice))
        pesos.pop(indice)
    return elegidos

def _inicio_con_zona(sesion: Sesion) -> datetime:
    inicio = sesion.inicio
    return inicio if inicio.tzinfo else inicio.replace(tzinfo=timezone.utc)


def cerrar_sesion(session: Session, sesion_db: Sesion) -> None:
    """Marca la sesión como terminada y aplica la regla de su preparación."""
    ejercicios = session.exec(select(Ejercicio).where(Ejercicio.sesion_id == sesion_db.id)).all()
    for ejercicio in ejercicios:
        if ejercicio.estado == EstadoEjercicio.EN_REALIZACION:
            if sesion_db.preparacion == TipoPreparacion.REALISTA:
                ejercicio.estado = EstadoEjercicio.DEFAULT
                ejercicio.sesion_id = None
            # SUAVE: queda EN_REALIZACION y conserva su sesion_id (pendiente).
        else:
            ejercicio.sesion_id = None
        session.add(ejercicio)
    sesion_db.completada = True
    session.add(sesion_db)
    session.commit()


def cerrar_si_vencida(session: Session, sesion_db: Sesion) -> None:
    """Si ya pasó el tiempo de la sesión, la cierra automáticamente."""
    if sesion_db.completada:
        return
    fin = _inicio_con_zona(sesion_db) + timedelta(minutes=sesion_db.duracion_objetivo_min)
    if datetime.now(timezone.utc) > fin:
        cerrar_sesion(session, sesion_db)


def ejercicio_bloqueado(session: Session, ejercicio: Ejercicio) -> bool:
    """Un ejercicio no se borra si está en una sesión o si tiene resultados guardados."""
    if ejercicio.sesion_id is not None:
        return True
    historial = session.exec(select(Realizacion).where(Realizacion.ejercicio_id == ejercicio.id)).first()
    return historial is not None
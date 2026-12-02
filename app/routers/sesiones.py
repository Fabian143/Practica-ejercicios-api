from fastapi import APIRouter, Depends, HTTPException, Query
from sqlmodel import Session, select

from app.database import get_session
from app.logica import Modo, seleccionar_ejercicios
from app.models import (
    Ejercicio,
    EstadoEjercicio,
    Fuente,
    Sesion,
    SesionCreate,
    SesionReemplazo,
    SesionUpdate,
    TipoPreparacion,
)
from datetime import datetime, timedelta, timezone

router = APIRouter(prefix="/sesiones", tags=["Sesiones"])

NO_ENCONTRADO = {404: {"description": "No existe una sesión con ese id"}}


@router.post("", response_model=Sesion, status_code=201)
def crear_sesion(sesion: SesionCreate, session: Session = Depends(get_session)):
    db_sesion = Sesion.model_validate(sesion)
    session.add(db_sesion)
    session.commit()
    session.refresh(db_sesion)
    return db_sesion


@router.get("", response_model=list[Sesion])
def listar_sesiones(session: Session = Depends(get_session)):
    return session.exec(select(Sesion)).all()


@router.get("/{sesion_id}", response_model=Sesion, responses=NO_ENCONTRADO)
def obtener_sesion(sesion_id: int, session: Session = Depends(get_session)):
    sesion_db = session.get(Sesion, sesion_id)
    if not sesion_db:
        raise HTTPException(status_code=404, detail="Sesión no encontrada")
    return sesion_db


@router.patch("/{sesion_id}", response_model=Sesion, responses=NO_ENCONTRADO)
def actualizar_sesion(
    sesion_id: int,
    cambios: SesionUpdate,
    session: Session = Depends(get_session),
):
    sesion_db = session.get(Sesion, sesion_id)
    if not sesion_db:
        raise HTTPException(status_code=404, detail="Sesión no encontrada")
    for campo, valor in cambios.model_dump(exclude_unset=True).items():
        setattr(sesion_db, campo, valor)
    session.add(sesion_db)
    session.commit()
    session.refresh(sesion_db)
    return sesion_db


@router.delete("/{sesion_id}", status_code=204, responses=NO_ENCONTRADO)
def eliminar_sesion(sesion_id: int, session: Session = Depends(get_session)):
    sesion_db = session.get(Sesion, sesion_id)
    if not sesion_db:
        raise HTTPException(status_code=404, detail="Sesión no encontrada")
    session.delete(sesion_db)
    session.commit()

@router.post(
    "/{sesion_id}/sortear",
    response_model=list[Ejercicio],
    responses={
        404: {"description": "La sesión o alguna fuente no existe, o no hay ejercicios disponibles"},
        409: {"description": "La sesión ya fue completada"},
    },
)
def sortear_ejercicios(
    sesion_id: int,
    cantidad: int = Query(..., gt=0),
    fuente_ids: list[int] = Query(...),
    modo: Modo = Query(default="normal"),
    session: Session = Depends(get_session),
):
    sesion_db = session.get(Sesion, sesion_id)
    if not sesion_db:
        raise HTTPException(status_code=404, detail="Sesión no encontrada")
    if sesion_db.completada:
        raise HTTPException(status_code=409, detail="La sesión ya está completada")
    inicio = sesion_db.inicio
    if inicio.tzinfo is None:
        inicio = inicio.replace(tzinfo=timezone.utc)
    fin = inicio + timedelta(minutes=sesion_db.duracion_objetivo_min)
    if datetime.now(timezone.utc) > fin:
        raise HTTPException(status_code=409, detail="El tiempo de la sesión ya terminó")
    for fuente_id in fuente_ids:
        if not session.get(Fuente, fuente_id):
            raise HTTPException(status_code=404, detail=f"La fuente {fuente_id} no existe")

    elegidos = seleccionar_ejercicios(
        session, fuente_ids, cantidad, sesion_db.aumento_dificultad, modo
    )
    if not elegidos:
        raise HTTPException(status_code=404, detail="No hay ejercicios disponibles con esas fuentes")

    for ejercicio in elegidos:
        ejercicio.estado = EstadoEjercicio.EN_REALIZACION
        ejercicio.sesion_id = sesion_id
        session.add(ejercicio)
    session.commit()
    for ejercicio in elegidos:
        session.refresh(ejercicio)
    return elegidos


@router.get(
    "/{sesion_id}/ejercicios",
    response_model=list[Ejercicio],
    responses=NO_ENCONTRADO,
)
def listar_ejercicios_de_sesion(sesion_id: int, session: Session = Depends(get_session)):
    if not session.get(Sesion, sesion_id):
        raise HTTPException(status_code=404, detail="Sesión no encontrada")
    return session.exec(select(Ejercicio).where(Ejercicio.sesion_id == sesion_id)).all()


@router.post(
    "/{sesion_id}/finalizar",
    response_model=Sesion,
    responses=NO_ENCONTRADO,
)
def finalizar_sesion(sesion_id: int, session: Session = Depends(get_session)):
    sesion_db = session.get(Sesion, sesion_id)
    if not sesion_db:
        raise HTTPException(status_code=404, detail="Sesión no encontrada")

    ejercicios = session.exec(select(Ejercicio).where(Ejercicio.sesion_id == sesion_id)).all()
    for ejercicio in ejercicios:
        if ejercicio.estado == EstadoEjercicio.EN_REALIZACION:
            if sesion_db.preparacion == TipoPreparacion.REALISTA:
                ejercicio.estado = EstadoEjercicio.DEFAULT
                ejercicio.sesion_id = None
            # En modo SUAVE se queda EN_REALIZACION y conserva su sesion_id: queda pendiente.
        else:
            ejercicio.sesion_id = None
        session.add(ejercicio)

    sesion_db.completada = True
    session.add(sesion_db)
    session.commit()
    session.refresh(sesion_db)
    return sesion_db



@router.put(
    "/{sesion_id}",
    response_model=Sesion,
    responses={
        404: {"description": "No existe una sesión con ese id"},
        409: {"description": "La sesión ya fue completada"},
    },
)
def reemplazar_sesion(sesion_id: int, datos: SesionReemplazo, session: Session = Depends(get_session)):
    sesion_db = session.get(Sesion, sesion_id)
    if not sesion_db:
        raise HTTPException(status_code=404, detail="Sesión no encontrada")
    if sesion_db.completada:
        raise HTTPException(status_code=409, detail="La sesión ya fue completada y no se puede modificar")
    for campo, valor in datos.model_dump().items():
        setattr(sesion_db, campo, valor)
    session.add(sesion_db)
    session.commit()
    session.refresh(sesion_db)
    return sesion_db
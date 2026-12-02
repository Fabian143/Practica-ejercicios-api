from typing import Optional

from fastapi import APIRouter, Depends, HTTPException
from sqlmodel import Session, select
from app.logica import cerrar_si_vencida, ejercicio_bloqueado

from app.database import get_session
from app.models import (
    Ejercicio,
    EjercicioCreate,
    EjercicioReemplazo,
    EjercicioUpdate,
    EstadoEjercicio,
    Realizacion,
    RealizacionRegistro,
    Resultado,
    Seccion,
    Sesion,
)

router = APIRouter(prefix="/ejercicios", tags=["Ejercicios"])

NO_ENCONTRADO = {404: {"description": "No existe un ejercicio con ese id"}}


@router.post(
    "",
    response_model=Ejercicio,
    status_code=201,
    responses={404: {"description": "La sección o la sesión indicada no existe"}},
)
def crear_ejercicio(ejercicio: EjercicioCreate, session: Session = Depends(get_session)):
    if not session.get(Seccion, ejercicio.seccion_id):
        raise HTTPException(status_code=404, detail="La sección indicada no existe")
    if ejercicio.sesion_id is not None and not session.get(Sesion, ejercicio.sesion_id):
        raise HTTPException(status_code=404, detail="La sesión indicada no existe")
    db_ejercicio = Ejercicio.model_validate(ejercicio)
    session.add(db_ejercicio)
    session.commit()
    session.refresh(db_ejercicio)
    return db_ejercicio


@router.get("", response_model=list[Ejercicio])
def listar_ejercicios(
    estado: Optional[EstadoEjercicio] = None,
    session: Session = Depends(get_session),
):
    consulta = select(Ejercicio)
    if estado is not None:
        consulta = consulta.where(Ejercicio.estado == estado)
    return session.exec(consulta).all()


@router.get("/{ejercicio_id}", response_model=Ejercicio, responses=NO_ENCONTRADO)
def obtener_ejercicio(ejercicio_id: int, session: Session = Depends(get_session)):
    ejercicio = session.get(Ejercicio, ejercicio_id)
    if not ejercicio:
        raise HTTPException(status_code=404, detail="Ejercicio no encontrado")
    return ejercicio


@router.patch("/{ejercicio_id}", response_model=Ejercicio, responses=NO_ENCONTRADO)
def actualizar_ejercicio(
    ejercicio_id: int,
    cambios: EjercicioUpdate,
    session: Session = Depends(get_session),
):
    ejercicio = session.get(Ejercicio, ejercicio_id)
    if not ejercicio:
        raise HTTPException(status_code=404, detail="Ejercicio no encontrado")
    for campo, valor in cambios.model_dump(exclude_unset=True).items():
        setattr(ejercicio, campo, valor)
    session.add(ejercicio)
    session.commit()
    session.refresh(ejercicio)
    return ejercicio


@router.delete(
    "/{ejercicio_id}",
    status_code=204,
    responses={
        404: {"description": "No existe un ejercicio con ese id"},
        409: {"description": "El ejercicio está en una sesión o tiene resultados"},
    },
)
def eliminar_ejercicio(ejercicio_id: int, session: Session = Depends(get_session)):
    ejercicio = session.get(Ejercicio, ejercicio_id)
    if not ejercicio:
        raise HTTPException(status_code=404, detail="Ejercicio no encontrado")
    if ejercicio_bloqueado(session, ejercicio):
        raise HTTPException(
            status_code=409,
            detail="El ejercicio está en una sesión o tiene resultados registrados",
        )
    session.delete(ejercicio)
    session.commit()



@router.post(
    "/{ejercicio_id}/realizaciones",
    response_model=Realizacion,
    status_code=201,
    responses={
        404: {"description": "No existe un ejercicio con ese id"},
        409: {"description": "El ejercicio no está en una sesión activa"},
    },
)
def registrar_realizacion(
    ejercicio_id: int,
    datos: RealizacionRegistro,
    session: Session = Depends(get_session),
):
    ejercicio = session.get(Ejercicio, ejercicio_id)

    if not ejercicio:
        raise HTTPException(status_code=404, detail="Ejercicio no encontrado")

    if ejercicio.sesion_id is not None:
        sesion_asociada = session.get(Sesion, ejercicio.sesion_id)
        if sesion_asociada:
            cerrar_si_vencida(session, sesion_asociada)

    if ejercicio.estado != EstadoEjercicio.EN_REALIZACION:
        raise HTTPException(status_code=409, detail="El ejercicio no está en una sesión activa")

    sesion_del_ejercicio = ejercicio.sesion_id
    realizacion = Realizacion(
        resultado=datos.resultado,
        tiempo_min=datos.tiempo_min,
        dificultad=datos.dificultad,
        ejercicio_id=ejercicio.id,
        sesion_id=sesion_del_ejercicio,
    )
    ejercicio.estado = (
        EstadoEjercicio.REALIZADO_BIEN
        if datos.resultado == Resultado.BIEN
        else EstadoEjercicio.REALIZADO_MAL
    )
    if datos.dificultad is not None:
        ejercicio.dificultad = datos.dificultad

    sesion_asociada = session.get(Sesion, sesion_del_ejercicio) if sesion_del_ejercicio else None

    if sesion_asociada and sesion_asociada.completada:
        ejercicio.sesion_id = None

    session.add(realizacion)
    session.add(ejercicio)
    session.commit()
    session.refresh(realizacion)
    return realizacion





@router.get(
    "/{ejercicio_id}/realizaciones",
    response_model=list[Realizacion],
    responses=NO_ENCONTRADO,
)
def listar_realizaciones(ejercicio_id: int, session: Session = Depends(get_session)):
    if not session.get(Ejercicio, ejercicio_id):
        raise HTTPException(status_code=404, detail="Ejercicio no encontrado")
    return session.exec(select(Realizacion).where(Realizacion.ejercicio_id == ejercicio_id)).all()

@router.put(
    "/{ejercicio_id}",
    response_model=Ejercicio,
    responses=NO_ENCONTRADO,
)
def reemplazar_ejercicio(ejercicio_id: int, datos: EjercicioReemplazo, session: Session = Depends(get_session)):
    ejercicio = session.get(Ejercicio, ejercicio_id)
    if not ejercicio:
        raise HTTPException(status_code=404, detail="Ejercicio no encontrado")
    ejercicio.numero_ejercicio = datos.numero_ejercicio
    ejercicio.enunciado = datos.enunciado
    session.add(ejercicio)
    session.commit()
    session.refresh(ejercicio)
    return ejercicio
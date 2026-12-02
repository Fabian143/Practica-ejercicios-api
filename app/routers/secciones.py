from fastapi import APIRouter, Depends, HTTPException
from sqlmodel import Session, select

from app.database import get_session
from app.models import Ejercicio, Fuente, Seccion, SeccionCreate, SeccionUpdate
from app.logica import ejercicio_bloqueado

router = APIRouter(prefix="/secciones", tags=["Secciones"])


@router.post(
    "",
    response_model=Seccion,
    status_code=201,
    responses={404: {"description": "La fuente indicada no existe"}},
)
def crear_seccion(seccion: SeccionCreate, session: Session = Depends(get_session)):
    if not session.get(Fuente, seccion.fuente_id):
        raise HTTPException(status_code=404, detail="La fuente indicada no existe")
    db_seccion = Seccion.model_validate(seccion)
    session.add(db_seccion)
    session.flush()  # obtiene el id de la sección sin cerrar la transacción
    for numero in range(1, db_seccion.cantidad_ejercicios + 1):
        session.add(Ejercicio(numero_ejercicio=numero, seccion_id=db_seccion.id))
    session.commit()
    session.refresh(db_seccion)
    return db_seccion


@router.get("", response_model=list[Seccion])
def listar_secciones(session: Session = Depends(get_session)):
    return session.exec(select(Seccion)).all()


@router.get(
    "/{seccion_id}",
    response_model=Seccion,
    responses={404: {"description": "No existe una sección con ese id"}},
)
def obtener_seccion(seccion_id: int, session: Session = Depends(get_session)):
    seccion = session.get(Seccion, seccion_id)
    if not seccion:
        raise HTTPException(status_code=404, detail="Sección no encontrada")
    return seccion


@router.delete(
    "/{seccion_id}",
    status_code=204,
    responses={
        404: {"description": "No existe una sección con ese id"},
        409: {"description": "La sección tiene ejercicios en una sesión o con resultados"},
    },
)
def eliminar_seccion(seccion_id: int, session: Session = Depends(get_session)):
    seccion = session.get(Seccion, seccion_id)
    if not seccion:
        raise HTTPException(status_code=404, detail="Sección no encontrada")
    ejercicios = session.exec(select(Ejercicio).where(Ejercicio.seccion_id == seccion_id)).all()
    if any(ejercicio_bloqueado(session, e) for e in ejercicios):
        raise HTTPException(
            status_code=409,
            detail="La sección tiene ejercicios en una sesión o con resultados registrados",
        )
    for ejercicio in ejercicios:
        session.delete(ejercicio)
    session.delete(seccion)
    session.commit()

@router.get(
    "/{seccion_id}/ejercicios",
    response_model=list[Ejercicio],
    responses={404: {"description": "No existe una sección con ese id"}},
)
def listar_ejercicios_de_seccion(seccion_id: int, session: Session = Depends(get_session)):
    if not session.get(Seccion, seccion_id):
        raise HTTPException(status_code=404, detail="Sección no encontrada")
    return session.exec(select(Ejercicio).where(Ejercicio.seccion_id == seccion_id)).all()

@router.patch(
    "/{seccion_id}",
    response_model=Seccion,
    responses={404: {"description": "No existe una sección con ese id"}},
)
def actualizar_seccion(
    seccion_id: int,
    cambios: SeccionUpdate,
    session: Session = Depends(get_session),
):
    seccion = session.get(Seccion, seccion_id)
    if not seccion:
        raise HTTPException(status_code=404, detail="Sección no encontrada")
    for campo, valor in cambios.model_dump(exclude_unset=True, exclude_none=True).items():
        setattr(seccion, campo, valor)
    session.add(seccion)
    session.commit()
    session.refresh(seccion)
    return seccion




@router.put(
    "/{seccion_id}",
    response_model=Seccion,
    responses={
        404: {"description": "No existe una sección con ese id"},
        409: {"description": "No se puede cambiar la cantidad de ejercicios ni la fuente"},
    },
)
def reemplazar_seccion(seccion_id: int, datos: SeccionCreate, session: Session = Depends(get_session)):
    seccion = session.get(Seccion, seccion_id)
    if not seccion:
        raise HTTPException(status_code=404, detail="Sección no encontrada")
    if datos.cantidad_ejercicios != seccion.cantidad_ejercicios or datos.fuente_id != seccion.fuente_id:
        raise HTTPException(
            status_code=409,
            detail="No se puede cambiar la cantidad de ejercicios ni la fuente de una sección existente",
        )
    for campo, valor in datos.model_dump().items():
        setattr(seccion, campo, valor)
    session.add(seccion)
    session.commit()
    session.refresh(seccion)
    return seccion
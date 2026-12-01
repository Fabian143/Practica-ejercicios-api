from fastapi import APIRouter, Depends, HTTPException
from sqlmodel import Session, select

from app.database import get_session
from app.models import Fuente, FuenteCreate, FuenteUpdate

router = APIRouter(prefix="/fuentes", tags=["Fuentes"])


@router.post("", response_model=Fuente, status_code=201)
def crear_fuente(fuente: FuenteCreate, session: Session = Depends(get_session)):
    db_fuente = Fuente.model_validate(fuente)
    session.add(db_fuente)
    session.commit()
    session.refresh(db_fuente)
    return db_fuente


@router.get("", response_model=list[Fuente])
def listar_fuentes(session: Session = Depends(get_session)):
    return session.exec(select(Fuente)).all()


@router.get(
    "/{fuente_id}",
    response_model=Fuente,
    responses={404: {"description": "No existe una fuente con ese id"}},
)
def obtener_fuente(fuente_id: int, session: Session = Depends(get_session)):
    fuente = session.get(Fuente, fuente_id)
    if not fuente:
        raise HTTPException(status_code=404, detail="Fuente no encontrada")
    return fuente


@router.delete(
    "/{fuente_id}",
    status_code=204,
    responses={404: {"description": "No existe una fuente con ese id"}},
)
def eliminar_fuente(fuente_id: int, session: Session = Depends(get_session)):
    fuente = session.get(Fuente, fuente_id)
    if not fuente:
        raise HTTPException(status_code=404, detail="Fuente no encontrada")
    session.delete(fuente)
    session.commit()

@router.patch(
    "/{fuente_id}",
    response_model=Fuente,
    responses={404: {"description": "No existe una fuente con ese id"}},
)
def actualizar_fuente(
    fuente_id: int,
    cambios: FuenteUpdate,
    session: Session = Depends(get_session),
):
    fuente = session.get(Fuente, fuente_id)
    if not fuente:
        raise HTTPException(status_code=404, detail="Fuente no encontrada")
    for campo, valor in cambios.model_dump(exclude_unset=True, exclude_none=True).items():
        setattr(fuente, campo, valor)
    session.add(fuente)
    session.commit()
    session.refresh(fuente)
    return fuente

@router.put(
    "/{fuente_id}",
    response_model=Fuente,
    responses={404: {"description": "No existe una fuente con ese id"}},
)
def reemplazar_fuente(fuente_id: int, datos: FuenteCreate, session: Session = Depends(get_session)):
    fuente = session.get(Fuente, fuente_id)
    if not fuente:
        raise HTTPException(status_code=404, detail="Fuente no encontrada")
    for campo, valor in datos.model_dump().items():
        setattr(fuente, campo, valor)
    session.add(fuente)
    session.commit()
    session.refresh(fuente)
    return fuente
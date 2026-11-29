from fastapi import APIRouter, Depends, HTTPException
from sqlmodel import Session, select

from app.database import get_session
from app.models import Fuente, FuenteCreate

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
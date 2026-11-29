from datetime import date
from enum import Enum
from typing import Optional

from sqlmodel import Field, SQLModel

class EstadoejErcicio(str, Enum):
    DEFAULT = "DEFAULT"
    EN_REALIZACION ="EN_REALIZACION"
    REALIZADO_BIEN="REALIZADO_BIEN"
    REALIZADO_MAL="REALIZADO_MAL"
    
#FUENTE(LIBRO)
class FuenteBase(SQLModel):
    titulo: str = Field(min_length=1, max_length=100)
    autor: str = Field(min_length=1, max_length=100)
    area: str = Field(min_length=1, max_length=100)
    peso_probabilidad: float = Field(gt=0)
    
class Fuente(FuenteBase, table=True):
    id: Optional[int] = Field(default=None, primary_key=True)
    
class FuenteCreate(FuenteBase):
    pass

#SECCIÓN
class SeccionBase(SQLModel):
    nombre: str = Field(min_length=1, max_length=100)
    descripcion: str = Field(min_length=1, max_length=100)
    cantidad_ejercicios: int =Field(gt=0)
    peso_probabilidad: float = Field(gt=0)
    fuente_id: int = Field(foreign_key="fuente.id")

class Seccion(SeccionBase, table=True):
    id: Optional[int] = Field(default=None, primary_key=True)

class SeccionCreate(SeccionBase):
    pass

#EJERCICIO
class EjercicioBase(SQLModel):
    numero_ejercicio: int = Field(gt=0)
    estado: EstadoejErcicio = Field(default=EstadoejErcicio.DEFAULT)
    dificultad: int = Field(default= 0 , ge=0, le=10)
    seccion_id: int = Field(foreign_key="seccion.id")
    sesion_id: Optional[int] = Field(default=None, foreign_key="sesion.id")
    
class Ejercicio(EjercicioBase, table=True):
    id: Optional[int] = Field(default=None, primary_key=True)
    
class EjercicioCreate(EjercicioBase):
    pass

#SESION
class SesionBase(SQLModel):
    nombre_sesion: str = Field(min_length=1, max_length=100)
    fecha_inicio: date = Field(default=date.today())
    duracion_objetivo_min: int = Field(gt=0)
    completada: bool = Field(default=False)
    
class Sesion(SesionBase, table=True):
    id: Optional[int] = Field(default=None, primary_key=True)
    
class SesionCreate(SesionBase):
    pass

    
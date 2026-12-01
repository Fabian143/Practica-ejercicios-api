from datetime import date,datetime ,timezone
from enum import Enum
from typing import Optional

from sqlmodel import Field, SQLModel


class EstadoEjercicio(str, Enum):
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

class FuenteUpdate(SQLModel):
    titulo: Optional[str] = Field(default=None, min_length=1, max_length=100)
    autor: Optional[str] = Field(default=None, min_length=1, max_length=100)
    area: Optional[str] = Field(default=None, min_length=1, max_length=100)
    peso_probabilidad: Optional[float] = Field(default=None, gt=0)

#SECCIÓN
class SeccionBase(SQLModel):
    nombre: str = Field(min_length=1, max_length=100)
    descripcion: str = Field(min_length=1, max_length=200)
    cantidad_ejercicios: int =Field(gt=0)
    peso_probabilidad: float = Field(gt=0)
    fuente_id: int = Field(foreign_key="fuente.id")

class Seccion(SeccionBase, table=True):
    id: Optional[int] = Field(default=None, primary_key=True)

class SeccionCreate(SeccionBase):
    pass

class SeccionUpdate(SQLModel):
    nombre: Optional[str] = Field(default=None, min_length=1, max_length=100)
    descripcion: Optional[str] = Field(default=None, min_length=1, max_length=200)
    peso_probabilidad: Optional[float] = Field(default=None, gt=0)

#EJERCICIO
class EjercicioBase(SQLModel):
    numero_ejercicio: int = Field(gt=0)
    estado: EstadoEjercicio = Field(default=EstadoEjercicio.DEFAULT)
    dificultad: Optional[int] = Field(default=None, ge=0, le=10)
    enunciado: str = Field(default="", max_length=500)#El enunciado es opcional, pero sirve para añadir ejercicios encontrados en otros lados pero que de todas formas se quieran hacer
    seccion_id: int = Field(foreign_key="seccion.id")
    sesion_id: Optional[int] = Field(default=None, foreign_key="sesion.id")
    
class Ejercicio(EjercicioBase, table=True):
    id: Optional[int] = Field(default=None, primary_key=True)
    
class EjercicioCreate(EjercicioBase):
    pass

class EjercicioReemplazo(SQLModel):
    numero_ejercicio: int = Field(gt=0)
    enunciado: str = Field(default="", max_length=500)

# Solo el enunciado se cambia con PATCH. Estado, dificultad y sesión los cambian el sorteo y el registro de resultados.
class EjercicioUpdate(SQLModel):
    enunciado: Optional[str] = Field(default=None, max_length=500)

#SESION
class TipoPreparacion(str, Enum):
    SUAVE = "SUAVE"
    REALISTA = "REALISTA"

class SesionBase(SQLModel):
    nombre_sesion: str = Field(min_length=1, max_length=100)
    aumento_dificultad: float = Field(default=0.05, ge=0, le=1)
    duracion_objetivo_min: int = Field(gt=0)
    preparacion: TipoPreparacion = Field(default=TipoPreparacion.REALISTA)
    completada: bool = Field(default=False)

class Sesion(SesionBase, table=True):
    id: Optional[int] = Field(default=None, primary_key=True)
    inicio: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class SesionCreate(SesionBase):
    pass


class SesionUpdate(SQLModel):
    nombre_sesion: Optional[str] = Field(default=None, min_length=1, max_length=100)
    aumento_dificultad: Optional[float] = Field(default=None, ge=0, le=1)
    duracion_objetivo_min: Optional[int] = Field(default=None, gt=0)

class SesionReemplazo(SQLModel):
    nombre_sesion: str = Field(min_length=1, max_length=100)
    aumento_dificultad: float = Field(default=0.05, ge=0, le=1)
    duracion_objetivo_min: int = Field(gt=0)
    preparacion: TipoPreparacion = Field(default=TipoPreparacion.REALISTA)


#Registro de los ejercicios resueltos
class Resultado(str, Enum):
    BIEN = "BIEN"
    MAL = "MAL"


class RealizacionBase(SQLModel):
    fecha: date = Field(default_factory=date.today)
    resultado: Resultado
    tiempo_min: Optional[int] = Field(default=None, gt=0)
    dificultad: Optional[int] = Field(default=None, ge=0, le=10)
    ejercicio_id: int = Field(foreign_key="ejercicio.id")
    sesion_id: Optional[int] = Field(default=None, foreign_key="sesion.id")


class Realizacion(RealizacionBase, table=True):
    id: Optional[int] = Field(default=None, primary_key=True)

class RealizacionRegistro(SQLModel):
    resultado: Resultado
    tiempo_min: Optional[int] = Field(default=None, gt=0)
    dificultad: Optional[int] = Field(default=None, ge=0, le=10)

class RealizacionCreate(RealizacionBase):
    pass
    
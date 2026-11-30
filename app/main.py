from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.routers import fuentes, secciones, ejercicios, sesiones
from app import models
from app.database import crear_tablas

@asynccontextmanager
async def lifespan(app: FastAPI):
	crear_tablas()
	yield


app = FastAPI(title="Practica de ejercicios")
app.include_router(fuentes.router)
app.include_router(secciones.router)
app.include_router(ejercicios.router)
app.include_router(sesiones.router)

@app.get("/")
def inicio():
	return{"mensaje":"API funcionando"}
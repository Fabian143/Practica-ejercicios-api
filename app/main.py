from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.routers import fuentes
from app import models
from app.database import crear_tablas

@asynccontextmanager
async def lifespan(app: FastAPI):
	crear_tablas()
	yield


app = FastAPI(title="Practica de ejercicios")
app.include_router(fuentes.router)

@app.get("/")
def inicio():
	return{"mensaje":"API funcionando"}
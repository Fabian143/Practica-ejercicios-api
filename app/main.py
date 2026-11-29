from contextlib import asynccontextmanager

from fastapi import FastAPI

from app import models
from app.database import crear_tablas

app = FastAPI(title="Practica de ejercicios")

@app.get("/")
def inicio():
	return{"mensaje":"API funcionando"}
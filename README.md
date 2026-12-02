# Práctica de ejercicios: API con aleatoriedad

Este proyecto nace de un problema común: repasar varios temas a la vez, de una o varias materias, sin saber por dónde empezar. Resolver ejercicios de temas distintos puede ayudar a la comprensión, porque obliga a recordar qué método usar en cada caso y a distinguir cuándo aplicar cada uno.

El proyecto tiene dos partes:

- **api/**: API REST hecha con FastAPI y SQLModel. Guarda fuentes (libros), secciones, ejercicios, sesiones y el historial de resultados.
- **cliente/**: aplicación de escritorio en Java (Swing y Maven) que consume la API.

Además, **docs/** contiene los diagramas del modelo de datos y de casos de uso, e **IDEAS.md** reúne las mejoras planeadas para versiones futuras.

## API

### Recursos

| Recurso | Qué representa | Operaciones principales |
|---|---|---|
| Fuentes | Libros o guías de estudio | Crear, listar, consultar, reemplazar, actualizar y eliminar |
| Secciones | Capítulos o temas de una fuente | CRUD y consulta de sus ejercicios |
| Ejercicios | Cada problema de una sección | Consulta por estado, edición del enunciado, registro de resultados y eliminación |
| Sesiones | Una práctica de estudio | CRUD, sorteo de ejercicios, consulta de los ejercicios de la sesión y finalización |

### Sorteo

El sorteo elige ejercicios a partir de las fuentes que indiques. Cada ejercicio tiene un peso que combina tres cosas: el peso de su fuente, el peso de su sección y su dificultad. Por ejemplo, si hay tres fuentes con pesos 1, 1 y 3, la tercera tiene más probabilidad de salir que cada una de las otras.

La dificultad de un ejercicio es la que registras al resolverlo. Si todavía no tiene una, se estima a partir de su número. Los modos de sorteo cambian el centro de la distribución normal:

- **normal:** se centra en la dificultad más probable de la sección.
- **fácil:** se desplaza hacia las dificultades más bajas.
- **difícil:** se desplaza hacia las dificultades más altas.

Solo pueden salir los ejercicios en estado `DEFAULT` o `REALIZADO_MAL`.

### Estados de un ejercicio

```
DEFAULT → EN_REALIZACION → REALIZADO_BIEN
                         → REALIZADO_MAL
```

- **DEFAULT:** disponible para sortear.
- **EN_REALIZACION:** sorteado en una sesión activa.
- **REALIZADO_BIEN / REALIZADO_MAL:** resultado registrado. Un ejercicio marcado como `REALIZADO_MAL` puede volver a salir en un sorteo.

### Sesiones

Cada sesión tiene un tiempo objetivo y un tipo de preparación:

- **REALISTA:** al terminar el tiempo, los ejercicios que quedaron en curso vuelven a `DEFAULT` y ya no se pueden registrar.
- **SUAVE:** al terminar el tiempo, los ejercicios que quedaron en curso siguen pendientes y todavía se pueden registrar.

En ambos casos, cuando termina el tiempo no se pueden sortear más ejercicios. La API cierra la sesión automáticamente en la primera consulta que recibe después del tiempo límite.

### Borrado en cascada

- Al borrar una fuente o una sección, también se borran sus secciones o ejercicios, siempre que ninguno tenga resultados registrados ni esté en una sesión. Si alguno cumple esa condición, la API responde `409` y no borra nada.
- Al borrar una sesión, sus ejercicios vuelven a estar disponibles y su historial se conserva.

### Ejecutar la API

Requisito: Python 3.10 o superior.

1. Abre una terminal en la carpeta `api`.
2. Crea el entorno virtual:
   ```
   python -m venv .venv
   ```
3. Actívalo:
   ```
   .venv\Scripts\Activate
   ```
   Si PowerShell muestra un error sobre la ejecución de scripts, ejecuta primero:
   ```
   Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
   ```
4. Instala las librerías:
   ```
   pip install -r requirements.txt
   ```
5. Arranca el servidor:
   ```
   fastapi dev app\main.py
   ```
6. Abre la documentación interactiva en [http://127.0.0.1:8000/docs](http://127.0.0.1:8000/docs).

La base de datos `database.db` se crea sola en la carpeta `api` la primera vez que arranca el servidor. Ese archivo y el entorno `.venv` no se suben al repositorio.

## Cliente Java

Requisitos: JDK 27 (el `pom.xml` indica `maven.compiler.release` 27) y NetBeans, o cualquier IDE que abra proyectos Maven.

El cliente tiene tres funciones:

1. **Datos:** CRUD de fuentes, secciones y sesiones. Los cambios se ven en la tabla al guardar.
2. **Consultas:** ejercicios de una sección, o ejercicios por estado.
3. **Preparación de parcial:** crea una sesión REALISTA o SUAVE, sortea ejercicios con la distribución normal y registra si cada uno salió bien o mal.

Pasos para ejecutarlo:

1. En NetBeans, abre la carpeta `cliente` con **Open Project**.
2. Ejecuta `PracticaEjerciciosCliente.java` con **F6**.
3. La ventana principal se abre aunque la API esté apagada, pero para usar cualquier opción del menú, la API debe estar encendida.

## Estructura del repositorio

```
.
├── api/
│   ├── app/
│   │   ├── main.py
│   │   ├── models.py
│   │   ├── database.py
│   │   ├── logica.py
│   │   └── routers/
│   │       ├── fuentes.py
│   │       ├── secciones.py
│   │       ├── ejercicios.py
│   │       └── sesiones.py
│   └── requirements.txt
├── cliente/
│   ├── pom.xml
│   └── src/
└── README.md
```

## Autor

Fabián Yesid Londoño Penagos

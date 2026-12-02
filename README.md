#Practica de ejercicios API con aleotoriedad.
Este proyecto se me ocurrio principalmente apartir de la problematica de tener que repasar multiples temas a la vez de una materia o de varias y no se donde abre oido que resolver ejercicios con diferentes temas puede favorecer a la comprension de estos mismos.

##Utilización de la API
Es una API REST que plantea 3 recursos principales FUENTES,SECCIONES,EJERCICIOS cada uno con sus metodos CRUD y la aun forma más interesante de utilizar estos recursos, Apartir de una SESION que en palabras simples viene a representar una sesion de estudio, esta tambien tiene todos sus metodos de CRUD 
y el metodo aun más interesante de post que permite que apartir de n fuentes dadas cada fuente tenga una probabilidad que depende del peso_probabilidad de las otras fuentes por ejemplo si tenemos 3 fuentes con los pesos(1,1,3) la fuente que tiene peso 3 tiene más probabilidad, ahora dentro de las secciones
de cada fuente se tienen tambien su propio peso, y por ultimo viene la selección de los ejercicios que se pueden distribuir apartir de 3 modos diferentes que practicamente hacen lo que dicen FACIL,NORMAL,y DIFICIL todos haciendo una distribución aleatoria.Hay mas cosas que hace la API apartir de los atributos
pero esto es lo que considero lo fundamental.

##Cunsumo de la API desde Java
Se puede considerar casi un proyecto por aparte, pues tiene tres funciones principales la primera es hacer la prueba del CRUD con FUENTES, SECCIONES, y SESIONES esta ultima sin algunos atributos que permiten hacer el sorteo de ejercicios ya que esto es algo por aparte,La otra función es la de consulta
que permite consultar ejercicios de una sección o por su estado, y la ultima es el sorteo utilizado en la aplicación con dos opciones que son parte de una Sesión que es REALISTA y SUAVE , la primera se basa que al acabar el tiempo no poder cambiar los estados de los ejercicios sorteados y la SUAVE si lo permite
.Tambien esta que en ambos casos al acabar el tiempo no se podra sortear más.

##Como utilizarlo
para la API necesitas tener phyton instalado ademas de tener que crear un entorno virtual esto no se muy bien como explicarlo pero se puede crear desde VScode y en ese entorno instalar las librerias que estan en requirements.txt entonces en la carpeta donde tengas el proyecto abres una terminal con PowerShell y haces primero .venv\Scripts\Activate y posteriormente .venv\Scripts\fastapi.exe dev app\main.py y una buena forma de pobrar la api es con el link que te dan que es http://127.0.0.1:8000/Docs.

Para la aplicación en Java necesitas netBeans o algo que te permita crear un pom.xml que no viene incluido en este repositorio.Luego compilas en el main que es la clase PracticaEjerciciosCliente.java y solo podras acceder a la ventana inicial sin problemas si es que el servidor no esta iniciado para acceder a las otras ventanas necesitas que el servidor este iniciado.

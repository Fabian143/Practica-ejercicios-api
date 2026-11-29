from sqlmodel import Session, SQLModel, create_engine
nombre_base = "database.db"
engine = create_engine(f"sqlite:///{nombre_base}")

def crear_tablas():
    SQLModel.metadata.create_all(engine)
    
def get_session():
    with Session(engine) as session:
        yield session


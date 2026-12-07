import logging
import time

from fastapi import FastAPI

import models
from config import settings
from database import Base, SessionLocal, engine
from repository import CategoryRepository
from routers import auth, categories, notes, users

# Logging setup
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("NotesAppBackend")

if settings.secret_key.startswith("dev-only"):
    logger.warning("NOTESAPP_SECRET_KEY is not set: using an insecure development key")

Base.metadata.create_all(bind=engine)

with SessionLocal() as _db:
    CategoryRepository(_db).seed(settings.default_categories)

app = FastAPI(title="NotesApp Backend", version="4.0.0")


@app.middleware("http")
async def log_requests(request, call_next):
    start_time = time.time()
    response = await call_next(request)
    duration = (time.time() - start_time) * 1000
    logger.info(
        f"Path: {request.url.path} | Method: {request.method} | "
        f"Status: {response.status_code} | Took: {duration:.2f}ms"
    )
    return response


@app.get("/")
def read_root():
    return {"message": "Welcome to NotesApp FastAPI Backend v4.0"}


app.include_router(auth.router)
app.include_router(users.router)
app.include_router(categories.router)
app.include_router(notes.router)

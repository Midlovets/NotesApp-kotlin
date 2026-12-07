# NotesApp FastAPI Backend

REST service for NotesApp: FastAPI + SQLAlchemy (SQLite), bcrypt passwords, JWT access tokens.

## Setup and run

```bash
cd backend
pip install -r requirements.txt
cp .env.example .env        # then set NOTESAPP_SECRET_KEY to a long random string
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

Settings are read from `NOTESAPP_*` environment variables or from `.env` (see `config.py`).
Without a secret key the server starts with an insecure development key and logs a warning.

Docker (optional): `docker compose up --build` starts the API on port 8000; the SQLite file lives in a volume.

Swagger UI: http://127.0.0.1:8000/docs (use **Authorize** with email as username).
Android emulator reaches the server at `http://10.0.2.2:8000/`.

Tests: `pytest` (run inside `backend/`, uses a temporary database).

## Structure

| File | Role |
| --- | --- |
| `main.py` | Creates the app, logging middleware, tables and default categories, includes the routers |
| `config.py` | `Settings` (pydantic-settings): secret key, database URL, token lifetime, default categories |
| `database.py` | Engine, session factory, `get_db`, `PRAGMA foreign_keys=ON` |
| `models.py`, `schemas.py` | ORM tables and Pydantic request/response schemas |
| `security.py` | bcrypt hashing, JWT creation, `get_current_user` |
| `repository.py` | All database operations (`UserRepository`, `CategoryRepository`, `NoteRepository`) |
| `routers/` | HTTP routes: `auth.py`, `users.py`, `categories.py`, `notes.py` |
| `tests/test_api.py` | pytest tests of the API |

Migrations: the schema is created with `create_all` at start (SQLite, small schema); a migration tool such as Alembic becomes necessary when the schema must change on existing data.

## Endpoints

| Method and path | Purpose |
| --- | --- |
| `POST /auth/register` | Register (name, email, password >= 6 chars) -> 201, 409 if email is taken |
| `POST /auth/login` | JSON login -> `access_token`, `userId`, `name`, `email` |
| `POST /auth/token` | Form login for Swagger's Authorize button |
| `GET /categories`, `POST /categories`, `DELETE /categories/{id}` | Categories (deleting keeps notes, sets their category to null) |
| `GET /notes?search=&category_id=&is_favorite=&include_deleted=` | Notes of the current user |
| `POST /notes` | Create note |
| `PUT /notes/{id}` | Partial update; `isDeleted` moves to/from trash; `categoryId: null` clears category |
| `PUT /users/me`, `POST /auth/change-password` | Profile name and password change |
| `DELETE /notes/{id}` | Permanent deletion |

All `/notes` and `/categories` routes need `Authorization: Bearer <token>`.

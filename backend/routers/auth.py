import logging

from fastapi import APIRouter, Depends, HTTPException, Response, status
from fastapi.security import OAuth2PasswordRequestForm
from sqlalchemy.orm import Session
from datetime import timedelta

import models
import schemas
from config import settings
from database import get_db
from repository import UserRepository
from security import (
    create_access_token,
    get_current_user,
    get_password_hash,
    verify_password,
)

logger = logging.getLogger("NotesAppBackend")
router = APIRouter(tags=["auth"])


def authenticate(db: Session, email: str, password: str) -> models.User:
    user = UserRepository(db).get_by_email(email)
    if not user or not verify_password(password, user.password_hash):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Incorrect email or password",
            headers={"WWW-Authenticate": "Bearer"},
        )
    return user


def token_for(user: models.User) -> dict:
    token = create_access_token(
        data={"sub": user.email},
        expires_delta=timedelta(minutes=settings.access_token_expire_minutes),
    )
    return {
        "access_token": token,
        "token_type": "bearer",
        "userId": user.id,
        "name": user.name,
        "email": user.email,
    }


@router.post("/auth/register", response_model=schemas.UserResponse, status_code=201)
def register(user_data: schemas.UserCreate, db: Session = Depends(get_db)):
    users = UserRepository(db)
    if users.get_by_email(user_data.email):
        raise HTTPException(status_code=409, detail="Email already registered")
    new_user = users.create(user_data.name, user_data.email, get_password_hash(user_data.password))
    logger.info("New user registered (id=%s)", new_user.id)
    return new_user


@router.post("/auth/login", response_model=schemas.Token)
def login(login_data: schemas.UserLogin, db: Session = Depends(get_db)):
    user = authenticate(db, login_data.email, login_data.password)
    logger.info("User logged in (id=%s)", user.id)
    return token_for(user)


@router.post("/auth/token", response_model=schemas.Token)
def login_form(form: OAuth2PasswordRequestForm = Depends(), db: Session = Depends(get_db)):
    """Form-based login used by the Authorize button of Swagger UI (username = email)."""
    user = authenticate(db, form.username.strip().lower(), form.password)
    return token_for(user)


@router.post("/auth/change-password", status_code=204)
def change_password(
    data: schemas.PasswordChange,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    if not verify_password(data.currentPassword, current_user.password_hash):
        raise HTTPException(status_code=400, detail="Current password is incorrect")
    UserRepository(db).update_password_hash(current_user, get_password_hash(data.newPassword))
    return Response(status_code=204)

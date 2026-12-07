from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

import models
import schemas
from database import get_db
from repository import UserRepository
from security import get_current_user

router = APIRouter(tags=["users"])


@router.put("/users/me", response_model=schemas.UserResponse)
def update_profile(
    data: schemas.ProfileUpdate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    return UserRepository(db).update_name(current_user, data.name)

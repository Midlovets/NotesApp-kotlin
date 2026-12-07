from typing import List

from fastapi import APIRouter, Depends, HTTPException, Response
from sqlalchemy.orm import Session

import models
import schemas
from database import get_db
from repository import CategoryRepository
from security import get_current_user

router = APIRouter(tags=["categories"])


@router.get("/categories", response_model=List[schemas.CategoryResponse])
def get_categories(db: Session = Depends(get_db), current_user: models.User = Depends(get_current_user)):
    return CategoryRepository(db).list_all()


@router.post("/categories", response_model=schemas.CategoryResponse)
def create_category(
    category: schemas.CategoryCreate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    categories = CategoryRepository(db)
    existing = categories.get_by_name(category.name)
    if existing:
        return existing
    return categories.create(category.name)


@router.delete("/categories/{category_id}", status_code=204)
def delete_category(
    category_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    categories = CategoryRepository(db)
    category = categories.get(category_id)
    if not category:
        raise HTTPException(status_code=404, detail="Category not found")
    categories.delete(category)
    return Response(status_code=204)

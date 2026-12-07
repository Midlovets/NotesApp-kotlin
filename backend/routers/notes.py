from typing import List, Optional

from fastapi import APIRouter, Depends, HTTPException, Query, Response
from sqlalchemy.orm import Session

import models
import schemas
from database import get_db
from repository import CategoryRepository, NoteRepository
from security import get_current_user

router = APIRouter(tags=["notes"])


def note_to_response(n: models.Note) -> schemas.NoteResponse:
    return schemas.NoteResponse(
        id=n.id,
        userId=n.user_id,
        categoryId=n.category_id,
        title=n.title,
        content=n.content,
        isFavorite=bool(n.is_favorite),
        isDeleted=bool(n.is_deleted),
        createdAt=n.created_at,
        updatedAt=n.updated_at,
    )


def get_own_note(db: Session, note_id: int, user: models.User) -> models.Note:
    note = NoteRepository(db).get_own(user.id, note_id)
    if not note:
        raise HTTPException(status_code=404, detail="Note not found")
    return note


def check_category_exists(db: Session, category_id: Optional[int]) -> None:
    if category_id is not None and CategoryRepository(db).get(category_id) is None:
        raise HTTPException(status_code=404, detail="Category not found")


@router.get("/notes", response_model=List[schemas.NoteResponse])
def get_notes(
    search: Optional[str] = Query(None, description="Search term for note title or content"),
    category_id: Optional[int] = Query(None, description="Filter by category ID"),
    is_favorite: Optional[bool] = Query(None, description="Filter by favorite status"),
    include_deleted: bool = Query(False, description="Also return notes moved to the trash"),
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    notes = NoteRepository(db).list_for_user(
        current_user.id, search, category_id, is_favorite, include_deleted
    )
    return [note_to_response(n) for n in notes]


@router.post("/notes", response_model=schemas.NoteResponse, status_code=201)
def create_note(
    note_data: schemas.NoteCreate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    check_category_exists(db, note_data.categoryId)
    return note_to_response(NoteRepository(db).create(current_user.id, note_data))


@router.put("/notes/{note_id}", response_model=schemas.NoteResponse)
def update_note(
    note_id: int,
    note_data: schemas.NoteUpdate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    note = get_own_note(db, note_id, current_user)
    if "categoryId" in note_data.model_fields_set:
        check_category_exists(db, note_data.categoryId)
    return note_to_response(NoteRepository(db).update(note, note_data))


@router.delete("/notes/{note_id}", status_code=204)
def delete_note(
    note_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    """Permanent deletion. Moving a note to the trash is PUT with isDeleted = true."""
    NoteRepository(db).delete(get_own_note(db, note_id, current_user))
    return Response(status_code=204)

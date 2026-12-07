"""Data-access layer: every SQL operation of the server lives in these classes.

Routers never build queries themselves; they call a repository and translate the
result into an HTTP response.
"""
import time
from typing import Iterable, List, Optional, Set

from sqlalchemy.orm import Session

import models


def now_ms() -> int:
    return int(time.time() * 1000)


class UserRepository:
    def __init__(self, db: Session):
        self.db = db

    def get_by_email(self, email: str) -> Optional[models.User]:
        return self.db.query(models.User).filter(models.User.email == email).first()

    def create(self, name: str, email: str, password_hash: str) -> models.User:
        user = models.User(name=name, email=email, password_hash=password_hash)
        self.db.add(user)
        self.db.commit()
        self.db.refresh(user)
        return user

    def update_name(self, user: models.User, name: str) -> models.User:
        user.name = name
        self.db.commit()
        self.db.refresh(user)
        return user

    def update_password_hash(self, user: models.User, password_hash: str) -> None:
        user.password_hash = password_hash
        self.db.commit()


class CategoryRepository:
    def __init__(self, db: Session):
        self.db = db

    def list_all(self) -> List[models.Category]:
        return self.db.query(models.Category).order_by(models.Category.id).all()

    def get(self, category_id: int) -> Optional[models.Category]:
        return self.db.get(models.Category, category_id)

    def get_by_name(self, name: str) -> Optional[models.Category]:
        return self.db.query(models.Category).filter(models.Category.name == name).first()

    def create(self, name: str) -> models.Category:
        category = models.Category(name=name)
        self.db.add(category)
        self.db.commit()
        self.db.refresh(category)
        return category

    def delete(self, category: models.Category) -> None:
        # notes are kept and moved to "no category" (ON DELETE SET NULL, done explicitly too)
        self.db.query(models.Note).filter(models.Note.category_id == category.id).update(
            {models.Note.category_id: None}, synchronize_session=False
        )
        self.db.delete(category)
        self.db.commit()

    def seed(self, names: Iterable[str]) -> None:
        existing: Set[str] = {c.name for c in self.list_all()}
        for name in names:
            if name not in existing:
                self.db.add(models.Category(name=name))
        self.db.commit()


class NoteRepository:
    def __init__(self, db: Session):
        self.db = db

    def list_for_user(
        self,
        user_id: int,
        search: Optional[str] = None,
        category_id: Optional[int] = None,
        is_favorite: Optional[bool] = None,
        include_deleted: bool = False,
    ) -> List[models.Note]:
        query = self.db.query(models.Note).filter(models.Note.user_id == user_id)
        if not include_deleted:
            query = query.filter(models.Note.is_deleted.is_(False))
        if search:
            pattern = f"%{search}%"
            query = query.filter(
                models.Note.title.ilike(pattern) | models.Note.content.ilike(pattern)
            )
        if category_id is not None:
            query = query.filter(models.Note.category_id == category_id)
        if is_favorite is not None:
            query = query.filter(models.Note.is_favorite.is_(is_favorite))
        return query.order_by(models.Note.updated_at.desc()).all()

    def get_own(self, user_id: int, note_id: int) -> Optional[models.Note]:
        return (
            self.db.query(models.Note)
            .filter(models.Note.id == note_id, models.Note.user_id == user_id)
            .first()
        )

    def create(self, user_id: int, data) -> models.Note:
        created = data.createdAt or now_ms()
        note = models.Note(
            user_id=user_id,
            category_id=data.categoryId,
            title=data.title.strip() or "Нова нотатка",
            content=data.content,
            is_favorite=data.isFavorite,
            is_deleted=data.isDeleted,
            created_at=created,
            updated_at=data.updatedAt or created,
        )
        self.db.add(note)
        self.db.commit()
        self.db.refresh(note)
        return note

    def update(self, note: models.Note, data) -> models.Note:
        sent = data.model_fields_set
        if "categoryId" in sent:  # explicit null moves the note to "no category"
            note.category_id = data.categoryId
        if data.title is not None:
            note.title = data.title.strip() or note.title
        if data.content is not None:
            note.content = data.content
        if data.isFavorite is not None:
            note.is_favorite = data.isFavorite
        if data.isDeleted is not None:
            note.is_deleted = data.isDeleted
        note.updated_at = data.updatedAt or now_ms()
        self.db.commit()
        self.db.refresh(note)
        return note

    def delete(self, note: models.Note) -> None:
        self.db.delete(note)
        self.db.commit()

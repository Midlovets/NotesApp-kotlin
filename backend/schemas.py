import re
from typing import Optional

from pydantic import BaseModel, ConfigDict, field_validator

EMAIL_RE = re.compile(r"^[^@\s]+@[^@\s]+\.[^@\s]+$")


class UserCreate(BaseModel):
    name: str
    email: str
    password: str

    @field_validator("name")
    @classmethod
    def name_not_blank(cls, v: str) -> str:
        v = v.strip()
        if not v:
            raise ValueError("Name must not be empty")
        return v

    @field_validator("email")
    @classmethod
    def email_valid(cls, v: str) -> str:
        v = v.strip().lower()
        if not EMAIL_RE.match(v):
            raise ValueError("Invalid email address")
        return v

    @field_validator("password")
    @classmethod
    def password_long_enough(cls, v: str) -> str:
        if len(v) < 6:
            raise ValueError("Password must contain at least 6 characters")
        return v


class UserLogin(BaseModel):
    email: str
    password: str

    @field_validator("email")
    @classmethod
    def email_normalized(cls, v: str) -> str:
        return v.strip().lower()


class UserResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    name: str
    email: str


class Token(BaseModel):
    access_token: str
    token_type: str
    userId: int
    name: str
    email: str


class ProfileUpdate(BaseModel):
    name: str

    @field_validator("name")
    @classmethod
    def name_not_blank(cls, v: str) -> str:
        v = v.strip()
        if not v:
            raise ValueError("Name must not be empty")
        return v


class PasswordChange(BaseModel):
    currentPassword: str
    newPassword: str

    @field_validator("newPassword")
    @classmethod
    def long_enough(cls, v: str) -> str:
        if len(v) < 6:
            raise ValueError("Password must contain at least 6 characters")
        return v


class CategoryCreate(BaseModel):
    name: str

    @field_validator("name")
    @classmethod
    def name_not_blank(cls, v: str) -> str:
        v = v.strip()
        if not v:
            raise ValueError("Category name must not be empty")
        return v


class CategoryResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    name: str


class NoteCreate(BaseModel):
    categoryId: Optional[int] = None
    title: str = ""
    content: str = ""
    isFavorite: bool = False
    isDeleted: bool = False
    createdAt: Optional[int] = None
    updatedAt: Optional[int] = None


class NoteUpdate(BaseModel):
    """Partial update. A field that is present with null value (categoryId) is applied,
    a field that is absent is left untouched (see model_fields_set in the route)."""
    categoryId: Optional[int] = None
    title: Optional[str] = None
    content: Optional[str] = None
    isFavorite: Optional[bool] = None
    isDeleted: Optional[bool] = None
    updatedAt: Optional[int] = None


class NoteResponse(BaseModel):
    id: int
    userId: int
    categoryId: Optional[int] = None
    title: str
    content: str
    isFavorite: bool
    isDeleted: bool
    createdAt: int
    updatedAt: int

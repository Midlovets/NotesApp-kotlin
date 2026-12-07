import os
import sys
import tempfile

# The test database is a temporary file; settings are read when `config` is imported.
_tmp = tempfile.mkdtemp()
os.environ["NOTESAPP_SECRET_KEY"] = "test-secret"
os.environ["NOTESAPP_DATABASE_URL"] = "sqlite:///" + os.path.join(_tmp, "test.db").replace("\\", "/")
sys.path.insert(0, os.path.join(os.path.dirname(__file__), ".."))

import pytest
from fastapi.testclient import TestClient

import main  # noqa: E402  (creates the tables and seeds the default categories)

client = TestClient(main.app)


def auth_headers(email="a@b.co", password="secret1"):
    client.post("/auth/register", json={"name": "A", "email": email, "password": password})
    token = client.post("/auth/login", json={"email": email, "password": password}).json()["access_token"]
    return {"Authorization": f"Bearer {token}"}


def test_register_validation_and_duplicate():
    assert client.post("/auth/register", json={"name": "A", "email": "bad", "password": "secret1"}).status_code == 422
    assert client.post("/auth/register", json={"name": "A", "email": "x@y.zz", "password": "123"}).status_code == 422
    assert client.post("/auth/register", json={"name": "A", "email": "dup@y.zz", "password": "secret1"}).status_code == 201
    assert client.post("/auth/register", json={"name": "A", "email": "dup@y.zz", "password": "secret1"}).status_code == 409


def test_login_wrong_password():
    auth_headers("w@y.zz")
    assert client.post("/auth/login", json={"email": "w@y.zz", "password": "nope12"}).status_code == 401


def test_protected_requires_token():
    assert client.get("/notes").status_code == 401


def test_notes_crud_trash_and_isolation():
    h = auth_headers("n1@y.zz")
    other = auth_headers("n2@y.zz")
    cats = client.get("/categories", headers=h).json()
    assert len(cats) >= 4
    r = client.post("/notes", json={"title": "T", "content": "hello", "categoryId": cats[0]["id"]}, headers=h)
    assert r.status_code == 201
    nid = r.json()["id"]
    assert client.get("/notes", headers=other).json() == []
    assert client.put(f"/notes/{nid}", json={"title": "x"}, headers=other).status_code == 404
    # explicit null clears the category, absent field keeps it
    assert client.put(f"/notes/{nid}", json={"title": "T2"}, headers=h).json()["categoryId"] == cats[0]["id"]
    assert client.put(f"/notes/{nid}", json={"categoryId": None}, headers=h).json()["categoryId"] is None
    # trash and restore
    assert client.put(f"/notes/{nid}", json={"isDeleted": True}, headers=h).json()["isDeleted"] is True
    assert client.get("/notes", headers=h).json() == []
    assert len(client.get("/notes?include_deleted=true", headers=h).json()) == 1
    assert client.put(f"/notes/{nid}", json={"isDeleted": False}, headers=h).json()["isDeleted"] is False
    assert client.get("/notes?search=HELLO", headers=h).status_code == 200
    # permanent delete
    assert client.delete(f"/notes/{nid}", headers=h).status_code == 204
    assert client.delete(f"/notes/{nid}", headers=h).status_code == 404


def test_delete_category_keeps_notes():
    h = auth_headers("c@y.zz")
    cat = client.post("/categories", json={"name": "Tmp"}, headers=h).json()
    nid = client.post("/notes", json={"title": "T", "content": "c", "categoryId": cat["id"]}, headers=h).json()["id"]
    assert client.delete(f"/categories/{cat['id']}", headers=h).status_code == 204
    notes = client.get("/notes", headers=h).json()
    assert notes[0]["id"] == nid and notes[0]["categoryId"] is None


def test_profile_and_password_change():
    h = auth_headers("p@y.zz", "oldpass1")
    assert client.put("/users/me", json={"name": "New"}, headers=h).json()["name"] == "New"
    assert client.post("/auth/change-password", json={"currentPassword": "bad", "newPassword": "newpass1"}, headers=h).status_code == 400
    assert client.post("/auth/change-password", json={"currentPassword": "oldpass1", "newPassword": "newpass1"}, headers=h).status_code == 204
    assert client.post("/auth/login", json={"email": "p@y.zz", "password": "newpass1"}).status_code == 200

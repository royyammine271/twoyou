from fastapi import FastAPI, Depends, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from sqlalchemy.orm import Session
from sqlalchemy import func
from typing import List, Optional

from database import Base, engine, get_db
from models import Provider, Order
from schemas import ProviderOut, OrderCreate, OrderOut, StatusBody

# Create tables
Base.metadata.create_all(bind=engine)

app = FastAPI(title="TwoYou Backend", version="0.1")

# CORS (open for demo)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# --- Optional: mount AI assistant router if present ---
try:
    from ai_router import router as ai_router  # file: ai_router.py
    app.include_router(ai_router)
except Exception:
    # AI route not mounted; backend still works
    pass


@app.get("/health")
def health():
    return {"ok": True}


@app.get("/providers", response_model=List[ProviderOut])
def list_providers(service: Optional[str] = None, db: Session = Depends(get_db)):
    """
    GET /providers?service=Plumber
    Case-insensitive filter; matches full word by default, partial if you pass part of the word.
    """
    q = db.query(Provider)
    if service:
        like = f"%{service.strip()}%"
        q = q.filter(func.lower(Provider.service).like(func.lower(like)))
    return q.order_by(Provider.rating.desc()).all()


@app.post("/orders", response_model=OrderOut)
def create_order(body: OrderCreate, db: Session = Depends(get_db)):
    prov = db.get(Provider, body.provider_id)
    if not prov:
        raise HTTPException(status_code=404, detail="Provider not found")
    o = Order(
        service=body.service,
        provider_id=prov.id,
        status="Pending",
        user_lat=body.user_lat,
        user_lng=body.user_lng,
        eta_sec=900,  # demo ETA
    )
    db.add(o)
    db.commit()
    db.refresh(o)
    return o


@app.get("/orders/{oid}", response_model=OrderOut)
def get_order(oid: int, db: Session = Depends(get_db)):
    o = db.get(Order, oid)
    if not o:
        raise HTTPException(status_code=404, detail="Order not found")
    return o


@app.post("/orders/{oid}/status")
def set_status(oid: int, body: StatusBody, db: Session = Depends(get_db)):
    o = db.get(Order, oid)
    if not o:
        raise HTTPException(status_code=404, detail="Order not found")
    o.status = body.status
    db.commit()
    return {"ok": True, "status": o.status}

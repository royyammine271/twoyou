from pydantic import BaseModel
from typing import Optional

class ProviderBase(BaseModel):
    name: str
    service: str
    rating: float
    price_per_hour: int
    lat: float
    lng: float

class ProviderOut(ProviderBase):
    id: int
    class Config:
        from_attributes = True

class OrderCreate(BaseModel):
    service: str
    provider_id: int
    user_lat: Optional[float] = None
    user_lng: Optional[float] = None

class OrderOut(BaseModel):
    id: int
    service: str
    status: str
    eta_sec: int
    user_lat: Optional[float]
    user_lng: Optional[float]
    provider: ProviderOut
    class Config:
        from_attributes = True

class StatusBody(BaseModel):
    status: str

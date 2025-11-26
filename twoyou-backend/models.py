from sqlalchemy import Column, Integer, String, Float, DateTime, ForeignKey
from sqlalchemy.orm import relationship
from datetime import datetime
from database import Base

class Provider(Base):
    __tablename__ = "providers"
    id = Column(Integer, primary_key=True, index=True)
    name = Column(String, nullable=False)
    service = Column(String, nullable=False)     # Plumber / Electrician / Mechanic / Towing
    rating = Column(Float, default=4.0)
    price_per_hour = Column(Integer, default=30)
    lat = Column(Float, default=33.895)
    lng = Column(Float, default=35.481)

class Order(Base):
    __tablename__ = "orders"
    id = Column(Integer, primary_key=True, index=True)
    service = Column(String, nullable=False)
    provider_id = Column(Integer, ForeignKey("providers.id"), nullable=False)
    status = Column(String, default="Pending")   # Pending/Confirmed/Cancelled/Done
    user_lat = Column(Float)
    user_lng = Column(Float)
    eta_sec = Column(Integer, default=900)
    created_at = Column(DateTime, default=datetime.utcnow)
    provider = relationship("Provider")

from database import Base, engine, SessionLocal
from models import Provider

def seed():
    Base.metadata.create_all(bind=engine)
    db = SessionLocal()
    try:
        if db.query(Provider).count() == 0:
            rows = [
                # Plumbers
                Provider(name="Reina Flow Co.", service="Plumber", rating=4.8, price_per_hour=40, lat=33.8960, lng=35.4794),
                Provider(name="Najdi Pipes & Fix", service="Plumber", rating=4.5, price_per_hour=35, lat=33.8920, lng=35.4860),
                Provider(name="QuickDrop Plumbing", service="Plumber", rating=4.2, price_per_hour=30, lat=33.9005, lng=35.4750),
                # Electricians
                Provider(name="Spark Masters", service="Electrician", rating=4.7, price_per_hour=45, lat=33.8970, lng=35.4810),
                Provider(name="Volt Crew", service="Electrician", rating=4.3, price_per_hour=38, lat=33.8910, lng=35.4780),
                # Mechanics
                Provider(name="RoadMate Garage", service="Mechanic", rating=4.6, price_per_hour=50, lat=33.9010, lng=35.4790),
                Provider(name="JP AutoFix", service="Mechanic", rating=4.1, price_per_hour=40, lat=33.8940, lng=35.4720),
                # Towing
                Provider(name="TowFast", service="Towing", rating=4.4, price_per_hour=60, lat=33.8980, lng=35.4700),
                Provider(name="Rescue Hook", service="Towing", rating=4.0, price_per_hour=55, lat=33.8930, lng=35.4900),
            ]
            db.add_all(rows)
            db.commit()
            print("Seeded providers.")
        else:
            print("Providers already seeded.")
    finally:
        db.close()

if __name__ == "__main__":
    seed()

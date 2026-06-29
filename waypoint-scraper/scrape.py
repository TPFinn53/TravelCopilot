import requests
from bs4 import BeautifulSoup
import pandas as pd
from geopy.geocoders import Nominatim
from tqdm import tqdm
import time
import json

BASE_URL = "https://www.anytimefitness.com/locations"
HEADERS = {
    "User-Agent": "Mozilla/5.0"
}

geolocator = Nominatim(user_agent="travelcopilot")


def slugify(text: str) -> str:
    return (
        text.lower()
        .replace(",", "")
        .replace(" ", "_")
        .replace("/", "_")
    )

print("Downloading location directory...")
response = requests.get(BASE_URL, headers=HEADERS)
response.raise_for_status()

soup = BeautifulSoup(response.text, "html.parser")

rows = []

# This selector may need adjustment if Anytime Fitness changes HTML structure
location_cards = soup.select("table tr")

for row in tqdm(location_cards):
    cols = row.find_all("td")

    if len(cols) < 4:
        continue

    try:
        location = cols[0].get_text(strip=True)
        address = cols[1].get_text(strip=True)
        phone = cols[2].get_text(strip=True)
        status = cols[3].get_text(strip=True)

        parts = location.split(",")

        city = parts[0].strip() if len(parts) > 0 else ""
        state = parts[1].strip() if len(parts) > 1 else ""

        full_address = f"{address}, {city}, {state}, USA"

        latitude = None
        longitude = None
        try:
            geo = geolocator.geocode(full_address)
            if geo:
                latitude = geo.latitude
                longitude = geo.longitude
        except Exception:
            pass

        waypoint_id = f"af_{slugify(city)}_{slugify(state)}"

        rows.append(
            {
                "id": waypoint_id,
                "brand": "Anytime Fitness",
                "name": "Anytime Fitness",
                "address": address,
                "city": city,
                "state": state,
                "zip": "",
                "latitude": latitude,
                "longitude": longitude,
                "phone": phone,
                "status": status,
                "open_hours": "24/7",
            }
        )

        time.sleep(1)

    except Exception as e:
        print(f"Error parsing row: {e}")
print(f"Collected {len(rows)} locations")

# ---------------------------------------------------
# Export Excel
# ---------------------------------------------------

excel_path = "anytime_fitness_locations.xlsx"

pd.DataFrame(rows).to_excel(excel_path, index=False)

print(f"Excel exported: {excel_path}")

# ---------------------------------------------------
# Export JSON
# ---------------------------------------------------

json_path = "anytime_fitness_locations.json"

with open(json_path, "w", encoding="utf-8") as f:
    json.dump(rows, f, indent=2)

print(f"JSON exported: {json_path}")

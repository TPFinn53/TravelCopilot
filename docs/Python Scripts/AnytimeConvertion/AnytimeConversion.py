import csv
import re

INPUT_FILE = "WisconsinInput.txt"
OUTPUT_FILE = "output.csv"


def parse_locations(text):
    lines = [line.strip() for line in text.splitlines() if line.strip()]

    records = []
    i = 0

    while i < len(lines):
        try:
            location = lines[i]

            # Skip standalone comma lines if present
            if i + 1 < len(lines) and lines[i + 1] == ",":
                location = f"{location}, {lines[i + 2]}"
                i += 3
            else:
                i += 1

            address = lines[i]
            i += 1

            phone = lines[i]
            i += 1

            status = lines[i]
            i += 1

            # Skip header rows if encountered
            if location.upper() == "LOCATION":
                continue

            records.append({
                "location": location,
                "address": address,
                "phone": phone,
                "status": status
            })

        except IndexError:
            print("Incomplete record found at end of file.")
            break

    return records


def write_csv(records, output_file):
    with open(output_file, "w", newline="", encoding="utf-8") as csvfile:
        writer = csv.DictWriter(
            csvfile,
            fieldnames=["location", "address", "phone", "status"]
        )

        writer.writeheader()

        for record in records:
            writer.writerow(record)


def main():
    with open(INPUT_FILE, "r", encoding="utf-8") as f:
        text = f.read()

    records = parse_locations(text)

    write_csv(records, OUTPUT_FILE)

    print(f"Converted {len(records)} records to {OUTPUT_FILE}")


if __name__ == "__main__":
    main()
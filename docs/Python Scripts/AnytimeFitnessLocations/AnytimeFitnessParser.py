import csv
import os
import sys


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
    if len(sys.argv) < 2:
        print("Usage: python converter.py <input_file.txt>")
        sys.exit(1)

    input_file = sys.argv[1]

    if not os.path.exists(input_file):
        print(f"File not found: {input_file}")
        sys.exit(1)

    # Create output filename with same base name
    output_file = os.path.splitext(input_file)[0] + ".csv"

    with open(input_file, "r", encoding="utf-8") as f:
        text = f.read()

    records = parse_locations(text)

    write_csv(records, output_file)

    print(f"Converted {len(records)} records to {output_file}")


if __name__ == "__main__":
    main()
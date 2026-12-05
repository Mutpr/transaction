import csv
from datetime import date, timedelta
from pathlib import Path

rows = []

# 정상 데이터 270건
start = date(2024, 1, 1)
for i in range(1, 271):
    reg_date = start + timedelta(days=(i * 7) % 1000)
    rows.append([
        f"SHOP-{i:04d}",
        f"가상 사업장 {i:04d}",
        reg_date.isoformat(),
    ])

# 중복 shop_id 10건
for i in range(1, 11):
    rows.append([
        f"SHOP-{i:04d}",
        f"중복 ID 테스트 사업장 {i:02d}",
        "2026-11-01",
    ])

# 중복 shop_name 8건: ID는 다르고 이름은 기존 정상 행과 같음
for i in range(1, 9):
    rows.append([
        f"SHOP-DN-{i:03d}",
        f"가상 사업장 {i:04d}",
        "2026-11-02",
    ])

# 잘못된 날짜 5건
bad_dates = [
    "2026-99-99",
    "2026-02-30",
    "2026/03/20",
    "03-20-2026",
    "not-a-date",
]
for i, reg_date in enumerate(bad_dates, start=1):
    rows.append([
        f"SHOP-BD-{i:03d}",
        f"날짜 오류 테스트 {i:02d}",
        reg_date,
    ])

# 필수값 누락 7건
for i in range(1, 4):
    rows.append(["", f"사업장 ID 누락 {i:02d}", "2026-11-03"])

for i in range(1, 3):
    rows.append([f"SHOP-MN-{i:03d}", "", "2026-11-04"])

for i in range(1, 3):
    rows.append([f"SHOP-MD-{i:03d}", f"등록일 누락 {i:02d}", ""])

assert len(rows) == 300

output = Path(__file__).with_name("shops_300_validation.csv")
with output.open("w", encoding="utf-8-sig", newline="") as file:
    writer = csv.writer(file)
    writer.writerow(["shop_id", "shop_name", "reg_date"])
    writer.writerows(rows)

print(f"생성 완료: {output}")
print(f"데이터 행 수: {len(rows)}")
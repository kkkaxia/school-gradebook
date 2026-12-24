"""Draws docs/access.png from the table that AccessTableIT checks.

python tools/access_figure.py
"""

import csv
from itertools import groupby
from pathlib import Path

import matplotlib.pyplot as plt
from matplotlib.patches import Rectangle

import kz_style as kz

ROOT = Path(__file__).resolve().parents[1]
TABLE = ROOT / "src/test/resources/access-table.csv"
ROWS = [
    ("v1_pupil", "Pupil, data of others"),
    ("pupil_other", "Pupil, data of others"),
    ("pupil_own", "Pupil, own data"),
    ("parent_other", "Parent, data of others"),
    ("parent_own", "Parent, own child"),
    ("teacher_other", "Teacher, other classes"),
    ("teacher_own", "Teacher, own class"),
    ("admin", "Administrator"),
]
NAMES = {
    "users": "Accounts",
    "students": "Pupils",
    "teachers": "Teachers",
    "parents": "Parents",
    "classes": "Classes",
    "subjects": "Subjects",
    "grades": "Grades",
    "homework": "Homework",
    "notes": "Notes",
    "lessons": "Timetable",
}
READ, WRITE, REFUSED = kz.SERIES[0], kz.SERIES[1], "#ebe4d5"
GROUP_GAP, VERSION_GAP, ROW = 0.7, 1.7, 1.3


def main() -> None:
    kz.use()
    with TABLE.open(encoding="utf-8") as file:
        requests = list(csv.DictReader(file))
    columns, x = [], 0.0
    fig, ax = plt.subplots(figsize=(12, 6))
    for resource, group in groupby(requests, key=lambda r: r["path"].split("/")[2]):
        start = x
        for request in group:
            columns.append((x, request))
            x += 1
        ax.text((start + x) / 2, -0.35, NAMES[resource], ha="center", va="bottom", fontsize=10.5)
        x += GROUP_GAP
    width = x - GROUP_GAP
    for i, (key, label) in enumerate(ROWS):
        y = i * ROW + (VERSION_GAP if i else 0)
        allowed = 0
        for left, request in columns:
            passed = request[key].startswith("2")
            allowed += passed
            color = (READ if request["method"] == "GET" else WRITE) if passed else REFUSED
            ax.add_patch(Rectangle((left + 0.06, y + 0.06), 0.88, 0.88, color=color, linewidth=0))
        ax.text(-1.3, y + 0.5, label, ha="right", va="center", fontsize=11.5)
        ax.text(width + 0.6, y + 0.5, f"{allowed} of {len(requests)}", va="center", fontfamily=kz.MONO, fontsize=11.5)
    ax.text(-1.3, -0.35, "Version 1.0.0", ha="right", va="bottom", fontsize=11.5, fontweight="bold")
    ax.text(-1.3, ROW + VERSION_GAP - 0.35, "Version 1.1.0", ha="right", va="bottom", fontsize=11.5, fontweight="bold")
    bottom = len(ROWS) * ROW + VERSION_GAP + 0.5
    for left, color, text in (
        (0, READ, "reading"),
        (7, WRITE, "adding, changing, deleting"),
        (21.5, REFUSED, "refused"),
    ):
        ax.add_patch(Rectangle((left, bottom), 0.88, 0.88, color=color, linewidth=0))
        ax.text(left + 1.3, bottom + 0.45, text, va="center", fontsize=11)
    ax.text(-10.3, -3.6, "In 1.0.0 a pupil could send every request about anybody", fontsize=17, fontweight="bold")
    ax.text(-10.3, -2.3, "Each square is one of the 41 REST requests", fontsize=12, color=kz.MUTED)
    ax.set(xlim=(-10.5, width + 5), ylim=(bottom + 1, -4.6), aspect="equal")
    ax.set_axis_off()
    fig.savefig(ROOT / "docs/access.png", bbox_inches="tight", pad_inches=0.25, dpi=170)


if __name__ == "__main__":
    main()

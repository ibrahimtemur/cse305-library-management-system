# Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
# Student No(s)#: 231805033, 231805026
# General Comments: Generates offline Sprint 3 Burndown (24 -> 0) and 3-Sprint Velocity (26, 22, 24) SVG and high-DPI PNG charts via headless Chrome (HW05 Option B).
"""Generate Sprint 3 Burndown and 3-Sprint Velocity charts (SVG + PNG).

Usage:
    python tools/agile/make_sprint3_charts.py
"""
from __future__ import annotations

import html
import os
import re
import shutil
import subprocess
from dataclasses import dataclass
from pathlib import Path
from typing import List, Optional

REPO_ROOT = Path(__file__).resolve().parents[2]
BACKLOG_PATH = REPO_ROOT / "docs" / "04-sprints" / "sprint-3" / "SPRINT_BACKLOG.md"
OUT_DIR = REPO_ROOT / "docs" / "04-sprints" / "sprint-3" / "images"


@dataclass
class BurndownRow:
    day: int
    date: str
    weekday: str
    ideal: float
    actual: Optional[float]
    closed_story: str
    notes: str


def find_chrome() -> str:
    env_chrome = os.environ.get("CHROME_PATH")
    if env_chrome and Path(env_chrome).exists():
        return env_chrome
    candidates = [
        shutil.which("google-chrome"),
        shutil.which("chromium"),
        shutil.which("chromium-browser"),
        shutil.which("chrome"),
        shutil.which("msedge"),
        r"C:\Program Files\Google\Chrome\Application\chrome.exe",
        r"C:\Program Files (x86)\Google\Chrome\Application\chrome.exe",
        r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
    ]
    for c in candidates:
        if c and Path(c).exists():
            return str(c)
    raise RuntimeError("No Chrome/Chromium/Edge executable found for PNG rendering.")


def parse_burndown_rows(backlog_path: Path) -> List[BurndownRow]:
    text = backlog_path.read_text(encoding="utf-8")
    sec_match = re.search(r"##\s+7\.\s+Daily Sprint 3 Burndown Log.*", text, re.S)
    if not sec_match:
        raise ValueError("Could not locate '## 7. Daily Sprint 3 Burndown Log' in SPRINT_BACKLOG.md")
    rows: List[BurndownRow] = []
    for line in sec_match.group(0).splitlines():
        s = line.strip()
        if not s.startswith("|"):
            continue
        parts = [p.strip() for p in s.strip("|").split("|")]
        if len(parts) < 7 or not re.fullmatch(r"\d+", parts[0]):
            continue
        actual_raw = parts[4].strip("` ")
        rows.append(
            BurndownRow(
                day=int(parts[0]),
                date=parts[1].strip("` "),
                weekday=parts[2].strip(),
                ideal=float(parts[3].strip("` ")),
                actual=None if actual_raw in ("—", "-", "") else float(actual_raw),
                closed_story=parts[5].strip(),
                notes=parts[6].strip(),
            )
        )
    if not rows:
        raise ValueError("No burndown data rows parsed from SPRINT_BACKLOG.md §7")
    return rows


def build_burndown_svg(rows: List[BurndownRow]) -> str:
    w, h = 1140, 640
    ml, mr, mt, mb = 86, 56, 132, 104
    pw, ph = w - ml - mr, h - mt - mb
    max_day = max(r.day for r in rows)
    y_max = 26.0

    def sx(d: float) -> float:
        return ml + (d / max_day) * pw

    def sy(v: float) -> float:
        return mt + (1.0 - v / y_max) * ph

    ideal_pts = " ".join(f"{sx(r.day):.1f},{sy(r.ideal):.1f}" for r in rows)
    actual_coords = [(float(r.day), r.actual) for r in rows if r.actual is not None]
    actual_pts = " ".join(f"{sx(d):.1f},{sy(v):.1f}" for d, v in actual_coords)

    grid: List[str] = []
    for tick in range(0, 27, 4):
        y = sy(tick)
        sw = "1.6" if tick == 0 else "1"
        col = "#475569" if tick == 0 else "#cbd5e1"
        dash = "" if tick == 0 else ' stroke-dasharray="4,4"'
        grid.append(f'<line x1="{ml}" y1="{y:.1f}" x2="{w - mr}" y2="{y:.1f}" stroke="{col}" stroke-width="{sw}"{dash}/>')
        grid.append(f'<text x="{ml - 14}" y="{y + 5:.1f}" text-anchor="end" font-size="13" fill="#334155" font-weight="500">{tick}</text>')

    x_ticks: List[str] = []
    for r in rows:
        if r.day % 2 == 0 or r.day in (3, max_day):
            x = sx(r.day)
            x_ticks.append(f'<line x1="{x:.1f}" y1="{mt}" x2="{x:.1f}" y2="{mt + ph}" stroke="#e2e8f0" stroke-width="1"/>')
            x_ticks.append(f'<text x="{x:.1f}" y="{mt + ph + 24}" text-anchor="middle" font-size="12" fill="#334155" font-weight="600">{html.escape(r.date[5:])}</text>')
            x_ticks.append(f'<text x="{x:.1f}" y="{mt + ph + 40}" text-anchor="middle" font-size="10.5" fill="#64748b">D{r.day} ({html.escape(r.weekday)})</text>')

    dots = "".join(
        f'<circle cx="{sx(d):.1f}" cy="{sy(v):.1f}" r="5.5" fill="#0f766e" stroke="#ffffff" stroke-width="2"/>'
        for d, v in actual_coords
    )
    last_d, last_v = actual_coords[-1]
    area = f"{sx(0):.1f},{sy(0):.1f} {actual_pts} {sx(last_d):.1f},{sy(0):.1f}"

    return f"""<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}" font-family="'Segoe UI', Arial, Helvetica, sans-serif">
  <rect width="{w}" height="{h}" fill="#ffffff"/>
  <rect x="16" y="16" width="{w - 32}" height="{h - 32}" rx="10" fill="#ffffff" stroke="#e2e8f0" stroke-width="1.5"/>
  <text x="{ml}" y="52" font-size="22" font-weight="700" fill="#0f172a">Sprint 3 Burndown Chart — CSE305 Library Management System (HW05 / v1.0)</text>
  <text x="{ml}" y="76" font-size="13" fill="#475569">Window: 2026-12-29 to 2027-01-12 · Option X Scope: 24 pts (4 Commit + 2 Stretch) · Delivered: 24/24 pts (100%)</text>
  <g transform="translate({w - mr - 365}, 92)">
    <rect x="0" y="0" width="365" height="32" rx="6" fill="#f8fafc" stroke="#cbd5e1" stroke-width="1"/>
    <line x1="14" y1="16" x2="44" y2="16" stroke="#64748b" stroke-width="2.4" stroke-dasharray="7,5"/>
    <text x="52" y="20.5" font-size="12" fill="#334155" font-weight="600">Ideal Remaining (24 → 0)</text>
    <line x1="218" y1="16" x2="248" y2="16" stroke="#0f766e" stroke-width="3"/>
    <circle cx="233" cy="16" r="4" fill="#0f766e" stroke="#ffffff" stroke-width="1.5"/>
    <text x="256" y="20.5" font-size="12" fill="#0f766e" font-weight="600">Actual Remaining</text>
  </g>
  <rect x="{ml}" y="{mt}" width="{pw}" height="{ph}" fill="#fafcff" stroke="#cbd5e1" stroke-width="1"/>
  {"".join(grid)}
  {"".join(x_ticks)}
  <polygon points="{area}" fill="#0f766e" fill-opacity="0.09"/>
  <polyline points="{ideal_pts}" fill="none" stroke="#64748b" stroke-width="2.4" stroke-dasharray="7,5"/>
  <polyline points="{actual_pts}" fill="none" stroke="#0f766e" stroke-width="3.2" stroke-linejoin="round" stroke-linecap="round"/>
  {dots}
  <g>
    <rect x="{min(sx(last_d) + 22, w - mr - 336):.1f}" y="{sy(last_v) - 72:.1f}" width="320" height="50" rx="6" fill="#ecfdf5" stroke="#059669" stroke-width="1.3"/>
    <text x="{min(sx(last_d) + 22, w - mr - 336) + 12:.1f}" y="{sy(last_v) - 51:.1f}" font-size="12" fill="#065f46" font-weight="700">0 pts remaining — 6/6 stories Done</text>
    <text x="{min(sx(last_d) + 22, w - mr - 336) + 12:.1f}" y="{sy(last_v) - 33:.1f}" font-size="11" fill="#334155">LMS-017, 012, 011, 014, 015, 021 (v1.0 MVP+)</text>
  </g>
  <text x="28" y="{mt + ph / 2:.1f}" transform="rotate(-90 28 {mt + ph / 2:.1f})" text-anchor="middle" font-size="13.5" font-weight="600" fill="#1e293b">Remaining Story Points (pts)</text>
  <text x="{ml + pw / 2:.1f}" y="{h - 42}" text-anchor="middle" font-size="13.5" font-weight="600" fill="#1e293b">Sprint 3 Calendar Day (2026-12-29 to 2027-01-12)</text>
  <text x="{w - mr}" y="{h - 18}" text-anchor="end" font-size="10.5" fill="#64748b">Source: SPRINT_BACKLOG.md §7 · Ibrahim Temur (231805033), Omer Faruk Kuş (231805026)</text>
</svg>
"""


def build_velocity_svg() -> str:
    w, h = 1140, 620
    ml, mr, mt, mb = 88, 60, 128, 108
    pw, ph = w - ml - mr, h - mt - mb
    sprints = [
        ("Sprint 1\n(HW03)", 26, 26, "6/6 Must · 7.5 h"),
        ("Sprint 2\n(HW04)", 22, 22, "5/5 Must · 6.0 h"),
        ("Sprint 3\n(HW05 / v1.0)", 24, 24, "4C + 2S Should"),
    ]
    avg = sum(s[2] for s in sprints) / len(sprints)
    y_max = 32.0

    def sy(v: float) -> float:
        return mt + (1.0 - v / y_max) * ph

    grid: List[str] = []
    for tick in range(0, 33, 4):
        y = sy(tick)
        sw = "1.6" if tick == 0 else "1"
        col = "#475569" if tick == 0 else "#cbd5e1"
        dash = "" if tick == 0 else ' stroke-dasharray="4,4"'
        grid.append(f'<line x1="{ml}" y1="{y:.1f}" x2="{w - mr}" y2="{y:.1f}" stroke="{col}" stroke-width="{sw}"{dash}/>')
        grid.append(f'<text x="{ml - 14}" y="{y + 5:.1f}" text-anchor="end" font-size="13" fill="#334155" font-weight="500">{tick}</text>')

    bars: List[str] = []
    slot_w = pw / len(sprints)
    bar_w = 92
    for idx, (label, committed, delivered, note) in enumerate(sprints):
        cx = ml + slot_w * (idx + 0.5)
        x_com = cx - bar_w - 6
        x_del = cx + 6
        yc = sy(committed)
        yd = sy(delivered)
        bars.append(f'<rect x="{x_com:.1f}" y="{yc:.1f}" width="{bar_w}" height="{sy(0) - yc:.1f}" rx="5" fill="#cbd5e1" stroke="#64748b" stroke-width="1"/>')
        bars.append(f'<rect x="{x_com + bar_w / 2 - 18:.1f}" y="{yc - 26:.1f}" width="36" height="19" rx="3" fill="#ffffff" fill-opacity="0.92"/>')
        bars.append(f'<text x="{x_com + bar_w / 2:.1f}" y="{yc - 12:.1f}" text-anchor="middle" font-size="13" font-weight="700" fill="#475569">{committed}</text>')
        bars.append(f'<rect x="{x_del:.1f}" y="{yd:.1f}" width="{bar_w}" height="{sy(0) - yd:.1f}" rx="5" fill="#0f766e" stroke="#0f5f59" stroke-width="1"/>')
        bars.append(f'<rect x="{x_del + bar_w / 2 - 18:.1f}" y="{yd - 26:.1f}" width="36" height="19" rx="3" fill="#ffffff" fill-opacity="0.92"/>')
        bars.append(f'<text x="{x_del + bar_w / 2:.1f}" y="{yd - 12:.1f}" text-anchor="middle" font-size="13" font-weight="700" fill="#0f766e">{delivered}</text>')
        lines = label.split("\n")
        bars.append(f'<text x="{cx:.1f}" y="{mt + ph + 26}" text-anchor="middle" font-size="13.5" font-weight="700" fill="#0f172a">{html.escape(lines[0])}</text>')
        bars.append(f'<text x="{cx:.1f}" y="{mt + ph + 44}" text-anchor="middle" font-size="12" fill="#475569">{html.escape(lines[1])}</text>')
        bars.append(f'<text x="{cx:.1f}" y="{mt + ph + 62}" text-anchor="middle" font-size="11" fill="#64748b">{html.escape(note)}</text>')

    avg_y = sy(avg)
    return f"""<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}" font-family="'Segoe UI', Arial, Helvetica, sans-serif">
  <rect width="{w}" height="{h}" fill="#ffffff"/>
  <rect x="16" y="16" width="{w - 32}" height="{h - 32}" rx="10" fill="#ffffff" stroke="#e2e8f0" stroke-width="1.5"/>
  <text x="{ml}" y="52" font-size="22" font-weight="700" fill="#0f172a">3-Sprint Team Velocity — CSE305 Library Management System (v1.0)</text>
  <text x="{ml}" y="76" font-size="13" fill="#475569">Cumulative Delivered: 72 / 88 pts (81.8%) · 17 / 21 stories (80.95%) · 3-Sprint Average Velocity: 24.0 pts / sprint</text>
  <g transform="translate({w - mr - 420}, 90)">
    <rect x="0" y="0" width="420" height="30" rx="6" fill="#f8fafc" stroke="#cbd5e1" stroke-width="1"/>
    <rect x="12" y="8" width="16" height="14" rx="3" fill="#cbd5e1" stroke="#64748b" stroke-width="1"/>
    <text x="34" y="19.5" font-size="11.5" fill="#334155" font-weight="600">Committed</text>
    <rect x="118" y="8" width="16" height="14" rx="3" fill="#0f766e"/>
    <text x="140" y="19.5" font-size="11.5" fill="#0f766e" font-weight="600">Delivered</text>
    <line x1="214" y1="15" x2="246" y2="15" stroke="#1e3a8a" stroke-width="2.2" stroke-dasharray="6,4"/>
    <text x="254" y="19.5" font-size="11.5" fill="#1e3a8a" font-weight="600">Average (24.0 pts/sprint)</text>
  </g>
  <rect x="{ml}" y="{mt}" width="{pw}" height="{ph}" fill="#fafcff" stroke="#cbd5e1" stroke-width="1"/>
  {"".join(grid)}
  <line x1="{ml}" y1="{avg_y:.1f}" x2="{w - mr}" y2="{avg_y:.1f}" stroke="#1e3a8a" stroke-width="2.2" stroke-dasharray="7,5"/>
  {"".join(bars)}
  <rect x="{w - mr - 150}" y="{mt + 12:.1f}" width="142" height="24" rx="4" fill="#eff6ff" stroke="#1e3a8a" stroke-width="1.1"/>
  <text x="{w - mr - 79}" y="{mt + 28:.1f}" text-anchor="middle" font-size="11.5" font-weight="700" fill="#1e3a8a">Avg: 24.0 pts/sprint</text>
  <text x="28" y="{mt + ph / 2:.1f}" transform="rotate(-90 28 {mt + ph / 2:.1f})" text-anchor="middle" font-size="13.5" font-weight="600" fill="#1e293b">Story Points (pts)</text>
  <text x="{w - mr}" y="{h - 18}" text-anchor="end" font-size="10.5" fill="#64748b">Source: Sprint 1–3 Backlogs · Ibrahim Temur (231805033), Omer Faruk Kuş (231805026)</text>
</svg>
"""


def render_png(svg_path: Path, png_path: Path, width: int, height: int) -> None:
    chrome = find_chrome()
    wrapper = svg_path.with_suffix(".tmp.html")
    wrapper.write_text(
        f"""<!DOCTYPE html><html><head><meta charset="utf-8"><style>
html, body {{ margin: 0; padding: 0; background: #ffffff; width: {width}px; height: {height}px; overflow: hidden; }}
svg {{ display: block; width: {width}px; height: {height}px; }}
</style></head><body>{svg_path.read_text(encoding="utf-8")}</body></html>""",
        encoding="utf-8",
    )
    try:
        subprocess.run(
            [
                chrome,
                "--headless=new",
                "--disable-gpu",
                "--no-sandbox",
                "--hide-scrollbars",
                "--force-device-scale-factor=2",
                f"--user-data-dir={wrapper.parent / '_chrome_chart_prof'}",
                f"--window-size={width},{height}",
                f"--screenshot={png_path.resolve()}",
                wrapper.resolve().as_uri(),
            ],
            check=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            timeout=60,
        )
    finally:
        if wrapper.exists():
            wrapper.unlink()
        prof = wrapper.parent / "_chrome_chart_prof"
        if prof.exists():
            shutil.rmtree(prof, ignore_errors=True)


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    rows = parse_burndown_rows(BACKLOG_PATH)
    b_svg = OUT_DIR / "sprint-3-burndown.svg"
    b_png = OUT_DIR / "sprint-3-burndown.png"
    b_svg.write_text(build_burndown_svg(rows), encoding="utf-8")
    render_png(b_svg, b_png, 1140, 640)

    v_svg = OUT_DIR / "sprint-3-velocity.svg"
    v_png = OUT_DIR / "sprint-3-velocity.png"
    v_svg.write_text(build_velocity_svg(), encoding="utf-8")
    render_png(v_svg, v_png, 1140, 620)
    print(f"Generated: {b_svg} / {b_png} ({b_png.stat().st_size} B)")
    print(f"Generated: {v_svg} / {v_png} ({v_png.stat().st_size} B)")


if __name__ == "__main__":
    main()

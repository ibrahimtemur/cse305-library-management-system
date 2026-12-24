# Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
# Student No(s)#: 231805033, 231805026
# General Comments: Parses Sprint 2 burndown log from SPRINT_BACKLOG.md §7 and renders offline SVG and high-DPI PNG charts via headless Chrome.
"""Generate the Sprint 2 Burndown Chart (SVG + PNG) from SPRINT_BACKLOG.md §7.

Usage:
    python tools/agile/make_burndown.py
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
BACKLOG_PATH = REPO_ROOT / "docs" / "04-sprints" / "sprint-2" / "SPRINT_BACKLOG.md"
OUT_DIR = REPO_ROOT / "docs" / "04-sprints" / "sprint-2" / "images"
SVG_PATH = OUT_DIR / "sprint-2-burndown.svg"
PNG_PATH = OUT_DIR / "sprint-2-burndown.png"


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
        r"C:\Program Files\Microsoft\Edge\Application\msedge.exe",
    ]
    for c in candidates:
        if c and Path(c).exists():
            return str(c)
    raise RuntimeError("No Chrome/Chromium/Edge executable found for PNG rendering.")


def parse_burndown_rows(backlog_path: Path) -> List[BurndownRow]:
    text = backlog_path.read_text(encoding="utf-8")
    sec_match = re.search(r"##\s+7\.\s+Daily Sprint 2 Burndown Log.*?(?=\n---|\n##\s+8\.)", text, re.S)
    if not sec_match:
        raise ValueError("Could not locate '## 7. Daily Sprint 2 Burndown Log' in SPRINT_BACKLOG.md")
    section = sec_match.group(0)

    rows: List[BurndownRow] = []
    for line in section.splitlines():
        s = line.strip()
        if not s.startswith("|"):
            continue
        parts = [p.strip() for p in s.strip("|").split("|")]
        if len(parts) < 7 or not re.fullmatch(r"\d+", parts[0]):
            continue
        day = int(parts[0])
        date = parts[1].strip("` ")
        weekday = parts[2].strip()
        ideal = float(parts[3].strip("` "))
        actual_raw = parts[4].strip("` ")
        actual = None if actual_raw in ("—", "-", "") else float(actual_raw)
        closed_story = parts[5].strip()
        notes = parts[6].strip()
        rows.append(BurndownRow(day, date, weekday, ideal, actual, closed_story, notes))

    if not rows:
        raise ValueError("No burndown data rows parsed from SPRINT_BACKLOG.md §7")
    return rows


def build_svg(rows: List[BurndownRow]) -> str:
    width, height = 1140, 650
    margin_left, margin_right = 88, 62
    margin_top, margin_bottom = 138, 108
    plot_w = width - margin_left - margin_right
    plot_h = height - margin_top - margin_bottom

    max_day = max(r.day for r in rows)
    start_pts = max(r.ideal for r in rows)
    y_max = 24.0 if start_pts <= 24.0 else start_pts + 2.0

    def sx(day: float) -> float:
        return margin_left + (day / max_day) * plot_w

    def sy(pts: float) -> float:
        return margin_top + (1.0 - pts / y_max) * plot_h

    # Ideal polyline
    ideal_pts_str = " ".join(f"{sx(r.day):.1f},{sy(r.ideal):.1f}" for r in rows)

    # Actual polyline: start at Day 0 kickoff (start_pts) then plot every non-null row
    actual_coords: List[tuple[float, float]] = [(0.0, start_pts)]
    for r in rows:
        if r.actual is not None:
            actual_coords.append((float(r.day), r.actual))
    actual_pts_str = " ".join(f"{sx(d):.1f},{sy(v):.1f}" for d, v in actual_coords)

    # Horizontal gridlines and Y ticks (0..24 step 4)
    grid_parts: List[str] = []
    for tick in range(0, int(y_max) + 1, 4):
        y = sy(tick)
        stroke = "#cbd5e1" if tick > 0 else "#475569"
        sw = "1" if tick > 0 else "1.6"
        dash = ' stroke-dasharray="4,4"' if tick > 0 else ""
        grid_parts.append(
            f'<line x1="{margin_left}" y1="{y:.1f}" x2="{width - margin_right}" y2="{y:.1f}" '
            f'stroke="{stroke}" stroke-width="{sw}"{dash} />'
        )
        grid_parts.append(
            f'<text x="{margin_left - 14}" y="{y + 5:.1f}" text-anchor="end" '
            f'font-size="13" fill="#334155" font-weight="500">{tick}</text>'
        )

    # Vertical gridlines and X ticks
    x_parts: List[str] = []
    for r in rows:
        x = sx(r.day)
        short_date = r.date[5:]  # MM-DD
        stroke = "#e2e8f0" if r.day > 0 else "#475569"
        sw = "1" if r.day > 0 else "1.6"
        x_parts.append(
            f'<line x1="{x:.1f}" y1="{margin_top}" x2="{x:.1f}" y2="{margin_top + plot_h}" '
            f'stroke="{stroke}" stroke-width="{sw}" />'
        )
        label_fill = "#0f172a" if r.actual is not None else "#64748b"
        font_w = "600" if r.day in (0, 4, max_day) else "400"
        x_parts.append(
            f'<text x="{x:.1f}" y="{margin_top + plot_h + 24}" text-anchor="middle" '
            f'font-size="12.5" fill="{label_fill}" font-weight="{font_w}">{html.escape(short_date)}</text>'
        )
        x_parts.append(
            f'<text x="{x:.1f}" y="{margin_top + plot_h + 41}" text-anchor="middle" '
            f'font-size="11" fill="#64748b">Day {r.day} ({html.escape(r.weekday)})</text>'
        )

    # Shaded completed area under actual line
    area_pts = (
        f"{sx(0):.1f},{sy(0):.1f} "
        + actual_pts_str
        + f" {sx(actual_coords[-1][0]):.1f},{sy(0):.1f}"
    )

    # Actual dots (excluding duplicate kickoff visual clutter; we render kickoff distinctly)
    dot_parts: List[str] = []
    for idx, (d, v) in enumerate(actual_coords):
        cx, cy = sx(d), sy(v)
        fill = "#1e3a8a" if idx == 0 else "#0f766e"
        dot_parts.append(
            f'<circle cx="{cx:.1f}" cy="{cy:.1f}" r="6" fill="{fill}" stroke="#ffffff" stroke-width="2.2" />'
        )

    # Vertical dashed milestone line at HW04 deadline (Day 9)
    d9_x = sx(max_day)
    deadline_marker = (
        f'<line x1="{d9_x:.1f}" y1="{margin_top}" x2="{d9_x:.1f}" y2="{margin_top + plot_h}" '
        f'stroke="#94a3b8" stroke-width="1.4" stroke-dasharray="5,4" />'
        f'<text x="{d9_x - 6:.1f}" y="{margin_top + 16}" text-anchor="end" '
        f'font-size="11" fill="#64748b" font-weight="600">HW04 Due (23:59)</text>'
    )

    # Clean non-overlapping callouts anchored strictly to parsed actual coordinates
    # Kickoff (Day 0, 22)
    c0x, c0y = sx(0), sy(start_pts)
    # Day 0 EOD (Day 0, 5)
    c0e_x, c0e_y = sx(0), sy(5.0)
    # Day 4 completion (Day 4, 0)
    last_d, last_v = actual_coords[-1]
    c4x, c4y = sx(last_d), sy(last_v)

    callouts = f"""
    <!-- Kickoff label -->
    <g>
      <rect x="{c0x + 14:.1f}" y="{c0y - 26:.1f}" width="174" height="34" rx="6" fill="#eff6ff" stroke="#1e3a8a" stroke-width="1.2"/>
      <text x="{c0x + 24:.1f}" y="{c0y - 5:.1f}" font-size="12" fill="#1e3a8a" font-weight="700">Kickoff: 22 pts (Dec 20)</text>
    </g>

    <!-- Day 0 EOD callout -->
    <g>
      <line x1="{c0e_x + 7:.1f}" y1="{c0e_y - 4:.1f}" x2="{c0e_x + 42:.1f}" y2="{c0e_y - 76:.1f}" stroke="#0f766e" stroke-width="1.3"/>
      <rect x="{c0e_x + 36:.1f}" y="{c0e_y - 122:.1f}" width="268" height="48" rx="6" fill="#f0fdfa" stroke="#0f766e" stroke-width="1.3"/>
      <text x="{c0e_x + 48:.1f}" y="{c0e_y - 101:.1f}" font-size="12" fill="#115e59" font-weight="700">Dec 20 EOD: 5 pts remaining (-17 pts)</text>
      <text x="{c0e_x + 48:.1f}" y="{c0e_y - 83:.1f}" font-size="11.2" fill="#334155">LMS-006 (3), LMS-007 (8), LMS-009 (3), LMS-010 (3)</text>
    </g>

    <!-- Day 4 completion callout -->
    <g>
      <line x1="{c4x + 5:.1f}" y1="{c4y - 7:.1f}" x2="{c4x + 56:.1f}" y2="{c4y - 68:.1f}" stroke="#0f766e" stroke-width="1.3"/>
      <rect x="{c4x + 52:.1f}" y="{c4y - 118:.1f}" width="318" height="52" rx="6" fill="#ecfdf5" stroke="#059669" stroke-width="1.4"/>
      <text x="{c4x + 64:.1f}" y="{c4y - 96:.1f}" font-size="12.2" fill="#065f46" font-weight="700">Dec 24: 0 pts — LMS-013 (5 pts) closed</text>
      <text x="{c4x + 64:.1f}" y="{c4y - 78:.1f}" font-size="11.2" fill="#334155">Sprint complete 5 days ahead of Dec 29 deadline</text>
    </g>

    <!-- Remaining window note (Days 5-9 unplotted) -->
    <text x="{sx(7.0):.1f}" y="{margin_top + plot_h - 14:.1f}" text-anchor="middle" font-size="11.2" fill="#64748b" font-style="italic">Days 5–9: No remaining work (unplotted)</text>
    """

    # Legend (cleanly positioned on its own row above the plot, right-aligned)
    leg_x = width - margin_right - 360
    leg_y = 92
    legend = f"""
    <g transform="translate({leg_x}, {leg_y})">
      <rect x="0" y="0" width="360" height="34" rx="6" fill="#f8fafc" stroke="#cbd5e1" stroke-width="1"/>
      <line x1="14" y1="17" x2="44" y2="17" stroke="#64748b" stroke-width="2.4" stroke-dasharray="7,5"/>
      <text x="52" y="21.5" font-size="12" fill="#334155" font-weight="600">Ideal Remaining (22 → 0)</text>
      <line x1="216" y1="17" x2="246" y2="17" stroke="#0f766e" stroke-width="3"/>
      <circle cx="231" cy="17" r="4" fill="#0f766e" stroke="#ffffff" stroke-width="1.5"/>
      <text x="255" y="21.5" font-size="12" fill="#0f766e" font-weight="600">Actual Remaining</text>
    </g>
    """

    # Y-axis label
    y_label_x = 28
    y_label_y = margin_top + plot_h / 2

    svg = f"""<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" viewBox="0 0 {width} {height}" font-family="'Segoe UI', Arial, Helvetica, sans-serif">
  <rect width="{width}" height="{height}" fill="#ffffff"/>
  <rect x="16" y="16" width="{width - 32}" height="{height - 32}" rx="10" fill="#ffffff" stroke="#e2e8f0" stroke-width="1.5"/>

  <!-- Header -->
  <text x="{margin_left}" y="52" font-size="22" font-weight="700" fill="#0f172a">Sprint 2 Burndown Chart — CSE305 Library Management System (HW04)</text>
  <text x="{margin_left}" y="76" font-size="13" fill="#475569">Active Execution Window: 2026-12-20 to 2026-12-29 · Committed: 22 pts (5 Must stories) · Actual Effort: 6.0 h (RISK-H01 = 0.130)</text>
  <text x="{margin_left}" y="114" font-size="11.8" fill="#64748b">Linear ideal burn: 22.0 → 0.0 pts · Closed Dec 24 (5 days early)</text>

  {legend}

  <!-- Plot background -->
  <rect x="{margin_left}" y="{margin_top}" width="{plot_w}" height="{plot_h}" fill="#fafcff" stroke="#cbd5e1" stroke-width="1"/>

  <!-- Gridlines & ticks -->
  {"".join(grid_parts)}
  {"".join(x_parts)}
  {deadline_marker}

  <!-- Shaded area & series -->
  <polygon points="{area_pts}" fill="#0f766e" fill-opacity="0.08"/>
  <polyline points="{ideal_pts_str}" fill="none" stroke="#64748b" stroke-width="2.4" stroke-dasharray="7,5"/>
  <polyline points="{actual_pts_str}" fill="none" stroke="#0f766e" stroke-width="3.2" stroke-linejoin="round" stroke-linecap="round"/>

  <!-- Data markers -->
  {"".join(dot_parts)}

  <!-- Annotations -->
  {callouts}

  <!-- Axis titles -->
  <text x="{y_label_x}" y="{y_label_y:.1f}" transform="rotate(-90 {y_label_x} {y_label_y:.1f})" text-anchor="middle" font-size="13.5" font-weight="600" fill="#1e293b">Remaining Story Points (pts)</text>
  <text x="{margin_left + plot_w / 2:.1f}" y="{height - 46}" text-anchor="middle" font-size="13.5" font-weight="600" fill="#1e293b">Sprint 2 Execution Day (2026-12-20 to 2026-12-29)</text>

  <!-- Footer attribution -->
  <text x="{width - margin_right}" y="{height - 20}" text-anchor="end" font-size="10.5" fill="#64748b">Source: SPRINT_BACKLOG.md §7 · Ibrahim Temur (231805033), Omer Faruk Kuş (231805026)</text>
</svg>
"""
    return svg


def render_png(svg_path: Path, png_path: Path) -> None:
    chrome = find_chrome()
    html_wrapper = svg_path.with_suffix(".tmp.html")
    svg_content = svg_path.read_text(encoding="utf-8")
    html_wrapper.write_text(
        f"""<!DOCTYPE html>
<html>
<head><meta charset="utf-8"><style>
html, body {{ margin: 0; padding: 0; background: #ffffff; width: 1140px; height: 650px; overflow: hidden; }}
svg {{ display: block; width: 1140px; height: 650px; }}
</style></head>
<body>{svg_content}</body>
</html>""",
        encoding="utf-8",
    )
    try:
        cmd = [
            chrome,
            "--headless=new",
            "--disable-gpu",
            "--no-sandbox",
            "--hide-scrollbars",
            "--force-device-scale-factor=2",
            "--window-size=1140,650",
            f"--screenshot={png_path.resolve()}",
            html_wrapper.resolve().as_uri(),
        ]
        subprocess.run(cmd, check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE, timeout=60)
    finally:
        if html_wrapper.exists():
            html_wrapper.unlink()


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    rows = parse_burndown_rows(BACKLOG_PATH)
    svg = build_svg(rows)
    SVG_PATH.write_text(svg, encoding="utf-8")
    render_png(SVG_PATH, PNG_PATH)
    print(f"Generated: {SVG_PATH} ({SVG_PATH.stat().st_size} bytes)")
    print(f"Generated: {PNG_PATH} ({PNG_PATH.stat().st_size} bytes)")
    print(f"Parsed {len(rows)} rows; actual points plotted up to Day {max(r.day for r in rows if r.actual is not None)}")


if __name__ == "__main__":
    main()

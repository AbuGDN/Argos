"""Gera android/.../ui/ArgosIconPaths.kt: os ícones do app (os que substituem emojis e os da interface).

    cd backend && .venv/Scripts/python tools/gerar_icones.py

Desenhos do Phosphor Icons, estilo "duotone" (licença MIT), do pacote npm @phosphor-icons/core na versão
fixa abaixo. Cada ícone tem duas camadas: o preenchimento translúcido (o "vidro") e o contorno. Até
21/12/2026 eram Material Symbols outlined; o dono escolheu o Phosphor Duotone para o visual de vidro.
Só entram os ícones das tabelas abaixo: o pacote inteiro pesaria vários MB num APK que não é encolhido
(isMinifyEnabled = false).

Emoji novo como ícone num título de cartão, botão ou ferramenta? Acrescente em ICONS (nomes possíveis, na
ordem de preferência; vale o primeiro que existir) e rode de novo. Emoji sem ícone continua aparecendo
como emoji — nada some. Os marcadores do mapa (avião e navio) não usam este arquivo: ver MapMarkers.kt.
"""
from __future__ import annotations

import io
import re
import subprocess
import sys
import tarfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "android/app/src/main/java/com/abugdn/wid/ui/ArgosIconPaths.kt"
VERSION = "2.1.1"
URL = f"https://registry.npmjs.org/@phosphor-icons/core/-/core-{VERSION}.tgz"

ICONS = {
    "⚠": ["warning"], "✈": ["airplane"], "📡": ["broadcast"], "👁": ["eye"], "📅": ["calendar-blank"],
    "🎯": ["crosshair"], "🔥": ["fire"], "⚓": ["anchor"], "🗺": ["map-trifold"],
    "⚖": ["scales"], "🚢": ["boat"], "🌐": ["globe"], "📍": ["map-pin"],
    "🚨": ["siren"], "🔫": ["sword"],
    "★": ["star"], "🛢": ["gas-can", "drop"], "🕊": ["bird"], "🗂": ["folders"], "🔔": ["bell"],
    "📊": ["chart-bar"], "👤": ["user"], "🔍": ["magnifying-glass"], "🌍": ["globe-hemisphere-east"],
    "📰": ["newspaper"], "🌡": ["thermometer"], "🌾": ["plant"], "⛽": ["gas-pump"], "🤝": ["handshake"],
    "📉": ["trend-down"], "✅": ["check-circle"], "🧩": ["puzzle-piece"], "🎲": ["dice-five"],
    "🩸": ["drop"], "🏚": ["house-line"], "🏛": ["bank"], "📜": ["scroll"],
    "🌋": ["mountains"], "⏳": ["hourglass-high"], "🗓": ["calendar"],
    "✓": ["check"], "🕰": ["clock-counter-clockwise"], "✏": ["pencil-simple"], "🗣": ["megaphone"],
    "🛰": ["planet", "globe-simple"], "🪖": ["medal-military"], "🔁": ["repeat"], "🔎": ["magnifying-glass-plus"],
    "🧠": ["brain"], "⚑": ["flag"], "✕": ["x"], "📁": ["folder"], "🌦": ["cloud-sun"],
    "🎓": ["graduation-cap"], "💬": ["chat-circle"], "💵": ["money"], "🧳": ["suitcase"], "🐔": ["egg"],
    "🍞": ["bread"], "🔢": ["hash"], "📚": ["books"], "📈": ["trend-up"], "📥": ["tray-arrow-down"],
    "🧲": ["magnet"], "❌": ["x-circle"], "🎗": ["hand-heart"], "⛔": ["prohibit"], "☀": ["sun"],
    "☾": ["moon"], "🧭": ["compass"], "🏠": ["house"], "📖": ["book-open"], "🎨": ["palette"],
    "📶": ["cell-signal-full"], "🗞": ["newspaper-clipping"], "📏": ["ruler"], "👀": ["users-three"],
    "🕯": ["heart-break"], "💰": ["piggy-bank"], "☢": ["radioactive"], "🕸": ["graph", "share-network"],
    "🔬": ["microscope"], "🚫": ["prohibit"], "🟢": ["radio-button"], "⚙": ["gear"], "🧰": ["toolbox"],
    "✔": ["check"], "🧮": ["calculator"], "🕘": ["clock"], "🛒": ["shopping-cart"], "📦": ["package"],
    "🧾": ["receipt"], "📱": ["device-mobile"], "🖥": ["desktop"],
    "▶": ["play-circle"],
    # Temas da tela Hoje (TOPIC_LABELS em Models.kt).
    "🛸": ["drone"], "🚀": ["rocket-launch"], "🩹": ["bandaids"], "💻": ["laptop"],
}

# Ícones da interface (barras, voltar, fechar...): nome usado no Kotlin (objeto Ph em ArgosIcons.kt) → Phosphor.
UI = {
    "ArrowBack": "arrow-left", "Close": "x", "Share": "share-network", "Star": "star",
    "Search": "magnifying-glass", "Settings": "gear", "Refresh": "arrow-clockwise", "Place": "map-pin",
    "Notifications": "bell", "Info": "info", "Home": "house", "Build": "wrench", "Radar": "crosshair",
    "CaretRight": "caret-right", "CaretDown": "caret-down", "Library": "books",
    "Layers": "stack", "Trend": "chart-line-up",
}


def load() -> dict[str, tuple[str, str]]:
    """{nome: (camada translúcida, contorno)} de todos os ícones duotone do pacote."""
    r = subprocess.run(["curl", "-sfL", "--max-time", "120", URL], capture_output=True)
    if r.returncode != 0:
        sys.exit(f"não baixou {URL}")
    icons = {}
    with tarfile.open(fileobj=io.BytesIO(r.stdout), mode="r:gz") as tar:
        for m in tar.getmembers():
            hit = re.fullmatch(r"package/assets/duotone/(.+)-duotone\.svg", m.name)
            if not hit:
                continue
            svg = tar.extractfile(m).read().decode("utf-8")
            paths = re.findall(r'<path d="([^"]+)"( opacity="[^"]+")?', svg)
            back = " ".join(d for d, op in paths if op)
            front = " ".join(d for d, op in paths if not op)
            icons[hit.group(1)] = (back, front)
    return icons


def kt_map(name: str, entries: list[tuple[str, str, str]]) -> str:
    body = "\n".join(f'    "{k}" to "{v}", // {c}' for k, v, c in entries)
    return f"internal val {name}: Map<String, String> = mapOf(\n{body}\n)\n"


def main() -> None:
    icons = load()
    front, back = [], []
    for emoji, names in ICONS.items():
        name = next((n for n in names if n in icons), None)
        if name is None:
            sys.exit(f"nenhum ícone existe para {emoji}: {names}")
        b, f = icons[name]
        front.append((emoji, f, name))
        back.append((emoji, b, name))
    ui_front, ui_back = [], []
    for key, name in UI.items():
        if name not in icons:
            sys.exit(f"ícone de interface inexistente: {name}")
        b, f = icons[name]
        ui_front.append((key, f, name))
        ui_back.append((key, b, name))
    OUT.write_text(
        "package com.abugdn.wid.ui\n\n"
        f"// GERADO por backend/tools/gerar_icones.py (Phosphor Icons {VERSION} duotone, MIT).\n"
        "// Não edite à mão. Caminhos SVG na caixa 0 0 256 256; *_BACK = camada translúcida do duotone.\n\n"
        + kt_map("EMOJI_ICON_PATHS", front) + "\n"
        + kt_map("EMOJI_ICON_BACK", back) + "\n"
        + kt_map("UI_ICON_PATHS", ui_front) + "\n"
        + kt_map("UI_ICON_BACK", ui_back),
        encoding="utf-8", newline="\n")
    print(f"escrito {OUT} ({len(front)} ícones de emoji, {len(ui_front)} de interface)")


if __name__ == "__main__":
    main()

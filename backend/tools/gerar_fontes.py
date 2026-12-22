"""Gera os arquivos de peso fixo de android/app/src/main/res/font a partir das fontes variáveis.

Por que fixos: com arquivo variável o peso é aplicado na hora de carregar, e o Compose às vezes devolvia a
Plus Jakarta sem ele (títulos finos, dependendo da ordem da tela; visto no emulador em 22/12/2026).

Uso (precisa de `pip install fonttools`, fora do requirements do CI):
    python tools/gerar_fontes.py <pasta com inter.ttf, plus_jakarta.ttf e cinzel.ttf variáveis (Google Fonts, OFL)>
"""
import sys
from pathlib import Path

from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

OUT = Path(__file__).resolve().parents[2] / "android/app/src/main/res/font"
WEIGHTS = {"inter": (400, 500, 600, 700), "plus_jakarta": (500, 600, 700, 800), "cinzel": (600, 700)}

src = Path(sys.argv[1])
for name, weights in WEIGHTS.items():
    for w in weights:
        font = TTFont(src / f"{name}.ttf")
        axes = {a.axisTag: a.defaultValue for a in font["fvar"].axes}
        axes["wght"] = w
        fixed = instancer.instantiateVariableFont(font, axes)
        fixed["OS/2"].usWeightClass = w
        fixed.save(OUT / f"{name}_{w}.ttf")
        print(name, w, (OUT / f"{name}_{w}.ttf").stat().st_size)

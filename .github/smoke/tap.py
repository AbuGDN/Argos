"""Toca no elemento da tela cujo texto (ou descrição) contém o argumento. Usa o uiautomator.

Com "swipe" como segundo argumento, arrasta a partir do elemento para a esquerda (rola uma
fileira de botões que passa da largura da tela).
"""
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

target = sys.argv[1]
raw = subprocess.run(["adb", "exec-out", "uiautomator", "dump", "/dev/tty"], capture_output=True).stdout.decode("utf-8", "replace")
# Leitor de XML de verdade: com aspas na manchete o Android delimita o campo com apóstrofo e a regex quebrava.
end = raw.rfind("</hierarchy>")
tree = ET.fromstring(raw[raw.index("<hierarchy"):end] + "</hierarchy>") if end >= 0 else ET.Element("vazio")
nodes = [(n.get("bounds", ""), n.get("text", ""), n.get("content-desc", "")) for n in tree.iter("node")]
# Texto exato primeiro: "Ferramentas" achava antes um trecho maior que só continha a palavra.
exact = [n for n in nodes if target in (n[1], n[2])]
partial = [n for n in nodes if target in n[1] or target in n[2]]
# Depois sem diferenciar maiúsculas: rótulos do visual novo (1.0.49) saem em caixa alta.
low = target.lower()
loose = [n for n in nodes if low in (n[1].lower(), n[2].lower())]
for bounds, text, desc in (exact + loose + partial)[:1]:
    x1, y1, x2, y2 = map(int, re.search(r"\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]", bounds).groups())
    cx, cy = (x1 + x2) // 2, (y1 + y2) // 2
    if len(sys.argv) > 2 and sys.argv[2] == "swipe":
        subprocess.run(["adb", "shell", "input", "swipe", str(cx), str(cy), str(max(cx - 700, 10)), str(cy), "400"])
        print(f"arrastou a partir de '{target}'")
    else:
        subprocess.run(["adb", "shell", "input", "tap", str(cx), str(cy)])
        print(f"tocou em '{target}'")
    sys.exit(0)
print(f"não achou '{target}'")
sys.exit(1)  # não achou: o run.sh pode testar o código

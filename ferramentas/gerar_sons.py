"""Gera os efeitos sonoros do Pocket Arcade (estilo chiptune, ondas quadradas).

Uso:  python ferramentas/gerar_sons.py
Saída: app/src/main/res/raw/*.wav  (mono, 16 bits, 22050 Hz)
"""
import math
import struct
import wave
from pathlib import Path

TAXA = 22050
SAIDA = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "res" / "raw"


def nota(freq, duracao, volume=0.35, onda="quadrada", deslize=0.0):
    """Gera as amostras de uma nota com envelope curto de ataque e queda."""
    total = int(TAXA * duracao)
    amostras = []
    fase = 0.0
    for i in range(total):
        f = freq + deslize * (i / total)
        fase += f / TAXA
        if onda == "quadrada":
            valor = 1.0 if (fase % 1.0) < 0.5 else -1.0
        elif onda == "triangulo":
            valor = 4 * abs((fase % 1.0) - 0.5) - 1
        else:
            valor = math.sin(2 * math.pi * fase)
        ataque = min(1.0, i / (TAXA * 0.005))
        queda = 1.0 - (i / total) ** 2
        amostras.append(valor * volume * ataque * queda)
    return amostras


def silencio(duracao):
    return [0.0] * int(TAXA * duracao)


def salvar(nome, amostras):
    SAIDA.mkdir(parents=True, exist_ok=True)
    with wave.open(str(SAIDA / f"{nome}.wav"), "wb") as arquivo:
        arquivo.setnchannels(1)
        arquivo.setsampwidth(2)
        arquivo.setframerate(TAXA)
        arquivo.writeframes(b"".join(
            struct.pack("<h", int(max(-1.0, min(1.0, a)) * 32767)) for a in amostras))
    print(f"{nome}.wav  ({len(amostras) / TAXA:.2f} s)")


# Vitória: arpejo ascendente de dó maior
vitoria = []
for freq in (523, 659, 784):
    vitoria += nota(freq, 0.09)
vitoria += nota(1047, 0.28)
salvar("som_vitoria", vitoria)

# Derrota: notas descendentes com a última "escorregando"
derrota = nota(392, 0.14) + nota(311, 0.14) + nota(262, 0.40, deslize=-90)
salvar("som_derrota", derrota)

# Empate: dois bipes iguais, neutros
empate = nota(440, 0.09, onda="triangulo", volume=0.5) + silencio(0.06) \
    + nota(440, 0.12, onda="triangulo", volume=0.5)
salvar("som_empate", empate)

# Sorteio: roleta de bipes acelerando e um "ding" final
sorteio = []
for passo, freq in enumerate((660, 520, 700, 560, 740, 600, 780, 640)):
    sorteio += nota(freq, 0.045 + passo * 0.004, volume=0.25)
sorteio += nota(1175, 0.30, onda="seno", volume=0.55)
salvar("som_sorteio", sorteio)

# Cofre aberto: sequência de cliques e acorde brilhante
cofre = []
for _ in range(3):
    cofre += nota(1500, 0.02, volume=0.25) + silencio(0.05)
cofre += nota(784, 0.08) + nota(988, 0.08) + nota(1319, 0.30)
salvar("som_cofre_aberto", cofre)

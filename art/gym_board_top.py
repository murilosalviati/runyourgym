# Gera a textura do topo do Placar do Ginasio: o desenho do autor, com cinza no lugar do vermelho.
# Medidas tiradas do original de 1932x1932.
from PIL import Image, ImageDraw

FULL, OUT = 1932, 256
C = FULL // 2
INK, GRAY, WHITE, GOLD = (51, 51, 51), (140, 140, 140), (255, 255, 255), (222, 165, 40)


def disc(d, r, fill):
    d.ellipse([C - r, C - r, C + r, C + r], fill=fill)


ball = Image.new('RGB', (FULL, FULL), WHITE)
d = ImageDraw.Draw(ball)
# metade de cima em cinza, com a faixa reta de 120 no meio
d.rectangle([0, 0, FULL, C], fill=GRAY)
d.rectangle([0, C - 60, FULL, C + 60], fill=INK)
disc(d, 404, INK)
disc(d, 290, WHITE)
d.ellipse([0, 0, FULL, FULL], outline=INK, width=106)

img = Image.new('RGB', (FULL, FULL), GOLD)
circle = Image.new('L', (FULL, FULL), 0)
ImageDraw.Draw(circle).ellipse([0, 0, FULL, FULL], fill=255)
img.paste(ball, mask=circle)
# um respiro dourado em volta da bola
framed = Image.new('RGB', (2112, 2112), GOLD)
framed.paste(img, (90, 90))
framed.resize((OUT, OUT), Image.LANCZOS).save('common/resources/assets/runyourgym/textures/block/gym_board_top.png')

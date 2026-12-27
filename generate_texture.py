"""
Генератор текстуры эхо-компаса (16x16).
Требуется: pip install pillow
Запуск:    python generate_texture.py
"""
import os
import sys

try:
    from PIL import Image
except ImportError:
    print("❌ Не найдена библиотека Pillow.")
    print("   Установите: pip install pillow")
    raise SystemExit(1)

# Палитра: символ -> (R, G, B, A)
PALETTE = {
    '.': (0, 0, 0, 0),            # прозрачный
    'C': (30, 20, 50, 255),       # тёмный контур
    'O': (60, 40, 90, 255),       # обод
    'o': (140, 100, 200, 255),    # средний фиолетовый
    'A': (220, 180, 255, 255),    # светлый блик
    'G': (255, 255, 255, 255),    # белая игла
    'g': (180, 180, 180, 255),    # серая тень иглы
    'R': (220, 80, 80, 255),      # красный кончик иглы
}

ART = [
    "..CCCCCCCCCCCC..",
    ".COOOOOOOOOOOOC.",
    "COOooooooooooOOC",
    "COoAAAAAAAAAAoOC",
    "COoAAoRRRRAAoOOC",
    "COoAoRggggRoAoOC",
    "COoAoGg..gGoAoOC",
    "COoAoGg..gGoAoOC",
    "COoAoGg..gGoAoOC",
    "COoAoGggggGoAoOC",
    "COoAAoGGGGAAoOOC",
    "COoAAAAAAAAAAoOC",
    "COOooooooooooOOC",
    ".COOOOOOOOOOOOC.",
    "..CCCCCCCCCCCC..",
    "................",
]

TEXTURE_PATH = "src/main/resources/assets/echocompass/textures/item/echo_compass.png"
PREVIEW_PATH = "echo_compass_preview_128x128.png"


def validate_art():
    errors = []
    if len(ART) != 16:
        errors.append(f"Ожидается 16 строк, получено {len(ART)}")
    for i, row in enumerate(ART):
        if len(row) != 16:
            errors.append(f"Строка {i}: длина {len(row)}, ожидается 16")
        for ch in row:
            if ch not in PALETTE:
                errors.append(f"Строка {i}: символ '{ch}' отсутствует в PALETTE")
    if errors:
        print("❌ ОШИБКИ:")
        for e in errors:
            print(f"   - {e}")
        sys.exit(1)


def generate():
    validate_art()

    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(ART):
        for x, ch in enumerate(row):
            img.putpixel((x, y), PALETTE[ch])

    os.makedirs(os.path.dirname(TEXTURE_PATH), exist_ok=True)
    img.save(TEXTURE_PATH)
    print(f"✅ Текстура: {TEXTURE_PATH}")

    preview = img.resize((128, 128), Image.NEAREST)
    preview.save(PREVIEW_PATH)
    print(f"✅ Превью:   {PREVIEW_PATH}")


if __name__ == "__main__":
    generate()

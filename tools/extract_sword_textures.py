"""Extract 100 genuinely separate sprites from ten generated contact sheets."""

from collections import deque
from pathlib import Path
from PIL import Image


ROOT = Path(__file__).resolve().parents[1]
REFERENCE_DIR = ROOT / "art" / "reference"
OUTPUT_DIR = ROOT / "src" / "main" / "resources" / "assets" / "swordex" / "textures" / "item"
OUTPUT_DIR.mkdir(parents=True, exist_ok=True)


def is_subject(pixel: tuple[int, int, int, int]) -> bool:
    r, g, b, a = pixel
    # The sheets were generated against chroma green. A generous threshold
    # also removes the green antialias fringe around the original sprites.
    green = g > 70 and g > r * 1.28 and g > b * 1.28
    return a > 0 and not green


def components(image: Image.Image) -> list[list[int]]:
    width, height = image.size
    pixels = list(image.get_flattened_data())
    mask = bytearray(is_subject(pixel) for pixel in pixels)
    found: list[list[int]] = []

    for start in range(width * height):
        if not mask[start]:
            continue
        mask[start] = 0
        queue = deque([start])
        component: list[int] = []
        while queue:
            current = queue.popleft()
            component.append(current)
            x, y = current % width, current // width
            for dy in (-1, 0, 1):
                ny = y + dy
                if ny < 0 or ny >= height:
                    continue
                for dx in (-1, 0, 1):
                    if dx == 0 and dy == 0:
                        continue
                    nx = x + dx
                    if nx < 0 or nx >= width:
                        continue
                    neighbor = ny * width + nx
                    if mask[neighbor]:
                        mask[neighbor] = 0
                        queue.append(neighbor)
        if len(component) >= 4:
            found.append(component)
    return found


def extract_sheet(sheet_number: int) -> None:
    path = REFERENCE_DIR / f"sword_sheet_{sheet_number:02d}.png"
    image = Image.open(path).convert("RGBA")
    width, height = image.size
    source_pixels = list(image.get_flattened_data())
    groups: list[list[list[int]]] = [[] for _ in range(10)]

    # Assign whole connected pieces, not individual pixels. Thus a flame that
    # crosses a geometric cell boundary stays with its own sword.
    for component in components(image):
        cx = sum(index % width for index in component) / len(component)
        cy = sum(index // width for index in component) / len(component)
        nearest = min(
            range(10),
            key=lambda slot: (
                (cx - ((slot % 5) + 0.5) * width / 5) / (width / 5)
            ) ** 2
            + (
                (cy - ((slot // 5) + 0.5) * height / 2) / (height / 2)
            ) ** 2,
        )
        groups[nearest].append(component)

    for local_index, assigned_components in enumerate(groups):
        if not assigned_components:
            raise RuntimeError(f"No sprite found in sheet {sheet_number}, slot {local_index}")
        largest = max(len(component) for component in assigned_components)
        minimum_piece_size = max(20, round(largest * 0.03))
        indices = [
            index
            for component in assigned_components
            if len(component) >= minimum_piece_size
            for index in component
        ]
        xs = [index % width for index in indices]
        ys = [index // width for index in indices]
        left, right = max(0, min(xs) - 3), min(width - 1, max(xs) + 3)
        top, bottom = max(0, min(ys) - 3), min(height - 1, max(ys) + 3)

        isolated = Image.new("RGBA", (right - left + 1, bottom - top + 1))
        isolated_pixels = isolated.load()
        for index in indices:
            x, y = index % width, index // width
            isolated_pixels[x - left, y - top] = source_pixels[index]

        ratio = min(60 / isolated.width, 60 / isolated.height)
        target_size = (
            max(1, round(isolated.width * ratio)),
            max(1, round(isolated.height * ratio)),
        )
        isolated = isolated.resize(target_size, Image.Resampling.NEAREST)
        canvas = Image.new("RGBA", (64, 64))
        canvas.alpha_composite(
            isolated,
            ((64 - target_size[0]) // 2, (64 - target_size[1]) // 2),
        )
        global_index = (sheet_number - 1) * 10 + local_index + 1
        canvas.save(OUTPUT_DIR / f"sword_{global_index:03d}.png")


def main() -> None:
    for sheet_number in range(1, 11):
        extract_sheet(sheet_number)
    preview = Image.new("RGBA", (640, 640), (15, 18, 24, 255))
    for index in range(100):
        sprite = Image.open(OUTPUT_DIR / f"sword_{index + 1:03d}.png").convert("RGBA")
        preview.alpha_composite(sprite, ((index % 10) * 64, (index // 10) * 64))
    preview.save(REFERENCE_DIR / "swordex_100_preview.png")


if __name__ == "__main__":
    main()

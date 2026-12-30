from pathlib import Path

from PIL import Image, ImageDraw


ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "artwork" / "icon_source.jpg"
RES = ROOT / "app" / "src" / "main" / "res"


def cover(image: Image.Image, size: int) -> Image.Image:
    image = image.convert("RGBA")
    ratio = max(size / image.width, size / image.height)
    new_size = (round(image.width * ratio), round(image.height * ratio))
    resized = image.resize(new_size, Image.Resampling.LANCZOS)
    left = (resized.width - size) // 2
    top = (resized.height - size) // 2
    return resized.crop((left, top, left + size, top + size))


def rounded(image: Image.Image, radius: int) -> Image.Image:
    mask = Image.new("L", image.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, image.width - 1, image.height - 1), radius=radius, fill=255
    )
    output = Image.new("RGBA", image.size, (0, 0, 0, 0))
    output.paste(image, (0, 0), mask)
    return output


def circular(image: Image.Image) -> Image.Image:
    mask = Image.new("L", image.size, 0)
    ImageDraw.Draw(mask).ellipse((0, 0, image.width - 1, image.height - 1), fill=255)
    output = Image.new("RGBA", image.size, (0, 0, 0, 0))
    output.paste(image, (0, 0), mask)
    return output


def save(image: Image.Image, path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, "PNG", optimize=True)
    print(f"{path.relative_to(ROOT)}  {image.size[0]}x{image.size[1]}")


def main() -> None:
    original = Image.open(SOURCE).convert("RGBA")

    for density, factor in (("mdpi", 1.0), ("hdpi", 1.5), ("xhdpi", 2.0),
                            ("xxhdpi", 3.0), ("xxxhdpi", 4.0)):
        legacy_size = round(48 * factor)
        base = cover(original, legacy_size)
        save(rounded(base, round(legacy_size * 0.18)),
             RES / f"mipmap-{density}" / "ic_launcher.png")
        save(circular(base), RES / f"mipmap-{density}" / "ic_launcher_round.png")

        canvas_size = round(108 * factor)
        content_size = round(72 * factor)
        padding = (canvas_size - content_size) // 2
        foreground = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))
        art = rounded(cover(original, content_size), round(content_size * 0.18))
        foreground.paste(art, (padding, padding))
        save(foreground, RES / f"mipmap-{density}" / "ic_launcher_foreground.png")

    save(rounded(cover(original, 256), 46), RES / "drawable-nodpi" / "app_mark.png")


if __name__ == "__main__":
    main()

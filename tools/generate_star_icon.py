"""Generate a glossy, faceted 3D gold star used for days with notes."""
from __future__ import annotations

import math
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "app" / "src" / "main" / "res" / "drawable-nodpi" / "widget_note_star.png"

SIZE = 256
SS = 4
W = SIZE * SS


def star_points(cx: float, cy: float, outer: float, inner: float) -> list[tuple[float, float]]:
    points: list[tuple[float, float]] = []
    for i in range(10):
        angle = math.radians(-90 + i * 36)
        radius = outer if i % 2 == 0 else inner
        points.append((cx + radius * math.cos(angle), cy + radius * math.sin(angle)))
    return points


def lerp(a: tuple[int, int, int], b: tuple[int, int, int], t: float) -> tuple[int, int, int]:
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))  # type: ignore[return-value]


def main() -> None:
    cx = W * 0.5
    cy = W * 0.49
    outer = W * 0.405
    inner = outer * 0.47
    points = star_points(cx, cy, outer, inner)

    # Soft drop shadow so the star reads as a raised object on white and blue backgrounds.
    shadow = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).polygon([(x, y + W * 0.035) for x, y in points], fill=(125, 72, 0, 105))
    shadow = shadow.filter(ImageFilter.GaussianBlur(W * 0.035))

    # Vertical gold gradient, bright at the top and warm amber at the bottom.
    gradient = Image.new("RGBA", (W, W))
    gd = ImageDraw.Draw(gradient)
    for y in range(W):
        t = y / max(1, W - 1)
        if t < 0.45:
            color = lerp((255, 244, 166), (255, 199, 48), t / 0.45)
        else:
            color = lerp((255, 199, 48), (214, 120, 8), (t - 0.45) / 0.55)
        gd.line([(0, y), (W, y)], fill=color + (255,))

    # Faceted planes from the center to each ridge produce the 3D pinwheel effect.
    facets = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    fd = ImageDraw.Draw(facets)
    center = (cx, cy)
    for i in range(10):
        p1 = points[i]
        p2 = points[(i + 1) % 10]
        mid = ((p1[0] + p2[0]) / 2, (p1[1] + p2[1]) / 2)
        if i % 2 == 0:
            # Lit plane
            fd.polygon([center, p1, p2], fill=(255, 255, 255, 62))
        else:
            # Shaded plane
            fd.polygon([center, p1, p2], fill=(155, 82, 0, 46))
        # Bright ridge from the center to each outward tip.
        if i % 2 == 0:
            fd.line([center, p1], fill=(255, 250, 214, 155), width=SS * 2)
        else:
            fd.line([center, p1], fill=(255, 225, 130, 90), width=SS * 2)

    # Glossy highlight patch on the upper-left face.
    gloss = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    gr = ImageDraw.Draw(gloss)
    gr.ellipse(
        [cx - outer * 0.62, cy - outer * 0.72, cx + outer * 0.15, cy - outer * 0.10],
        fill=(255, 255, 255, 150),
    )
    gloss = gloss.filter(ImageFilter.GaussianBlur(W * 0.018))

    art = gradient
    art = Image.alpha_composite(art, facets)
    art = Image.alpha_composite(art, gloss)

    mask = Image.new("L", (W, W), 0)
    ImageDraw.Draw(mask).polygon(points, fill=255)
    art.putalpha(mask)

    # Warm bevelled outline for crispness at small widget sizes.
    edge = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    ed = ImageDraw.Draw(edge)
    ed.line(points + [points[0]], fill=(190, 107, 0, 205), width=SS * 3, joint="curve")

    canvas = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    canvas = Image.alpha_composite(canvas, shadow)
    canvas = Image.alpha_composite(canvas, art)
    canvas = Image.alpha_composite(canvas, edge)
    final = canvas.resize((SIZE, SIZE), Image.Resampling.LANCZOS)

    OUT.parent.mkdir(parents=True, exist_ok=True)
    final.save(OUT, "PNG", optimize=True)
    print(f"{OUT} {final.size} {OUT.stat().st_size} bytes")


if __name__ == "__main__":
    main()

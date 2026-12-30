from datetime import date
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "app" / "src" / "main" / "res" / "drawable-nodpi" / "widget_preview_4x4.png"


def font(size: int, bold: bool = False):
    candidates = [
        Path(r"C:\Windows\Fonts\msyhbd.ttc" if bold else r"C:\Windows\Fonts\msyh.ttc"),
        Path(r"C:\Windows\Fonts\simhei.ttf"),
    ]
    for path in candidates:
        if path.exists():
            return ImageFont.truetype(str(path), size)
    return ImageFont.load_default()


def center_text(draw: ImageDraw.ImageDraw, xy, text, fill, fnt):
    box = draw.textbbox((0, 0), text, font=fnt)
    w = box[2] - box[0]
    h = box[3] - box[1]
    draw.text((xy[0] - w / 2, xy[1] - h / 2 - box[1]), text, font=fnt, fill=fill)


def main() -> None:
    size = 640
    image = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    draw.rounded_rectangle((0, 0, size - 1, size - 1), radius=88, fill="#FFFFFF")
    draw.rounded_rectangle((1, 1, size - 2, size - 2), radius=87, outline="#E3ECF8", width=3)

    draw.text((48, 38), "2026年12月", font=font(40, True), fill="#0F172A")
    draw.text((492, 48), "今天", font=font(22, True), fill="#2563EB")

    weekdays = ["日", "一", "二", "三", "四", "五", "六"]
    cell_w = (size - 56) / 7
    x0 = 28
    for i, label in enumerate(weekdays):
        center_text(draw, (x0 + cell_w * (i + 0.5), 120), label, "#64748B", font(22, True))

    first_weekday = date(2026, 12, 1).weekday() % 7  # Sunday = 0
    days = 31
    selected = 22
    today = 30
    duties = {3, 4, 5, 6, 7, 8, 9, 10, 11, 12}
    weeks = {17, 18, 19, 20, 22, 23, 24, 25, 26}
    rests = {16, 17, 18, 19, 22, 23, 24, 25, 26}
    for day in range(1, days + 1):
        index = first_weekday + day - 1
        row, col = divmod(index, 7)
        cx = x0 + cell_w * (col + 0.5)
        cy = 188 + row * 88
        if day == selected:
            draw.ellipse((cx - 31, cy - 31, cx + 31, cy + 31), fill="#2563EB")
            color = "#FFFFFF"
        elif day == today:
            draw.ellipse((cx - 30, cy - 30, cx + 30, cy + 30), outline="#2563EB", width=4)
            color = "#2563EB"
        else:
            color = "#0F172A"
        center_text(draw, (cx, cy), str(day), color, font(30, day in (today, selected)))

        markers = []
        if day in duties:
            markers.append("#3B82F6")
        if day in weeks:
            markers.append("#F59E0B")
        if day in rests:
            markers.append("#22C55E")
        if markers:
            start = cx - (len(markers) * 18 - 6) / 2
            for mi, color_hex in enumerate(markers):
                mx = start + mi * 18
                my = cy + 40
                draw.ellipse((mx - 6, my - 6, mx + 6, my + 6), fill=color_hex)

    draw.line((40, 608, size - 40, 608), fill="#EDF2F8", width=2)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    image.save(OUT, "PNG", optimize=True)
    print(f"{OUT} {image.size}")


if __name__ == "__main__":
    main()

from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app" / "src" / "main" / "res"
LAYOUT = RES / "layout"
DRAWABLE = RES / "drawable"
LAYOUT.mkdir(parents=True, exist_ok=True)
DRAWABLE.mkdir(parents=True, exist_ok=True)
NS = 'xmlns:android="http://schemas.android.com/apk/res/android"'

BAND_COLORS = {
    "duty": "#3B82F6",
    "week": "#F59E0B",
    "rest": "#22C55E",
}


def marker(cell: int, kind: str, tall: bool) -> str:
    width = "10dp" if tall else "9dp"
    height = "9dp" if tall else "8dp"
    return (
        f'<TextView android:id="@+id/widget_{kind}_{cell}" '
        f'android:layout_width="{width}" android:layout_height="{height}" '
        'android:layout_marginStart="1dp" android:layout_marginEnd="1dp" '
        'android:gravity="center" android:includeFontPadding="false" '
        'android:text="" android:textSize="7sp" />'
    )


def cell(index: int, tall: bool) -> str:
    date_size = "24dp" if tall else "22dp"
    date_text = "13sp" if tall else "12sp"
    holiday_h = "3dp" if tall else "2dp"
    holiday_w = "18dp" if tall else "16dp"
    markers_h = "10dp" if tall else "9dp"
    markers = "\n".join(marker(index, kind, tall) for kind in ("duty", "week", "rest"))
    return f"""                <LinearLayout
                    android:id="@+id/widget_cell_{index}"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical">
                    <TextView
                        android:id="@+id/widget_holiday_{index}"
                        android:layout_width="{holiday_w}"
                        android:layout_height="{holiday_h}"
                        android:layout_marginBottom="1dp"
                        android:background="@drawable/widget_holiday_line"
                        android:includeFontPadding="false"
                        android:text=""
                        android:visibility="invisible" />
                    <FrameLayout
                        android:layout_width="match_parent"
                        android:layout_height="{date_size}">
                        <FrameLayout
                            android:id="@+id/widget_band_{index}"
                            android:layout_width="match_parent"
                            android:layout_height="match_parent"
                            android:background="@android:color/transparent"
                            android:visibility="gone" />
                        <TextView
                            android:id="@+id/widget_date_{index}"
                            android:layout_width="{date_size}"
                            android:layout_height="{date_size}"
                            android:layout_gravity="center"
                            android:background="@android:color/transparent"
                            android:gravity="center"
                            android:includeFontPadding="false"
                            android:text=""
                            android:textColor="#0F172A"
                            android:textSize="{date_text}" />
                        <ImageView
                            android:id="@+id/widget_star_{index}"
                            android:layout_width="{date_size}"
                            android:layout_height="{date_size}"
                            android:layout_gravity="center"
                            android:contentDescription="@null"
                            android:importantForAccessibility="no"
                            android:scaleType="fitCenter"
                            android:src="@drawable/widget_note_star"
                            android:visibility="gone" />
                    </FrameLayout>
                    <LinearLayout
                        android:id="@+id/widget_markers_{index}"
                        android:layout_width="wrap_content"
                        android:layout_height="{markers_h}"
                        android:gravity="center"
                        android:orientation="horizontal">
{markers}
                    </LinearLayout>
                </LinearLayout>"""


def calendar_rows(tall: bool) -> str:
    rows = []
    row_height = 'android:layout_height="42dp"' if tall else 'android:layout_height="0dp"\n                android:layout_weight="1"'
    for row in range(6):
        cells = "\n".join(cell(row * 7 + col, tall) for col in range(7))
        rows.append(f"""            <LinearLayout
                android:id="@+id/widget_row_{row}"
                android:layout_width="match_parent"
                {row_height}
                android:orientation="horizontal">
{cells}
            </LinearLayout>""")
    return "\n".join(rows)


def weekdays(tall: bool) -> str:
    height = "18dp" if tall else "14dp"
    text = "11sp" if tall else "10sp"
    items = []
    for col in range(7):
        items.append(
            f'<TextView android:id="@+id/widget_weekday_{col}" '
            f'android:layout_width="0dp" android:layout_height="{height}" '
            'android:layout_weight="1" android:gravity="center" '
            f'android:includeFontPadding="false" android:textSize="{text}" />'
        )
    return "\n".join(items)


def calendar(tall: bool) -> str:
    padding = "12dp" if tall else "8dp"
    header_h = "32dp" if tall else "28dp"
    header_text = "16sp" if tall else "15sp"
    today_h = "26dp" if tall else "24dp"
    gap = "8dp" if tall else "4dp"
    detail_h = "30dp" if tall else "22dp"
    detail_text = "12sp" if tall else "11sp"
    detail_margin = "2dp" if tall else "0dp"
    legend_items = []
    for kind, label in (("duty", "值班"), ("week", "值周"), ("rest", "休息")):
        legend_items.append(
            f"""                <TextView
                    android:id="@+id/widget_legend_dot_{kind}"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:includeFontPadding="false"
                    android:text="●"
                    android:textSize="7sp" />
                <TextView
                    android:id="@+id/widget_legend_text_{kind}"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="1dp"
                    android:layout_marginEnd="5dp"
                    android:includeFontPadding="false"
                    android:text="{label}"
                    android:textSize="9sp" />"""
        )
    legend = "\n".join(legend_items)
    return f"""<?xml version="1.0" encoding="utf-8"?>
<FrameLayout {NS}
    android:id="@+id/widget_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/widget_bg_panel_light"
    android:clipToOutline="true">
    <ImageView
        android:id="@+id/widget_bg_image"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:alpha="0.32"
        android:contentDescription="@null"
        android:importantForAccessibility="no"
        android:scaleType="centerCrop"
        android:visibility="gone" />
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:padding="{padding}">
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="{header_h}"
            android:gravity="center_vertical"
            android:orientation="horizontal">
            <TextView
                android:id="@+id/widget_prev"
                android:layout_width="30dp"
                android:layout_height="{header_h}"
                android:clickable="true"
                android:contentDescription="上个月"
                android:focusable="true"
                android:gravity="center"
                android:text="‹"
                android:textSize="21sp" />
            <TextView
                android:id="@+id/widget_month"
                android:layout_width="0dp"
                android:layout_height="{header_h}"
                android:layout_weight="1"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:includeFontPadding="false"
                android:text=""
                android:textSize="{header_text}"
                android:textStyle="bold" />
            <TextView
                android:id="@+id/widget_next"
                android:layout_width="30dp"
                android:layout_height="{header_h}"
                android:clickable="true"
                android:contentDescription="下个月"
                android:focusable="true"
                android:gravity="center"
                android:text="›"
                android:textSize="21sp" />
            <TextView
                android:id="@+id/widget_today"
                android:layout_width="40dp"
                android:layout_height="{today_h}"
                android:clickable="true"
                android:contentDescription="回到今天"
                android:focusable="true"
                android:gravity="center"
                android:includeFontPadding="false"
                android:text="今天"
                android:textSize="11sp" />
        </LinearLayout>
        <LinearLayout
            android:id="@+id/widget_dates_module"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:layout_marginTop="{gap}"
            android:background="@drawable/widget_dates_module_light"
            android:orientation="vertical"
            android:paddingTop="{'10dp' if tall else '8dp'}"
            android:paddingBottom="2dp">
        <LinearLayout
            android:id="@+id/widget_weekdays"
            android:layout_width="match_parent"
            android:layout_height="{'18dp' if tall else '16dp'}"
            android:gravity="center_vertical"
            android:orientation="horizontal">
{weekdays(tall)}
        </LinearLayout>
        <LinearLayout
            android:id="@+id/widget_calendar"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:gravity="center_vertical"
            android:orientation="vertical">
{calendar_rows(tall)}
        </LinearLayout>
        </LinearLayout>
        <LinearLayout
            android:id="@+id/widget_footer"
            android:layout_width="match_parent"
            android:layout_height="{detail_h}"
            android:gravity="center_vertical"
            android:orientation="horizontal">
            <TextView
                android:id="@+id/widget_detail"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:clickable="true"
                android:ellipsize="end"
                android:focusable="true"
                android:gravity="center_vertical"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text=""
                android:textSize="{detail_text}" />
            <LinearLayout
                android:id="@+id/widget_legend"
                android:layout_width="wrap_content"
                android:layout_height="match_parent"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:visibility="gone">
{legend}
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>
</FrameLayout>
"""


MEDIUM = f"""<?xml version="1.0" encoding="utf-8"?>
<FrameLayout {NS}
    android:id="@+id/widget_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/widget_bg_panel_light"
    android:clickable="true"
    android:clipToOutline="true"
    android:focusable="true">
    <ImageView
        android:id="@+id/widget_bg_image"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:alpha="0.32"
        android:contentDescription="@null"
        android:importantForAccessibility="no"
        android:scaleType="centerCrop"
        android:visibility="gone" />
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:padding="10dp">
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="22dp"
            android:gravity="center_vertical"
            android:orientation="horizontal">
            <TextView
                android:id="@+id/widget_title"
                android:layout_width="0dp"
                android:layout_height="22dp"
                android:layout_weight="1"
                android:gravity="center_vertical"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text=""
                android:textSize="13sp"
                android:textStyle="bold" />
            <TextView
                android:id="@+id/widget_open"
                android:layout_width="wrap_content"
                android:layout_height="22dp"
                android:gravity="center_vertical"
                android:includeFontPadding="false"
                android:text="打开 ›"
                android:textSize="10sp" />
        </LinearLayout>
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:orientation="horizontal"
            android:paddingTop="4dp">
            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:orientation="vertical">
                <TextView
                    android:id="@+id/widget_today_status"
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_weight="1"
                    android:gravity="center_vertical"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:text=""
                    android:textSize="11sp"
                    android:textStyle="bold" />
                <TextView
                    android:id="@+id/widget_next_status"
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_weight="1"
                    android:gravity="center_vertical"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:text=""
                    android:textSize="10sp" />
            </LinearLayout>
            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:orientation="vertical"
                android:paddingStart="8dp">
                <TextView
                    android:id="@+id/widget_upcoming_1"
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_weight="1"
                    android:gravity="center_vertical"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:text=""
                    android:textSize="10sp" />
                <TextView
                    android:id="@+id/widget_upcoming_2"
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_weight="1"
                    android:gravity="center_vertical"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:text=""
                    android:textSize="10sp" />
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>
</FrameLayout>
"""

SMALL = f"""<?xml version="1.0" encoding="utf-8"?>
<FrameLayout {NS}
    android:id="@+id/widget_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/widget_bg_panel_light"
    android:clickable="true"
    android:clipToOutline="true"
    android:focusable="true">
    <ImageView
        android:id="@+id/widget_bg_image"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:alpha="0.32"
        android:contentDescription="@null"
        android:importantForAccessibility="no"
        android:scaleType="centerCrop"
        android:visibility="gone" />
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:gravity="center_vertical"
        android:orientation="vertical"
        android:padding="10dp">
        <TextView
            android:id="@+id/widget_small_title"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:ellipsize="end"
            android:includeFontPadding="false"
            android:maxLines="1"
            android:text=""
            android:textSize="11sp"
            android:textStyle="bold" />
        <TextView
            android:id="@+id/widget_small_today"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="3dp"
            android:ellipsize="end"
            android:includeFontPadding="false"
            android:maxLines="1"
            android:text=""
            android:textSize="14sp"
            android:textStyle="bold" />
        <TextView
            android:id="@+id/widget_small_next"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="3dp"
            android:ellipsize="end"
            android:includeFontPadding="false"
            android:maxLines="2"
            android:text=""
            android:textSize="10sp" />
    </LinearLayout>
</FrameLayout>
"""


def shape(color: str, radius_tl: str, radius_tr: str, radius_br: str, radius_bl: str) -> str:
    return f"""<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="{color}" />
    <corners
        android:topLeftRadius="{radius_tl}"
        android:topRightRadius="{radius_tr}"
        android:bottomRightRadius="{radius_br}"
        android:bottomLeftRadius="{radius_bl}" />
</shape>
"""


def write_layout(name: str, content: str) -> None:
    path = LAYOUT / name
    path.write_text(content, encoding="utf-8")
    print(path.relative_to(ROOT))


def write_drawable(name: str, content: str) -> None:
    path = DRAWABLE / name
    path.write_text(content, encoding="utf-8")
    print(path.relative_to(ROOT))


def write_shapes() -> None:
    # Slightly translucent holiday line so it stays visible above tinted bands.
    write_drawable("widget_holiday_line.xml", shape("#B322C55E", "2dp", "2dp", "2dp", "2dp"))
    write_drawable("widget_holiday_line_muted.xml", shape("#7322C55E", "2dp", "2dp", "2dp", "2dp"))
    write_drawable("widget_footer_divider_light.xml", shape("#DDE6F0", "0dp", "0dp", "0dp", "0dp"))
    write_drawable("widget_footer_divider_dark.xml", shape("#2C3B52", "0dp", "0dp", "0dp", "0dp"))
    write_drawable("widget_dates_module_light.xml", shape("#F3F7FC", "14dp", "14dp", "14dp", "14dp"))
    write_drawable("widget_dates_module_dark.xml", shape("#162238", "14dp", "14dp", "14dp", "14dp"))
    for kind, color in BAND_COLORS.items():
        wash = "#33" + color.lstrip("#")
        selected_wash = "#66" + color.lstrip("#")
        for prefix, fill in (("", wash), ("selected_", selected_wash)):
            write_drawable(f"widget_band_{kind}_{prefix}full.xml", shape(fill, "0dp", "0dp", "0dp", "0dp"))
            write_drawable(f"widget_band_{kind}_{prefix}start.xml", shape(fill, "14dp", "0dp", "0dp", "14dp"))
            write_drawable(f"widget_band_{kind}_{prefix}end.xml", shape(fill, "0dp", "14dp", "14dp", "0dp"))
            write_drawable(f"widget_band_{kind}_{prefix}single.xml", shape(fill, "14dp", "14dp", "14dp", "14dp"))


if __name__ == "__main__":
    write_layout("widget_calendar_4x4.xml", calendar(False))
    write_layout("widget_calendar_4x4_tall.xml", calendar(True))
    write_layout("widget_calendar_4x2.xml", MEDIUM)
    write_layout("widget_calendar_2x2.xml", SMALL)
    write_shapes()

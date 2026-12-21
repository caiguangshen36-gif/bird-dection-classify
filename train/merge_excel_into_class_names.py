# -*- coding: utf-8 -*-
"""
把 Excel 映射表的 description（英文简介）合并进 class_names.json。

class_names.json 已含 cn / sn / common_name（由 make_class_names.py 从同一份 Excel 生成），
本脚本按 original_name == folder 补齐 description 字段。图鉴后续从 class_names.json 读取，
无需在运行时读 Excel。

用法：
    python merge_excel_into_class_names.py \
        --excel "深圳常见鸟类_top100.xlsx" \
        --json  "ai-service/models/class_names.json"
"""
import argparse
import io
import json
import sys
from pathlib import Path

from openpyxl import load_workbook

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")


def _cell(row, col, index):
    if index is None or index >= len(row):
        return None
    return row[index]


def main():
    ap = argparse.ArgumentParser(description="把 Excel 的 description 合并进 class_names.json")
    ap.add_argument("--excel", required=True, help="鸟种 Excel 映射表")
    ap.add_argument("--json", required=True, help="目标 class_names.json 路径")
    args = ap.parse_args()

    data = json.loads(Path(args.json).read_text(encoding="utf-8"))

    wb = load_workbook(args.excel, read_only=True, data_only=True)
    ws = wb.active
    rows = list(ws.iter_rows(values_only=True))
    header = [str(h).strip() if h is not None else "" for h in rows[0]]
    col = {h: i for i, h in enumerate(header)}
    if "original_name" not in col or "description" not in col:
        raise SystemExit(f"Excel 缺少列，实际表头: {header}")

    desc_by_orig = {}
    for r in rows[1:]:
        orig = _cell(r, col, col.get("original_name"))
        if orig is None or str(orig).strip() == "":
            continue
        desc = _cell(r, col, col.get("description"))
        desc_by_orig[str(orig).strip()] = desc

    filled = 0
    missed = []
    for item in data:
        folder = item.get("folder")
        if folder is not None and folder in desc_by_orig:
            desc = desc_by_orig[folder]
            item["description"] = str(desc).strip() if desc is not None else None
            filled += 1
        else:
            missed.append(folder)

    Path(args.json).write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"已补齐 description：{filled}，未匹配：{len(missed)}")
    if missed:
        print("未匹配清单:", ", ".join(str(m) for m in missed))
    print(f"已写回 -> {args.json}")


if __name__ == "__main__":
    main()

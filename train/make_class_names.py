# -*- coding: utf-8 -*-
"""
生成「类别索引 -> 名称」映射表。

YOLO 分类按文件夹名**字母序**给类别编号（0,1,2...），
这个脚本把每个索引对应回 Excel 里的中文名/学名/英文名。

用法：
    python make_class_names.py --data "E:/深圳鸟种_dataset" --excel "深圳常见鸟类_top100.xlsx" -o class_names.json
"""
import argparse
import io
import json
import sys
from pathlib import Path

from openpyxl import load_workbook

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")


def main():
    ap = argparse.ArgumentParser(description="生成类别名映射")
    ap.add_argument("--data", required=True, help="数据集根目录（含 train/）")
    ap.add_argument("--excel", required=True, help="鸟种 Excel 表")
    ap.add_argument("-o", "--output", default="class_names.json")
    args = ap.parse_args()

    # 训练时的类别顺序 = 字母序文件夹名
    classes = sorted(d.name for d in (Path(args.data) / "train").iterdir() if d.is_dir())

    # 从 Excel 读 original_name(AvesXXXX) -> {cn, sn, common_name}
    wb = load_workbook(args.excel, read_only=True, data_only=True)
    ws = wb.active
    rows = list(ws.iter_rows(values_only=True))
    header = [str(h).strip() if h is not None else "" for h in rows[0]]
    col = {h: i for i, h in enumerate(header)}

    lookup = {}
    for r in rows[1:]:
        key = r[col["original_name"]] if col["original_name"] < len(r) else None
        if key is None or str(key).strip() == "":
            continue
        key = str(key).strip()

        def get(c):
            return (r[col[c]] if c in col and col[c] < len(r) else None)

        lookup[key] = {"cn": get("cn"), "sn": get("sn"), "common_name": get("common_name")}

    names = []
    for i, c in enumerate(classes):
        info = lookup.get(c, {})
        names.append({
            "index": i,
            "folder": c,
            "cn": info.get("cn"),
            "sn": info.get("sn"),
            "common_name": info.get("common_name"),
        })
        cn = info.get("cn") or "(Excel 中未找到)"
        print(f"{i:3d}  {c}  ->  {cn}")

    with open(args.output, "w", encoding="utf-8") as f:
        json.dump(names, f, ensure_ascii=False, indent=2)
    print(f"\n已写出 {len(names)} 个类别 -> {args.output}")


if __name__ == "__main__":
    main()

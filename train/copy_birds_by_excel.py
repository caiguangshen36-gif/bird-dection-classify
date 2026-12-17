# -*- coding: utf-8 -*-
"""
根据 Excel 表的 original_name 列，从源目录复制对应文件夹到输出目录。

用法示例：
  python copy_birds_by_excel.py \
      -i "Z:/AI/分类模型/20260805_UnitedStates" \
      --excel "深圳常见鸟类_top100.xlsx" \
      -o "E:/深圳鸟种"

可选参数：
  --column    Excel 中用于匹配的列名，默认 original_name
  --dry-run   只预览，不实际复制
  --overwrite 目标已存在时覆盖（默认跳过）
"""
import argparse
import os
import shutil
import sys
import io

# Windows 控制台默认 GBK，统一用 UTF-8 输出，避免中文报错
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')


def read_names(excel_path, column):
    from openpyxl import load_workbook
    wb = load_workbook(excel_path, read_only=True, data_only=True)
    ws = wb.active
    rows = list(ws.iter_rows(values_only=True))
    if not rows:
        raise SystemExit(f"Excel 为空: {excel_path}")
    header = [str(h).strip() if h is not None else "" for h in rows[0]]
    if column not in header:
        raise SystemExit(f"Excel 表头中找不到列「{column}」，实际表头: {header}")
    idx = header.index(column)
    names = []
    for r in rows[1:]:
        if r is None or len(r) <= idx:
            continue
        v = r[idx]
        if v is None or str(v).strip() == "":
            continue
        names.append(str(v).strip())
    # 去重且保序
    seen = set()
    uniq = []
    for n in names:
        if n not in seen:
            seen.add(n)
            uniq.append(n)
    return uniq


def main():
    ap = argparse.ArgumentParser(description="按 Excel 的 original_name 列复制对应文件夹")
    ap.add_argument('-i', '--input', required=True, help='源目录（目标文件夹所在路径）')
    ap.add_argument('--excel', required=True, help='匹配用的 Excel 表')
    ap.add_argument('-o', '--output', required=True, help='输出目录')
    ap.add_argument('--column', default='original_name', help='Excel 中用于匹配的列名（默认 original_name）')
    ap.add_argument('--dry-run', action='store_true', help='只预览，不实际复制')
    ap.add_argument('--overwrite', action='store_true', help='目标已存在时覆盖（默认跳过）')
    args = ap.parse_args()

    src_dir = args.input
    out_dir = args.output
    if not os.path.isdir(src_dir):
        raise SystemExit(f"源目录不存在: {src_dir}")

    names = read_names(args.excel, args.column)
    print(f"Excel 读取到 {len(names)} 个待匹配条目（列: {args.column}）")

    src_entries = set(os.listdir(src_dir))
    hit = [n for n in names if n in src_entries]
    miss = [n for n in names if n not in src_entries]
    print(f"源目录内命中: {len(hit)} / {len(names)}；未命中: {len(miss)}")
    if miss:
        print("未命中清单:", ", ".join(miss))

    os.makedirs(out_dir, exist_ok=True)

    copied, skipped, failed = [], [], []
    for n in hit:
        s = os.path.join(src_dir, n)
        d = os.path.join(out_dir, n)
        if not os.path.exists(s):
            miss.append(n)
            continue
        if os.path.exists(d) and not args.overwrite:
            skipped.append(n)
            continue
        if args.dry_run:
            copied.append(n)
            continue
        try:
            if os.path.exists(d) and args.overwrite:
                shutil.rmtree(d)
            if os.path.isdir(s):
                shutil.copytree(s, d)
            else:
                os.makedirs(os.path.dirname(d) or ".", exist_ok=True)
                shutil.copy2(s, d)
            copied.append(n)
            print(f"[复制] {n}")
        except Exception as e:  # noqa: BLE001
            failed.append((n, str(e)))
            print(f"[失败] {n}: {e}")

    print("\n===== 汇总 =====")
    print(f"待匹配: {len(names)}")
    print(f"命中并{'（预览）' if args.dry_run else '复制'}成功: {len(copied)}")
    print(f"已存在跳过: {len(skipped)}")
    print(f"源目录缺失: {len(miss)}")
    print(f"失败: {len(failed)}")
    if skipped:
        print("跳过清单:", ", ".join(skipped))
    if failed:
        for n, e in failed:
            print(f"  {n}: {e}")
    if not args.dry_run:
        print(f"输出目录: {os.path.abspath(out_dir)}")


if __name__ == '__main__':
    main()

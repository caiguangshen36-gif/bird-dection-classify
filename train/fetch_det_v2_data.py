# -*- coding: utf-8 -*-
"""从 iNaturalist 拉取「检测 v2」训练数据。

两批：
  1) 大场景含鸟图：Aves（taxon_id=3）研究级图，先整批拉下，后续用检测模型
     过滤出「鸟占画面 < 50%」的大场景图（见 filter_big_scene.py）。
  2) 负样本：非鸟类研究级图（植物/真菌/昆虫），保证「无鸟」，写空标签即可。

说明：
  - iNaturalist 匿名 API 限流约 60 次/分钟，本脚本分页请求 ~20 次，安全。
  - 图片从 CDN 下载，用 4 线程并发，先取 large(1024) 再回退 medium/small。
  - 文件名用 photo_id 命名（全局唯一，天然去重，断点续传：已存在则跳过）。
  - 下载完写 manifest.csv 记录 observation_id/photo_id/license，便于后续
    与分类 held-out 测试集做去重。

用法：
  py -3 train/fetch_det_v2_data.py --out E:/bird_det_v2 --birds 3000 --negatives 1000 --workers 4
"""
import argparse
import csv
import re
import threading
import time
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

import requests

API_BASE = "https://api.inaturalist.org/v1/observations"
AVES_TAXON_ID = "3"  # 鸟纲

# 负样本来源：(taxon_id, 张数, 名称)。植物为主（树枝/树叶/草地最贴背景误检场景）
NEGATIVE_TAXA = [
    ("47126", 500, "Plantae"),   # 植物
    ("47170", 250, "Fungi"),     # 真菌
    ("47158", 250, "Insecta"),   # 昆虫
]

_tls = threading.local()


def _session():
    """每个线程一个 Session，避免共享 Session 的线程安全隐患。"""
    if not hasattr(_tls, "s"):
        s = requests.Session()
        s.headers.update({"User-Agent": "bird-det-v2-data/1.0 (research)"})
        _tls.s = s
    return _tls.s


def _swap_size(url: str, size: str) -> str:
    """把 iNaturalist 返回的 square 缩略图 URL 换成 large/medium/small。"""
    return re.sub(r"/square\.", f"/{size}.", url)


def fetch_observations(taxon_id: str, target: int, label: str) -> list:
    """分页拉取研究级带图观测，取每观测第一张图，返回元数据列表。"""
    entries = []
    page = 1
    while len(entries) < target:
        params = {
            "taxon_id": taxon_id,
            "quality_grade": "research",
            "photos": "true",
            "per_page": 200,
            "page": page,
            "order_by": "id",
            "order": "desc",
        }
        r = _session().get(API_BASE, params=params, timeout=30)
        r.raise_for_status()
        data = r.json()
        results = data.get("results") or []
        if not results:
            break
        for obs in results:
            photos = obs.get("photos") or []
            if not photos:
                continue
            p = photos[0]
            pid = p.get("id")
            url = p.get("url")
            if not pid or not url:
                continue
            entries.append({
                "taxon_id": taxon_id,
                "taxon_name": (obs.get("taxon") or {}).get("name") or "",
                "observation_id": obs.get("id"),
                "photo_id": pid,
                "url_large": _swap_size(url, "large"),
                "url_medium": _swap_size(url, "medium"),
                "url_small": _swap_size(url, "small"),
                "license": p.get("license_code") or "",
                "attribution": (p.get("attribution") or "")[:120],
            })
            if len(entries) >= target:
                break
        page += 1
        time.sleep(0.3)  # 礼貌限速
    print(f"[{label}] 元数据拉取完成：{len(entries)}/{target}")
    return entries


def download_one(entry, dest: Path) -> dict:
    """下载单张图，按 large -> medium -> small 回退。返回结果状态。"""
    if dest.exists() and dest.stat().st_size > 0:
        return {"status": "exists"}
    for url_key in ("url_large", "url_medium", "url_small"):
        try:
            r = _session().get(entry[url_key], timeout=60)
            if r.status_code == 200 and len(r.content) > 0:
                dest.write_bytes(r.content)
                return {"status": "ok"}
        except Exception:
            continue
    return {"status": "fail"}


def download_all(entries: list, out_dir: Path, workers: int):
    """并发下载，返回 (成功, 已存在, 失败) 统计。"""
    out_dir.mkdir(parents=True, exist_ok=True)
    counter = {"ok": 0, "exists": 0, "fail": 0}
    lock = threading.Lock()
    done = 0
    total = len(entries)

    def _task(e):
        dest = out_dir / f"{e['photo_id']}.jpg"
        res = download_one(e, dest)
        return e, res, dest

    with ThreadPoolExecutor(max_workers=workers) as ex:
        futs = [ex.submit(_task, e) for e in entries]
        for fut in as_completed(futs):
            e, res, dest = fut.result()
            with lock:
                counter[res["status"]] += 1
                done += 1
                if done % 100 == 0 or done == total:
                    print(f"  下载进度 {done}/{total}（ok={counter['ok']} "
                          f"exists={counter['exists']} fail={counter['fail']}）", flush=True)
    return counter


def main():
    ap = argparse.ArgumentParser(description="从 iNaturalist 拉取检测 v2 训练数据")
    ap.add_argument("--out", default="E:/bird_det_v2", help="输出根目录")
    ap.add_argument("--birds", type=int, default=3000, help="鸟图拉取数量")
    ap.add_argument("--negatives", type=int, default=1000, help="负样本拉取数量")
    ap.add_argument("--workers", type=int, default=4, help="下载并发线程数")
    args = ap.parse_args()

    root = Path(args.out)
    birds_dir = root / "raw_birds"
    neg_dir = root / "negatives"
    root.mkdir(parents=True, exist_ok=True)

    print(f"输出目录：{root}")
    print(f"计划：鸟图 {args.birds} 张 → {birds_dir}；负样本 {args.negatives} 张 → {neg_dir}\n")

    # 1) 拉元数据
    print("== 拉取鸟图元数据 ==")
    bird_entries = fetch_observations(AVES_TAXON_ID, args.birds, "鸟图")
    print("== 拉取负样本元数据 ==")
    neg_entries = []
    for tid, cnt, name in NEGATIVE_TAXA:
        neg_entries += fetch_observations(tid, cnt, name)
    neg_entries = neg_entries[: args.negatives]

    # 2) 下载
    print("\n== 下载鸟图 ==")
    bc = download_all(bird_entries, birds_dir, args.workers)
    print(f"鸟图完成：{bc}")
    print("\n== 下载负样本 ==")
    nc = download_all(neg_entries, neg_dir, args.workers)
    print(f"负样本完成：{nc}")

    # 3) 写 manifest.csv
    manifest_path = root / "manifest.csv"
    with open(manifest_path, "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(["split", "filename", "taxon_id", "taxon_name",
                    "observation_id", "photo_id", "license", "attribution"])
        for e in bird_entries:
            w.writerow(["raw_birds", f"{e['photo_id']}.jpg", e["taxon_id"],
                        e["taxon_name"], e["observation_id"], e["photo_id"],
                        e["license"], e["attribution"]])
        for e in neg_entries:
            w.writerow(["negatives", f"{e['photo_id']}.jpg", e["taxon_id"],
                        e["taxon_name"], e["observation_id"], e["photo_id"],
                        e["license"], e["attribution"]])
    print(f"\nmanifest 已写入：{manifest_path}")

    print("\n全部完成。下一步：运行 filter_big_scene.py 过滤出大场景含鸟图。")


if __name__ == "__main__":
    main()

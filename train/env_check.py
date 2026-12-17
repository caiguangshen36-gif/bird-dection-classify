# -*- coding: utf-8 -*-
"""
训练环境自检工具（被 train_classify.py / auto_label.py 等脚本导入使用）。

检查 PyTorch / CUDA / ultralytics 是否就绪；缺什么就在控制台打印对应的安装命令。

注意：本模块不负责设置控制台编码（由调用方脚本负责），
以免和调用方自己的 stdout 包装冲突。
"""
import shutil
import subprocess

# 默认安装 CUDA 版 PyTorch 的命令（Windows / Linux 通用）
CUDA_INSTALL_CMD = "pip install torch torchvision --index-url https://download.pytorch.org/whl/cu124"


def _nvidia_gpus():
    """用 nvidia-smi 检测显卡，返回显卡名列表；无显卡/未装驱动返回 []。"""
    if not shutil.which("nvidia-smi"):
        return []
    try:
        out = subprocess.run(
            ["nvidia-smi", "--query-gpu=name,memory.total", "--format=csv,noheader"],
            capture_output=True, text=True, timeout=10,
        )
        if out.returncode == 0:
            return [ln.strip() for ln in out.stdout.strip().splitlines() if ln.strip()]
    except Exception:
        pass
    return []


def _torch():
    """返回 (torch_module, ok)。"""
    try:
        import torch
        return torch, True
    except ImportError:
        return None, False


def print_cuda_help():
    """打印「CUDA 不可用」时的安装 / 替代方案说明。"""
    gpus = _nvidia_gpus()
    print("=" * 62)
    if gpus:
        print("检测到 NVIDIA 显卡，但 PyTorch 是 CPU 版或 CUDA 不可用。")
        print("安装 CUDA 版 PyTorch 即可启用 GPU 加速：\n")
        print(f"    {CUDA_INSTALL_CMD}\n")
        print("装完后用下面命令验证（应输出 True 和显卡名）：")
        print('    python -c "import torch; print(torch.cuda.is_available(), torch.cuda.get_device_name(0))"')
    else:
        print("未检测到 NVIDIA 显卡，这台机器无法用 GPU 训练。")
        print("可选方案：")
        print("  1) 直接用 CPU 训练（慢，适合小模型 + 少量数据）")
        print("  2) 用 Google Colab 免费 GPU：https://colab.research.google.com")
    print("=" * 62)


def check_env(require_cuda=True):
    """自检环境，返回 (device, cuda_ok)。

    device: '0' 表示用 GPU，'cpu' 表示用 CPU。
    require_cuda=True 时，CUDA 不可用会额外打印安装说明。
    """
    print("=" * 62)
    print("环境自检")
    print("=" * 62)

    torch, torch_ok = _torch()
    print(f"[{'OK' if torch_ok else '缺失'}] PyTorch", end="")
    if torch_ok:
        print(f" {torch.__version__}", end="")
    print()

    try:
        import ultralytics
        print(f"[OK] ultralytics {ultralytics.__version__}")
    except ImportError:
        print("[缺失] ultralytics（请运行 pip install ultralytics）")

    gpus = _nvidia_gpus()
    if gpus:
        print("[OK] 检测到 NVIDIA 显卡：")
        for g in gpus:
            print(f"       {g}")
    else:
        print("[提示] 未检测到 NVIDIA 显卡（可能无独显 / 驱动未装 / nvidia-smi 不在 PATH）")

    cuda_ok = bool(torch_ok and torch.cuda.is_available())
    if cuda_ok:
        print(f"[OK] CUDA 可用：{torch.cuda.get_device_name(0)}")
        print("=" * 62)
        return "0", True

    print("[警告] CUDA 不可用（当前只能走 CPU）")
    print("=" * 62)
    if require_cuda:
        print_cuda_help()
    return "cpu", False


if __name__ == "__main__":
    # 也可以直接运行：python env_check.py
    check_env(require_cuda=True)

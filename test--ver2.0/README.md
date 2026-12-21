# test--ver2.0 —— 第二轮测试（恶意竞对审计）

相对 `../test--ver1.0/`（接口健壮性 + UI 细节），本轮聚焦三个此前未深挖的方向：

1. **AI 模型/推理层**：真实加载两个 ONNX 离线推理，核对输出格式（sigmoid/softmax）、坐标合法性、输入防护。
2. **后端深层逻辑**：事务边界、状态机、文件与 DB 一致性、危险接口、安全配置 profile 缺口。
3. **安全专项**：用默认密钥伪造 JWT 验证越权。

## 产物

| 文件 | 说明 |
|---|---|
| `鸟类检测识别平台测试优化报告-ver2.0.md` | 主报告（含 🔴 SEC-01 高危安全漏洞与全部实测证据） |
| `qa-tools/ai_batch_test.py` | 批量离线推理脚本（257 张真实鸟图统计坐标/耗时） |
| `testdata/` | 构造素材：解压炸弹 bomb_6000.png、>10MB big_15mb.png、test.gif、test.webp |

## 一句话结论

主链路与 AI 推理核心正确；最严重的问题是 **默认 JWT 密钥可伪造 admin Token 完全接管系统**（当前运行的后端正用默认密钥），其次是 **AI 服务 `/predict` 无大小/类型/维度三重限制 + 解压炸弹可打穿后端 10MB 限制**。

## 复现关键命令

```bash
# 批量 AI 推理（需 ai-service 依赖：onnxruntime/numpy/cv2/PIL）
python test--ver2.0/qa-tools/ai_batch_test.py "D:/test_data/公园拍摄素材集/1215-128G/photos/*.JPG"

# AI 直连无限制验证（对比后端）
curl -X POST http://localhost:8000/predict -F "file=@test--ver2.0/testdata/big_15mb.png"   # 200
curl -X POST http://localhost:8080/api/recognitions -H "Authorization: Bearer <admin-token>" \
     -F "file=@test--ver2.0/testdata/big_15mb.png"                                            # 413
```

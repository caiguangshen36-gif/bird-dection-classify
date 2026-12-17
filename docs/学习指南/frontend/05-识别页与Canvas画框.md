# 05 · 识别页与 Canvas 画框（核心章）

> 对照阅读：`frontend/src/views/RecognizeView.vue`（193 行）、`frontend/src/utils/drawBoxes.js`（43 行）、
> `frontend/src/utils/imageFile.js`（34 行）、`frontend/src/styles/base.css` 第 366-385 行。

这是前端的“心脏”页面，也是整个项目**前后端联动的完成态展示**：选图 → 校验 → 预览 → 上传识别 → 把后端返回的像素坐标画成框。本章建议一边开浏览器开发者工具一边读。

## 5.1 页面结构：两栏布局

`RecognizeView.vue` 模板分两栏（`.grid-2`）：

- **左栏“图片”**：文件选择框 → 开始识别按钮 → 预览区（`<img>` + `<canvas>` 叠放）→ 原图尺寸提示；
- **右栏“结果”**：识别中提示 → 元信息（文件/状态/耗时/模型）→ 检测结果表格 → 记录链接。

状态变量（第 87-97 行）各司其职：`file`（选中的文件）、`previewUrl`（本地预览的 object URL）、`imageSize`（原图像素尺寸）、`result`（识别结果）、`submitting`/`checking`（两个独立的忙碌状态）、`error`，以及一个不起眼但极其重要的 `requestSerial`（见 5.4）。

## 5.2 选图与三层客户端校验

`onFile`（第 99-116 行）→ `checkImage`（第 118-134 行）：

1. **`imageFileError`**（`utils/imageFile.js` 第 5-13 行）：文件非空、≤10MB、扩展名（`.jpe?g|png` 正则）+ MIME type 白名单。注意 `ALLOWED_TYPES` 里**故意包含空字符串**——某些浏览器对本地文件给不出 type，放行交给后续校验；
2. **`readImageSize`**（第 15-34 行）：`URL.createObjectURL(file)` 生成临时 URL → `new Image()` 加载 → `onload` 读 `naturalWidth/naturalHeight`（**真正的像素尺寸**，不是 CSS 显示尺寸）→ `onerror` 判为无效图片。加载失败 = 文件根本不是可解码的图片——这是前端能做的“内容级”校验（对应后端 StorageService 的魔数 + ImageIO 解码校验，两端各验一遍）；
3. 校验通过才把 `previewUrl = URL.createObjectURL(selected)` 赋给 `<img>` 做预览。

**object URL 的生命周期管理**是本页贯穿的纪律：每次换文件先 `revokePreview()`（第 173-176 行，`URL.revokeObjectURL` 释放内存），组件卸载时再 revoke 一次（`onBeforeUnmount` 第 178-181 行）。创建了不释放，浏览器内存会一直涨。

## 5.3 提交识别：submit 的六步

`submit`（第 136-158 行）：

```js
const currentFile = file.value
const serial = ++requestSerial
error.value = ''
result.value = null
paint()                          // 清掉旧框
submitting.value = true
try {
  const body = await recognize(currentFile)      // ← 最长 120s 的请求
  if (serial !== requestSerial || file.value !== currentFile) return   // ★ 竞态检查
  const data = body.data || {}
  result.value = { ...data, detections: data.detections || [] }
  paint()                                        // 画新框
} catch (exception) {
  if (serial !== requestSerial) return           // ★ 竞态检查
  result.value = null
  error.value = exception.message
  paint()
} finally {
  if (serial === requestSerial) submitting.value = false   // ★ 只有最新请求能解除禁用
}
```

值得注意：识别请求的时间上限是 120 秒（第 4 章讲过），期间用户**可以**选另一张图。因此响应回来时必须确认“这个结果还是不是用户当前关心的那张图”——这就是 5.4 的竞态问题。

## 5.4 requestSerial：前端防竞态的经典模式

`let requestSerial = 0`（第 97 行）是一个**单调递增的请求序号**。规则：

1. **每次操作 +1**：换文件（第 101 行）、提交（第 138 行）、卸载（第 179 行）都 `++requestSerial`；
2. **异步回调前记录当时的序号**（`const serial = requestSerial`）；
3. **回调回来后比对**：`if (serial !== requestSerial) return`——期间有更新的操作，旧结果作废；
4. **finally 里也比对**：只有“仍是当前请求”才能把 `submitting/checking` 复位，避免旧请求把新请求的按钮状态改坏。

没有这个保护会怎样？用户选图 A → 提交（慢）→ 换图 B → A 的结果回来了 → 页面显示的是 B 的预览却画着 A 的框，按钮状态还可能被错误解锁。这是所有异步 UI 的经典 bug，`serial` 是零依赖的通用解法（React 里对应 useRef 计数器/AbortController）。

## 5.5 画框：drawBoxes 的像素级细节

`utils/drawBoxes.js` 是画框的纯函数。先看它被谁调用：`paint()`（RecognizeView 第 164-166 行）把 `<canvas>`、`<img>`、检测框数组交给它；`RecordDetailView` 复用同一个函数（第 108-110 行）——**识别页和详情页画框逻辑零重复**，这就是 utils 层存在的意义。

### 5.5.1 坐标系：以原图像素为基准

```js
const width = image.naturalWidth || image.width     // 原图真实像素宽
canvas.width = width; canvas.height = height        // canvas 内部分辨率 = 原图像素
```

后端返回的 `x1,y1,x2,y2` 是**原图像素坐标**（AI 服务按原图算的）。所以 canvas 的内部分辨率被设成原图像素，画的时候直接用原始坐标，**不用任何换算**。

那 canvas 怎么和屏幕上显示的 `<img>` 对齐？靠 CSS（`base.css` 第 366-385 行）：

```css
.frame { position: relative; display: inline-block; }
.frame img { max-width: 100%; height: auto; }   /* 图随容器缩放 */
.frame canvas {
  position: absolute; inset: 0;
  width: 100%; height: 100%;                    /* canvas 拉伸到与 img 同框 */
  pointer-events: none;                          /* 不挡鼠标 */
}
```

img 被 CSS 缩放显示，canvas 绝对定位铺满同一个容器、也被 CSS 拉伸到同一尺寸。**内部像素坐标（原图尺寸）经 CSS 等比缩放后，框和图像素级对齐**。这是“高分辨率画布 + CSS 缩放”的经典方案：画布逻辑永远用原图坐标系，显示缩放交给 CSS。`pointer-events: none` 保证 canvas 只是展示层，不拦截点击。

### 5.5.2 随图自适应的线宽与字号

```js
const lineWidth = Math.max(2, width / 480)        // 大图线粗、小图最细 2px
const fontSize = Math.max(14, Math.round(width / 52))
```

如果线宽写死 2px：1920px 的大图里框细如发丝；缩到 400px 显示时又太粗。按**原图宽度比例**计算，任何尺寸的图视觉一致。

### 5.5.3 每个框的画法（第 21-42 行）

1. **数据防御**：`Number(item.x1)` 转换后检查 `Number.isFinite`、宽高为正，不合格直接跳过——后端契约再稳也要防（对应后端 `toEntity` 的 nonNull 防御，两端对称）；
2. **画矩形**：`strokeRect(x, y, boxWidth, boxHeight)`；
3. **标签**：`序号 鸟种名 置信度`，如 `1 白鹭 91%`（置信度 `Math.round(percent * 100)`——注意后端存的是 0.91 小数）；`measureText` 量出文字宽度来画背景矩形；
4. **标签翻转**：`const labelY = y - labelHeight >= 0 ? y - labelHeight : y`——标签默认放框上方，但框贴着图片顶边时放不下，就翻到框**内部**顶部。一个 if 解决贴边场景，画框类功能里很常见；
5. 配色来自品牌变量：框色 `#2f4a38`（苔藓绿，与 base.css 的 `--moss` 一致）、标签底色 `#f7f4ea`（米白）。

## 5.6 识别完成的闭环：结果表 + 记录链接

右栏结果区（模板第 34-73 行）：

- 元信息直接用 `formatDuration/statusLabel` 等工具格式化；
- `result.detections.length === 0` 显示“这张图片里没有检测到鸟”（后端 SUCCESS 且空数组的合法情况）；
- 表格行 `:key="item.id || `${item.classId}-${item.x1}-${index}`"`——识别结果刚返回时 `id` 可能有值（后端保存了检测框 id），没有就用组合键兜底；
- 底部 `已保存为记录 #12` 链到 `/records/12`，用户顺势进入详情页——**主流程闭环：识别 → 看结果 → 查记录**。

## 5.7 一张图看懂识别页数据流

```mermaid
sequenceDiagram
    participant U as 用户
    participant V as RecognizeView
    participant UF as imageFile.js
    participant API as api/recognition.js
    participant B as 后端
    participant DB as drawBoxes.js

    U->>V: 选择文件
    V->>UF: imageFileError(file)（大小/扩展名/type）
    V->>UF: readImageSize(file)（Image 解码读像素）
    UF-->>V: {width, height}
    V->>V: previewUrl = createObjectURL(file)，<img> 显示
    U->>V: 点击“开始识别”
    V->>API: recognize(file)（FormData, timeout 120s）
    API->>B: POST /api/recognitions
    B-->>API: ApiResponse{data: RecognitionView}
    API-->>V: body
    V->>V: result = body.data；serial 校验通过
    V->>DB: drawDetections(canvas, img, detections)
    DB->>DB: canvas 分辨率=原图像素，按坐标画框+标签
    V-->>U: 预览图叠加检测框 + 结果表格
```

## 本章小结

- 选图三层校验：大小/扩展名/type → Image 解码读真实像素（object URL 用完必须 revoke）。
- 提交流程六步，`requestSerial` 是防“旧响应覆盖新状态”的经典竞态守卫。
- 画框坐标系：canvas 内部分辨率 = 原图像素，显示缩放交给 CSS（绝对定位 + 100% 拉伸 + pointer-events:none）。
- 线宽字号随图尺寸比例缩放；标签贴边自动翻转到框内；画前对坐标做有限性防御。
- 识别 → 结果表 → 记录详情链接，构成完整主流程闭环。

**下一章**：[06-记录列表与详情](06-记录列表与详情.md) —— 历史记录怎么分页、详情页怎么应对路由参数变化和图片加载失败？

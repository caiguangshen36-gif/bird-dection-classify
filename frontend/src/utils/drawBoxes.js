import { formatConfidence } from './format'

const BOX_COLOR = '#0f6b57'
const LABEL_FILL = '#ffffff'

export function drawDetections(canvas, image, detections) {
  if (!canvas || !image) return
  const width = image.naturalWidth || image.width
  const height = image.naturalHeight || image.height
  if (!width || !height) return
  canvas.width = width
  canvas.height = height
  const context = canvas.getContext('2d')
  context.clearRect(0, 0, width, height)
  if (!detections?.length) return

  const lineWidth = Math.max(2, width / 480)
  const fontSize = Math.max(14, Math.round(width / 52))
  context.lineWidth = lineWidth
  context.font = `${fontSize}px "Microsoft YaHei", sans-serif`
  context.textBaseline = 'top'

  detections.forEach((item, index) => {
    const x = Number(item.x1)
    const y = Number(item.y1)
    const boxWidth = Number(item.x2) - x
    const boxHeight = Number(item.y2) - y
    if (![x, y, boxWidth, boxHeight].every(Number.isFinite) || boxWidth <= 0 || boxHeight <= 0) return

    context.strokeStyle = BOX_COLOR
    context.strokeRect(x, y, boxWidth, boxHeight)

    const detValue = item.detConf ?? item.confidence
    const percent = Number(detValue)
    const score = Number.isFinite(percent) ? ` 检测${formatConfidence(percent)}` : ''
    const label = `${index + 1} ${item.speciesName || '未知'}${score}`
    const padding = 4
    const textWidth = context.measureText(label).width
    const labelHeight = fontSize + padding * 2
    const labelY = y - labelHeight >= 0 ? y - labelHeight : y
    context.fillStyle = LABEL_FILL
    context.fillRect(x, labelY, textWidth + padding * 2, labelHeight)
    context.fillStyle = BOX_COLOR
    context.fillText(label, x + padding, labelY + padding)
  })
}

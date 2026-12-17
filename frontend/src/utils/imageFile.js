const MAX_BYTES = 10 * 1024 * 1024
const NAME_PATTERN = /\.(jpe?g|png)$/i
const ALLOWED_TYPES = new Set(['', 'image/jpeg', 'image/jpg', 'image/png', 'image/x-png'])

export function imageFileError(file) {
  if (!file || file.size === 0) return '请选择一张图片'
  if (file.size > MAX_BYTES) return '图片不能超过 10 MB'
  const type = (file.type || '').toLowerCase()
  if (!NAME_PATTERN.test(file.name || '') || !ALLOWED_TYPES.has(type)) {
    return '只支持 JPG、JPEG 和 PNG'
  }
  return ''
}

export function readImageSize(file) {
  return new Promise((resolve, reject) => {
    const url = URL.createObjectURL(file)
    const image = new Image()
    const finish = (error, size) => {
      URL.revokeObjectURL(url)
      if (error) reject(error)
      else resolve(size)
    }
    image.onload = () => {
      if (!image.naturalWidth || !image.naturalHeight) {
        finish(new Error('上传文件不是有效图片'))
        return
      }
      finish(null, { width: image.naturalWidth, height: image.naturalHeight })
    }
    image.onerror = () => finish(new Error('上传文件不是有效图片'))
    image.src = url
  })
}

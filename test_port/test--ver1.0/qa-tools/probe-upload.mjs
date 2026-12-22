// 复现上传，打印识别响应 detections 原始 JSON
import fs from 'node:fs'
const file = 'D:/test_data/公园拍摄素材集/1215-128G/photos/IMG_20261215064928_002.JPG'
async function main() {
  const login = await fetch('http://localhost:8080/api/auth/login', {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: 'admin', password: 'admin12345' }),
  }).then((r) => r.json())
  const token = login.data.token
  const buf = fs.readFileSync(file)
  const form = new FormData()
  form.append('file', new Blob([buf], { type: 'image/jpeg' }), 'IMG_002.JPG')
  const res = await fetch('http://localhost:8080/api/recognitions', {
    method: 'POST', headers: { Authorization: `Bearer ${token}` }, body: form,
  })
  const json = await res.json()
  console.log('status:', res.status, 'success:', json.success)
  console.log('data.id:', json.data?.id)
  console.log('detections RAW:', JSON.stringify(json.data?.detections, null, 2))
  const d0 = json.data?.detections?.[0]
  console.log('keys of detections[0]:', d0 ? Object.keys(d0) : 'none')
}
main().catch((e) => { console.error(e); process.exit(1) })

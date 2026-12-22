# ver3.0 接口实测脚本（PowerShell）
$ErrorActionPreference = 'Continue'
$outDir = 'D:\test_data\code\web-platform\test--ver3.0\qa-tools'
New-Item -ItemType Directory -Force -Path $outDir | Out-Null
$results = New-Object System.Collections.Generic.List[object]

function Add-Result($id, $name, $ok, $detail) {
  $results.Add([pscustomobject]@{ id = $id; name = $name; ok = [bool]$ok; detail = "$detail" })
  $flag = if ($ok) { 'PASS' } else { 'FAIL' }
  Write-Host ("[{0}] {1} {2} :: {3}" -f $flag, $id, $name, $detail)
}

function Invoke-Json {
  param($Method, $Url, $Headers = @{}, $Body = $null, $ContentType = 'application/json')
  try {
    $params = @{
      Uri = $Url
      Method = $Method
      Headers = $Headers
      TimeoutSec = 90
      UseBasicParsing = $true
    }
    if ($null -ne $Body) {
      $params.Body = $Body
      $params.ContentType = $ContentType
    }
    $resp = Invoke-WebRequest @params
    return @{ status = [int]$resp.StatusCode; body = $resp.Content; headers = $resp.Headers }
  } catch {
    $r = $_.Exception.Response
    if ($r) {
      $reader = New-Object System.IO.StreamReader($r.GetResponseStream())
      $text = $reader.ReadToEnd()
      return @{ status = [int]$r.StatusCode; body = $text; headers = $r.Headers }
    }
    return @{ status = 0; body = $_.Exception.Message; headers = $null }
  }
}

function Login($user, $pass) {
  $payload = (@{ username = $user; password = $pass } | ConvertTo-Json -Compress)
  return Invoke-Json POST 'http://localhost:8080/api/auth/login' @{} $payload
}

# --- health ---
$h1 = Invoke-Json GET 'http://localhost:8080/api/health'
Add-Result 'ENV-01' 'backend health' ($h1.status -eq 200) $h1.body
$h2 = Invoke-Json GET 'http://localhost:8000/health'
Add-Result 'ENV-02' 'ai health' ($h2.status -eq 200) $h2.body
$h3 = Invoke-Json GET 'http://localhost:8000/models'
Add-Result 'ENV-03' 'ai /models unauthenticated' ($h3.status -eq 200) $h3.body

# --- admin login ---
$login = Login 'admin' 'admin12345'
$loginObj = $null
try { $loginObj = $login.body | ConvertFrom-Json } catch {}
$adminToken = $loginObj.data.token
Add-Result 'AUTH-01' 'admin login' ($login.status -eq 200 -and $adminToken) ("status=$($login.status)")
$adminH = @{ Authorization = "Bearer $adminToken" }

# --- models ---
$models = Invoke-Json GET 'http://localhost:8080/api/admin/models' $adminH
Add-Result 'MOD-01' 'admin list models' ($models.status -eq 200) $models.body
$modelsObj = $null
try { $modelsObj = $models.body | ConvertFrom-Json } catch {}
$originalKey = $modelsObj.data.currentKey

$unauthModels = Invoke-Json GET 'http://localhost:8080/api/admin/models'
Add-Result 'MOD-02' 'unauth cannot list models' ($unauthModels.status -eq 401) ("status=$($unauthModels.status) $($unauthModels.body)")

$badKey = Invoke-Json POST 'http://localhost:8080/api/admin/models/nope/activate' $adminH
Add-Result 'MOD-03' 'unknown model key rejected' ($badKey.status -eq 400) ("status=$($badKey.status) $($badKey.body)")

# --- register a normal user ---
$suffix = Get-Random -Maximum 999999
$userName = "v3user_$suffix"
$regBody = (@{ username = $userName; password = 'password12'; nickname = 'v3' } | ConvertTo-Json -Compress)
$reg = Invoke-Json POST 'http://localhost:8080/api/auth/register' @{} $regBody
$regObj = $null
try { $regObj = $reg.body | ConvertFrom-Json } catch {}
$userToken = $regObj.data.token
Add-Result 'AUTH-02' 'register normal user' ($reg.status -eq 200 -and $userToken) ("user=$userName status=$($reg.status)")
$userH = @{ Authorization = "Bearer $userToken" }

$userModels = Invoke-Json GET 'http://localhost:8080/api/admin/models' $userH
Add-Result 'MOD-04' 'user cannot list models' ($userModels.status -eq 403) ("status=$($userModels.status) $($userModels.body)")
$userSwitch = Invoke-Json POST 'http://localhost:8080/api/admin/models/v2/activate' $userH
Add-Result 'MOD-05' 'user cannot switch models' ($userSwitch.status -eq 403) ("status=$($userSwitch.status) $($userSwitch.body)")

# --- recognize with test.png as v1 then v2 ---
function Recognize($token, $filePath) {
  $curl = Get-Command curl.exe -ErrorAction SilentlyContinue
  if (-not $curl) { return @{ status = 0; body = 'no curl' } }
  $tmp = Join-Path $env:TEMP ("recog-" + [guid]::NewGuid().ToString() + ".json")
  $code = & curl.exe -s -o $tmp -w "%{http_code}" -X POST "http://localhost:8080/api/recognitions" -H "Authorization: Bearer $token" -F "file=@$filePath"
  $body = Get-Content $tmp -Raw -ErrorAction SilentlyContinue
  Remove-Item $tmp -ErrorAction SilentlyContinue
  return @{ status = [int]$code; body = $body }
}

$img = 'D:\test_data\code\web-platform\test--ver1.0\qa-tools\testdata\test.png'
$rec1 = Recognize $adminToken $img
$rec1Obj = $null
try { $rec1Obj = $rec1.body | ConvertFrom-Json } catch {}
Add-Result 'REC-01' 'recognize current model' ($rec1.status -eq 200) ("status=$($rec1.status) model=$($rec1Obj.data.modelVersion) dets=$($rec1Obj.data.detections.Count) id=$($rec1Obj.data.id)")

# switch to v2
$sw = Invoke-Json POST 'http://localhost:8080/api/admin/models/v2/activate' $adminH
Add-Result 'MOD-06' 'admin switch to v2' ($sw.status -eq 200) $sw.body
$rec2 = Recognize $adminToken $img
$rec2Obj = $null
try { $rec2Obj = $rec2.body | ConvertFrom-Json } catch {}
Add-Result 'REC-02' 'recognize after switch uses v2' ($rec2.status -eq 200 -and $rec2Obj.data.modelVersion -eq 'self-trained-v2') ("status=$($rec2.status) model=$($rec2Obj.data.modelVersion) dets=$($rec2Obj.data.detections.Count)")

# restore original
$restoreKey = if ($originalKey) { $originalKey } else { 'v1' }
$rst = Invoke-Json POST "http://localhost:8080/api/admin/models/$restoreKey/activate" $adminH
Add-Result 'MOD-07' "restore model $restoreKey" ($rst.status -eq 200) $rst.body

# --- IDOR ---
if ($rec1Obj.data.id) {
  $idor = Invoke-Json GET "http://localhost:8080/api/recognitions/$($rec1Obj.data.id)" $userH
  Add-Result 'IDOR-01' 'user cannot read admin record' ($idor.status -eq 400) ("status=$($idor.status) $($idor.body)")
}

# --- PENDING filter ---
$pend = Invoke-Json GET 'http://localhost:8080/api/recognitions?status=PENDING&size=10' $adminH
$pendObj = $null
try { $pendObj = $pend.body | ConvertFrom-Json } catch {}
Add-Result 'STAT-01' 'PENDING filter empty' ($pend.status -eq 200) ("total=$($pendObj.data.totalElements)")

$stats = Invoke-Json GET 'http://localhost:8080/api/statistics' $adminH
Add-Result 'STAT-02' 'stats payload' ($stats.status -eq 200) $stats.body

# --- non multipart ---
$nm = Invoke-Json POST 'http://localhost:8080/api/recognitions' $adminH '{}'
Add-Result 'UPL-01' 'non-multipart upload is 400' ($nm.status -eq 400) ("status=$($nm.status) $($nm.body)")

# --- fake / gif disguised ---
$fake = Recognize $adminToken 'D:\test_data\code\web-platform\test--ver1.0\qa-tools\testdata\fake.jpg'
Add-Result 'UPL-02' 'fake jpg rejected' ($fake.status -eq 400) ("status=$($fake.status) $($fake.body)")
$gifd = Recognize $adminToken 'D:\test_data\code\web-platform\test--ver1.0\qa-tools\testdata\gif_disguised.jpg'
Add-Result 'UPL-03' 'gif disguised as jpg rejected' ($gifd.status -eq 400) ("status=$($gifd.status) $($gifd.body)")
$big = Recognize $adminToken 'D:\test_data\code\web-platform\test--ver1.0\qa-tools\testdata\big.jpg'
Add-Result 'UPL-04' ' >10MB rejected by backend' ($big.status -eq 413) ("status=$($big.status) $($big.body)")

# --- decompression bomb through backend ---
$bomb = Recognize $adminToken 'D:\test_data\code\web-platform\test--ver2.0\testdata\bomb_6000.png'
$bombObj = $null
try { $bombObj = $bomb.body | ConvertFrom-Json } catch {}
Add-Result 'UPL-05' '6000px bomb accepted by backend' ($bomb.status -eq 200) ("status=$($bomb.status) id=$($bombObj.data.id) dets=$($bombObj.data.detections.Count)")

# --- AI direct ---
function AiPredict($filePath, $cls) {
  $tmp = Join-Path $env:TEMP ("ai-" + [guid]::NewGuid().ToString() + ".json")
  $url = "http://localhost:8000/predict"
  if ($cls) { $url = "$url?clsModel=$cls" }
  $code = & curl.exe -s -o $tmp -w "%{http_code}" -X POST $url -F "file=@$filePath"
  $body = Get-Content $tmp -Raw -ErrorAction SilentlyContinue
  Remove-Item $tmp -ErrorAction SilentlyContinue
  return @{ status = [int]$code; body = $body }
}

$aiGif = AiPredict 'D:\test_data\code\web-platform\test--ver2.0\testdata\test.gif' $null
Add-Result 'AI-01' 'AI accepts GIF' ($aiGif.status -eq 200) ("status=$($aiGif.status)")
$aiWebp = AiPredict 'D:\test_data\code\web-platform\test--ver2.0\testdata\test.webp' $null
Add-Result 'AI-02' 'AI accepts WebP' ($aiWebp.status -eq 200) ("status=$($aiWebp.status)")
$aiBig = AiPredict 'D:\test_data\code\web-platform\test--ver2.0\testdata\big_15mb.png' $null
Add-Result 'AI-03' 'AI accepts >10MB' ($aiBig.status -eq 200) ("status=$($aiBig.status)")
$aiV2 = AiPredict $img 'v2'
$aiV2Obj = $null
try { $aiV2Obj = $aiV2.body | ConvertFrom-Json } catch {}
Add-Result 'AI-04' 'AI clsModel=v2' ($aiV2.status -eq 200 -and $aiV2Obj.modelVersion -eq 'self-trained-v2') ("status=$($aiV2.status) model=$($aiV2Obj.modelVersion)")
$aiBad = AiPredict $img 'v9'
Add-Result 'AI-05' 'AI unknown clsModel 400' ($aiBad.status -eq 400) ("status=$($aiBad.status) $($aiBad.body)")

# --- species wipe endpoint exists without confirm (DO NOT CALL SUCCESSFULLY) ---
# Probe with user token should 403; with no token 401. Do not invoke admin wipe.
$wipeUser = Invoke-Json DELETE 'http://localhost:8080/api/admin/species' $userH
Add-Result 'SPC-01' 'user cannot wipe catalog' ($wipeUser.status -eq 403) ("status=$($wipeUser.status)")
$wipeUnauth = Invoke-Json DELETE 'http://localhost:8080/api/admin/species'
Add-Result 'SPC-02' 'unauth cannot wipe catalog' ($wipeUnauth.status -eq 401) ("status=$($wipeUnauth.status)")

# --- default jwt secret still in source ---
$yml = Get-Content 'D:\test_data\code\web-platform\backend\src\main\resources\application.yml' -Raw
Add-Result 'SEC-01-SRC' 'default jwt secret still in application.yml' ($yml -match 'dev-only-change-this-jwt-secret-32-bytes') 'source check'

# --- consistency / species count ---
$cons = Invoke-Json GET 'http://localhost:8080/api/admin/species/consistency' $adminH
Add-Result 'SPC-03' 'species consistency' ($cons.status -eq 200) $cons.body
$sp = Invoke-Json GET 'http://localhost:8080/api/species?size=1'
$spObj = $null
try { $spObj = $sp.body | ConvertFrom-Json } catch {}
Add-Result 'SPC-04' 'public species list' ($sp.status -eq 200) ("total=$($spObj.data.totalElements)")

# --- forged token check without printing token ---
# Build HS256 JWT using the documented default secret from application.yml.
function B64Url([byte[]]$bytes) {
  [Convert]::ToBase64String($bytes).TrimEnd('=').Replace('+','-').Replace('/','_')
}
$secret = 'dev-only-change-this-jwt-secret-32-bytes'
$header = B64Url ([Text.Encoding]::UTF8.GetBytes('{"alg":"HS256","typ":"JWT"}'))
$now = [int][double]::Parse((Get-Date -UFormat %s))
$payloadJson = '{"sub":"admin","role":"ADMIN","ver":1,"exp":' + ($now + 3600) + '}'
$payload = B64Url ([Text.Encoding]::UTF8.GetBytes($payloadJson))
$hmac = New-Object System.Security.Cryptography.HMACSHA256
$hmac.Key = [Text.Encoding]::UTF8.GetBytes($secret)
$sig = B64Url ($hmac.ComputeHash([Text.Encoding]::UTF8.GetBytes("$header.$payload")))
$forged = "$header.$payload.$sig"
$forgeH = @{ Authorization = "Bearer $forged" }
$forge = Invoke-Json GET 'http://localhost:8080/api/admin/users?size=1' $forgeH
Add-Result 'SEC-01' 'forged admin token with default secret' ($forge.status -eq 200) ("status=$($forge.status)")

# cleanup recognition records created this round if ids known
foreach ($id in @($rec1Obj.data.id, $rec2Obj.data.id, $bombObj.data.id)) {
  if ($id) {
    $del = Invoke-Json DELETE "http://localhost:8080/api/admin/recognitions/$id" $adminH
    Add-Result "CLN-$id" "delete test record $id" ($del.status -eq 200) ("status=$($del.status)")
  }
}

$results | ConvertTo-Json -Depth 5 | Set-Content -Encoding UTF8 (Join-Path $outDir 'api-audit-results.json')
Write-Host "---- SUMMARY ----"
$results | Format-Table -AutoSize
Write-Host ("user leftover: $userName")

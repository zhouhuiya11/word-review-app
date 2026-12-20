# 将原始录屏剪辑并叠加“学号+姓名”水印，生成最终演示视频
param(
    [Parameter(Mandatory = $true)][string]$StudentId,
    [Parameter(Mandatory = $true)][string]$Name
)
$ErrorActionPreference = 'Stop'
$ffmpeg = "C:\Users\ASUS\AppData\Local\Doubao\User Data\sandbox_runtime\bases\443d029cf52a32ab98529bf54f395ce1\python\Lib\site-packages\imageio_ffmpeg\binaries\ffmpeg-win-x86_64-v9.0.2.exe"
$root = "D:\360Downloads\MyApplication20\docs"
$raw = Join-Path $root "demo_raw.mp4"
$tmpMp4 = Join-Path $root "demo_final_tmp.mp4"
$final = Join-Path $root "单词记忆App演示录屏.mp4"
$wmTxt = Join-Path $root "tmp_frames\wm.txt"

$wm = "学号：$StudentId   姓名：$Name"
[System.IO.File]::WriteAllText($wmTxt, $wm, (New-Object System.Text.UTF8Encoding($false)))
Copy-Item $wmTxt (Join-Path $root "wm.txt") -Force

# 剪辑说明：原录屏约 224s；0~58.5s 为首页→新增(校验/保存)→词库筛选→详情→朗读→点击在线预览；
# 58.5~73.5s 为等待在线释义返回的无变化画面（当时网络未返回，剪掉）；73.5s 起接“返回→复习→测试(8题)→结果→权限→桌面小组件→跳转复习”
$font = 'C\:/Windows/Fonts/msyh.ttc'
$txt = 'D\:/360Downloads/MyApplication20/docs/wm.txt'
$fc = "[0:v]trim=0:58.5,setpts=PTS-STARTPTS,format=yuv420p[a];" +
      "[0:v]trim=73.5,setpts=PTS-STARTPTS,format=yuv420p[b];" +
      "[a][b]concat=n=2:v=1:a=0,fps=25,drawtext=fontfile='$font':textfile='$txt':fontcolor=white@0.92:fontsize=28:box=1:boxcolor=black@0.45:boxborderw=10:x=w-tw-24:y=h-118[v]"
$fcFile = Join-Path $root "tmp_frames\fc.txt"
[System.IO.File]::WriteAllText($fcFile, $fc, (New-Object System.Text.UTF8Encoding($false)))

& $ffmpeg -hide_banner -loglevel warning -y -i $raw -/filter_complex "D:/360Downloads/MyApplication20/docs/tmp_frames/fc.txt" -map "[v]" -an -c:v libx264 -preset medium -crf 23 -pix_fmt yuv420p -movflags +faststart $tmpMp4
if ($LASTEXITCODE -ne 0) { throw "ffmpeg failed: $LASTEXITCODE" }
Move-Item -Force $tmpMp4 $final
& $ffmpeg -hide_banner -i $final 2>&1 | Select-String "Duration|Stream #0:0"
Get-Item $final | Select-Object Name, Length
"watermark: $wm"
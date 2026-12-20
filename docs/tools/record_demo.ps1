# 自动驱动模拟器完成演示流程并录屏（720x1600，模拟器需使用 host GPU 运行）
param([int]$TimeLimit = 200)
$ErrorActionPreference = 'Continue'
$adb = "C:\Users\ASUS\AppData\Local\Android\Sdk\platform-tools\adb.exe"
$script:sw = [System.Diagnostics.Stopwatch]::StartNew()
$script:logLines = [System.Collections.Generic.List[string]]::new()
function Log($m) { $script:logLines.Add(("{0,6:N1}s  {1}" -f $script:sw.Elapsed.TotalSeconds, $m)) }
function S($sec) { Start-Sleep -Milliseconds ([int]($sec * 1000)) }
function Tap($x, $y) { & $adb shell input tap $x $y | Out-Null }
function Top { (((& $adb shell dumpsys activity activities | Select-String "topResumedActivity" | Select-Object -First 1) -join "") -replace '.*myapplication20/\.', '') -replace ' .*$', '' }
function WaitTop($pat, $max = 10) {
    $w = [System.Diagnostics.Stopwatch]::StartNew()
    do { Start-Sleep -Milliseconds 350; $t = Top } while ($t -notmatch $pat -and $w.Elapsed.TotalSeconds -lt $max)
    return $t
}
function Get-Nodes {
    & $adb shell uiautomator dump /sdcard/ui.xml | Out-Null
    $raw = (& $adb shell cat /sdcard/ui.xml) -join "`n"
    $list = @()
    foreach ($m in [regex]::Matches($raw, '<node[^>]*>')) {
        $n = $m.Value
        $h = @{ text = ''; id = ''; cls = ''; x = 0; y = 0 }
        if ($n -match 'text="([^"]*)"') { $h.text = $Matches[1] }
        if ($n -match 'resource-id="([^"]*)"') { $h.id = $Matches[1] }
        if ($n -match 'class="([^"]*)"') { $h.cls = $Matches[1] }
        if ($n -match 'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"') {
            $h.x = [int](([int]$Matches[1] + [int]$Matches[3]) / 2)
            $h.y = [int](([int]$Matches[2] + [int]$Matches[4]) / 2)
        }
        $list += [pscustomobject]$h
    }
    return $list
}
function TapEl([scriptblock]$pred, $what) {
    $ns = @(Get-Nodes)
    $n = $ns | Where-Object $pred | Select-Object -First 1
    if ($n) { Log "tap [$what] at $($n.x),$($n.y) (text='$($n.text)')"; Tap $n.x $n.y; return $true }
    Log ("NOT FOUND [$what]; texts: " + ((($ns | Where-Object { $_.text -or $_.id }) | ForEach-Object { "$($_.text)#$($_.id)" }) -join ' | '))
    return $false
}
function HasIme { ((& $adb shell dumpsys input_method | Select-String "mInputShown=true") -join "") -ne "" }
function GoHome {
    for ($k = 0; $k -lt 5; $k++) {
        if ((Top) -match 'MainActivity') { return }
        & $adb shell input keyevent 4 | Out-Null
        Start-Sleep -Milliseconds 400
        WaitTop 'MainActivity|WordList|WordDetail|Review|Quiz' 2 | Out-Null
        Start-Sleep -Milliseconds 400
    }
}

# ---------- 准备：清数据并启动 ----------
& $adb shell pm clear com.example.myapplication20 | Out-Null
& $adb shell am start -n com.example.myapplication20/.ui.MainActivity | Out-Null
S 4
& $adb shell rm -f /sdcard/demo_raw.mp4 | Out-Null

# ---------- 开始录屏（后台任务） ----------
$job = Start-Job -ScriptBlock {
    param($a, $tl)
    & $a shell screenrecord --size 720x1600 --bit-rate 2500000 --time-limit $tl /sdcard/demo_raw.mp4
} -ArgumentList $adb, $TimeLimit
$script:sw.Restart()
S 3.0
Log ("record started, top=" + (Top))

# ---------- 1 首页 ----------
S 2.5
& $adb shell input swipe 540 1700 540 1050 600 | Out-Null; S 2.2
& $adb shell input swipe 540 1050 540 1700 600 | Out-Null; S 1.8

# ---------- 2 新增：先空表单点保存 ----------
Tap 540 930; S 0.4
$t = WaitTop 'WordEdit'; Log "after tap 新增单词 top=$t"
S 2.2
if (TapEl { $_.text -eq '保存' } '保存(空表单)') { S 1.2 }
$t = WaitTop 'WordEdit' 2; Log "after empty save top=$t"
S 2.2

# ---------- 3 填写表单 ----------
$ns = @(Get-Nodes)
$ets = @($ns | Where-Object { $_.cls -eq 'android.widget.EditText' })
Log "EditText count=$($ets.Count)"
Tap $ets[0].x $ets[0].y; S 1.2
& $adb shell input text "serendipity" | Out-Null; S 1.5
$ns = @(Get-Nodes)
$ets = @($ns | Where-Object { $_.cls -eq 'android.widget.EditText' })
Tap $ets[1].x $ets[1].y; S 1.2
& $adb shell input text "n.%slucky%sdiscovery" | Out-Null; S 2.0
Log ("ime shown=" + (HasIme))
if (HasIme) { & $adb shell input keyevent 4 | Out-Null; S 1.8 }
Log ("ime shown after back=" + (HasIme) + " top=" + (Top))
if ((Top) -match 'WordEdit') {
    if (TapEl { $_.text -eq '保存' } '保存') { S 0.3 }
    $t = WaitTop 'MainActivity' 6; Log "after save top=$t"
}
S 2.2

# ---------- 4 词库管理 ----------
Tap 340 784; S 0.3
$t = WaitTop 'WordList'; Log "top=$t"
S 2.5
Tap 293 319; S 2.5      # 待复习筛选
Tap 109 319; S 1.8      # 全部
Tap 540 564; S 0.3      # 第一项
$t = WaitTop 'WordDetail'; Log "top=$t"
S 2.5

# ---------- 5 详情：朗读 + 在线预览 ----------
if (TapEl { $_.text -match '朗读|发音' } '朗读发音') { S 2.2 }
if (TapEl { $_.text -match '在线预览' } '在线预览') {
    $w = [System.Diagnostics.Stopwatch]::StartNew(); $ok = $false
    do {
        Start-Sleep -Milliseconds 800
        $ns = @(Get-Nodes)
        if (@($ns | Where-Object { $_.text -match '音标' }).Count -gt 0) { $ok = $true }
    } while (-not $ok -and $w.Elapsed.TotalSeconds -lt 16)
    Log ("online preview shown=$ok after $([math]::Round($w.Elapsed.TotalSeconds,1))s")
    S 3.0
}
if (TapEl { $_.text -match '返回' } '返回') { S 0.3; $t = WaitTop 'WordList' 4; Log "after 返回 top=$t" }
GoHome; Log ("back home top=" + (Top))
S 2.8

# ---------- 6 复习 ----------
Tap 540 634; S 0.3
$t = WaitTop 'Review'; Log "top=$t"
S 2.4
if (TapEl { $_.text -match '显示释义' } '显示释义') { S 2.4 }
if (TapEl { $_.text -match '^认识$' } '认识') { S 2.2 }
if (TapEl { $_.text -match '显示释义' } '显示释义2') { S 2.4 }
if (TapEl { $_.text -match '^模糊$' } '模糊') { S 2.2 }
if (TapEl { $_.text -match '返回|完成' } '返回') { S 1.8 }
GoHome; Log ("after review top=" + (Top))
S 2.2

# ---------- 7 测试模式（答 4 题） ----------
Tap 798 784; S 0.3
$t = WaitTop 'Quiz'; Log "top=$t"
S 2.2
for ($i = 1; $i -le 8; $i++) {
    if ((Top) -notmatch 'Quiz') { break }
    if (TapEl { $_.text -match '^[A-D][\.、 ]' -or $_.id -match 'option' } "选项$i") { S 2.2 }
    $ns = @(Get-Nodes)
    $next = $ns | Where-Object { $_.text -match '下一题' -and $_.cls -eq 'android.widget.Button' } | Select-Object -First 1
    if (-not $next) { $next = $ns | Where-Object { $_.text -match '^下一题' } | Select-Object -First 1 }
    if ($next) { Log "tap [$($next.text)] at $($next.x),$($next.y)"; Tap $next.x $next.y; S 2.0; continue }
    $res = $ns | Where-Object { $_.text -match '查看结果|查看答案|查看' -or $_.id -match 'result|finish' } | Select-Object -First 1
    if ($res) { Log "tap result [$($res.text)] at $($res.x),$($res.y)"; Tap $res.x $res.y; S 3.0; break }
    Log ("no next/result button; texts: " + ((($ns | Where-Object { $_.text }) | ForEach-Object { $_.text }) -join ' | '))
    break
}
if ((Top) -match 'Quiz') { S 4.0 }
GoHome; Log ("after quiz top=" + (Top))
S 2.0

# ---------- 8 通知权限 ----------
if (TapEl { $_.text -match '立即测试提醒' } '立即测试提醒') { S 4.0 }
if (-not (TapEl { $_.text -match "^Don.t allow" } '拒绝权限')) { TapEl { $_.text -match 'allow' -and $_.text -notmatch 'notifications' } '权限按钮(兜底)' | Out-Null }
S 4.0

# ---------- 9 桌面小组件 ----------
& $adb shell input keyevent 3 | Out-Null; S 5.0
$w = TapEl { $_.text -match '开始复习' } '小组件-开始复习'
if ($w) { S 0.4; $t = WaitTop 'Review' 6; Log "widget -> $t"; S 3.5; GoHome }
S 2.5
Log "flow done, top=$(Top)"
Wait-Job $job -Timeout ($TimeLimit + 40) | Out-Null
Receive-Job $job | Out-Null
Remove-Job $job -Force
Log "job finished"
& $adb shell ls -l /sdcard/demo_raw.mp4
$script:logLines | ForEach-Object { $_ }
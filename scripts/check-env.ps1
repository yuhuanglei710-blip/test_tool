# =====================================================================
# 环境自检脚本 (Windows / PowerShell)
# 用法: powershell -ExecutionPolicy Bypass -File scripts/check-env.ps1
# 检查中心后端 / 前端 / 本地代理所需环境，缺失项给出安装指引。
# 注意: 本文件需以 UTF-8 BOM 保存，否则 Windows PowerShell 5.1 会乱码。
# =====================================================================
$problems = @()

function Check($name, $cmd, $versionArg, $hint, [bool]$required) {
    $found = Get-Command $cmd -ErrorAction SilentlyContinue
    if ($found) {
        $ver = ""
        try { $ver = (& $cmd $versionArg 2>&1 | Select-Object -First 1) } catch { $ver = $found.Source }
        Write-Host ("[OK]   {0,-14} {1}" -f $name, ([string]$ver).Trim()) -ForegroundColor Green
    } else {
        if ($required) {
            Write-Host ("[FAIL] {0,-14} 未检测到。{1}" -f $name, $hint) -ForegroundColor Red
            $script:problems += $name
        } else {
            Write-Host ("[WARN] {0,-14} 未检测到。{1}" -f $name, $hint) -ForegroundColor Yellow
        }
    }
}

Write-Host "==== 测试工具平台 环境自检 ====" -ForegroundColor Cyan
Write-Host "-- 中心后端 / 必需 --"
Check "Java(JDK21+)" "java"  "-version"  "请安装 JDK 21+: https://adoptium.net/" $true
Check "Maven"        "mvn"   "-version"  "请安装 Maven 3.9+: https://maven.apache.org/download.cgi" $true
Check "MySQL"        "mysql" "--version" "请安装 MySQL 8.x: https://dev.mysql.com/downloads/" $true

Write-Host "-- 前端 / 必需 --"
Check "Node.js(18+)" "node" "-v" "请安装 Node.js 18+: https://nodejs.org/" $true
Check "npm"          "npm"  "-v" "随 Node.js 一起安装" $true

Write-Host "-- 本地代理(ADB功能) / 可选 --"
Check "adb"        "adb"        "version" "需要时安装 Android Platform Tools 并加入 PATH: https://developer.android.com/tools/releases/platform-tools" $false
# bundletool 由代理首次启动自动下载，无需预装
$btJar = Join-Path $PSScriptRoot "..\agent\tools\bundletool.jar"
if (Test-Path $btJar) {
    Write-Host ("[OK]   {0,-14} 已就绪 agent/tools/bundletool.jar" -f "bundletool") -ForegroundColor Green
} else {
    Write-Host ("[INFO] {0,-14} 未下载，代理首次启动会自动下载（需联网一次，约31MB）" -f "bundletool") -ForegroundColor Cyan
}

Write-Host ""
if ($problems.Count -eq 0) {
    Write-Host "全部必需环境就绪，可以启动。" -ForegroundColor Green
    exit 0
} else {
    Write-Host ("缺少必需环境: {0}。请按上方指引安装后重试。" -f ($problems -join ", ")) -ForegroundColor Red
    exit 1
}




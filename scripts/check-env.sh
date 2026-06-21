#!/usr/bin/env bash
# =====================================================================
# 环境自检脚本 (Linux / macOS)
# 用法: bash scripts/check-env.sh
# =====================================================================
problems=()

check() {
  local name="$1" cmd="$2" hint="$3" required="$4"
  if command -v "$cmd" >/dev/null 2>&1; then
    printf "[OK]   %-14s %s\n" "$name" "$($cmd --version 2>&1 | head -1)"
  else
    if [ "$required" = "1" ]; then
      printf "[FAIL] %-14s 未检测到。%s\n" "$name" "$hint"
      problems+=("$name")
    else
      printf "[WARN] %-14s 未检测到。%s\n" "$name" "$hint"
    fi
  fi
}

echo "==== 测试工具平台 环境自检 ===="
echo "-- 中心后端 / 必需 --"
check "Java(JDK21+)" java  "请安装 JDK 21+: https://adoptium.net/" 1
check "Maven"        mvn   "请安装 Maven 3.9+: https://maven.apache.org/" 1
check "MySQL"        mysql "请安装 MySQL 8.x: https://dev.mysql.com/downloads/" 1
echo "-- 前端 / 必需 --"
check "Node.js(18+)" node  "请安装 Node.js 18+: https://nodejs.org/" 1
check "npm"          npm   "随 Node.js 一起安装" 1
echo "-- 本地代理(ADB功能) / 可选 --"
check "adb"        adb        "需要时安装 Android Platform Tools 并加入 PATH" 0
# bundletool 由代理首次启动自动下载，无需预装
BT_JAR="$(dirname "$0")/../agent/tools/bundletool.jar"
if [ -f "$BT_JAR" ]; then
  printf "[OK]   %-14s 已就绪 agent/tools/bundletool.jar\n" "bundletool"
else
  printf "[INFO] %-14s 未下载，代理首次启动会自动下载（需联网一次，约31MB）\n" "bundletool"
fi

echo ""
if [ ${#problems[@]} -eq 0 ]; then
  echo "全部必需环境就绪，可以启动。"
  exit 0
else
  echo "缺少必需环境: ${problems[*]}。请按上方指引安装后重试。"
  exit 1
fi

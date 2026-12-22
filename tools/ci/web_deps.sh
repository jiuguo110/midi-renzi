#!/usr/bin/env bash
# 网页走查要的浏览器和字体。缓存（~/.cache/ms-playwright、~/webfonts）里有就直接用，没有就下载。
# 字体和以前 `playwright install --with-deps` + apt 装的是同一批包（连字体配置一起解出来），页面用的字不变。
# 用法：web_deps.sh fetch   只下载到缓存目录（deps-cache.yml 在 main 上用）
#       web_deps.sh         下载（缓存没有时）并装到这台机器上
set -e
FONTS="fonts-freefont-ttf fonts-ipafont-gothic fonts-tlwg-loma-otf fonts-unifont fonts-wqy-zenhei fonts-noto-cjk fonts-arphic-ukai"
if [ ! -d ~/.cache/ms-playwright ] || [ -z "$(ls -A ~/.cache/ms-playwright 2>/dev/null)" ]; then
  python -m playwright install chromium
fi
if [ ! -d ~/webfonts/usr/share/fonts ]; then
  rm -rf /tmp/debs ~/webfonts && mkdir -p /tmp/debs ~/webfonts
  sudo apt-get update -q >/dev/null
  (cd /tmp/debs && apt-get download $FONTS)
  for d in /tmp/debs/*.deb; do dpkg-deb -x "$d" ~/webfonts; done
fi
[ "$1" = fetch ] && exit 0
sudo cp -a ~/webfonts/usr/share/fonts/. /usr/share/fonts/
sudo cp -a ~/webfonts/etc/fonts/. /etc/fonts/
fc-cache -f >/dev/null
# 浏览器起不来（比如以后机器上少了哪个系统库）就照老办法补装
python -c "from playwright.sync_api import sync_playwright as s; p=s().start(); p.chromium.launch().close(); p.stop()" \
  || python -m playwright install-deps chromium
echo "中文字体：$(fc-list :lang=zh family | sort -u | tr '\n' ' ' | cut -c1-200)"

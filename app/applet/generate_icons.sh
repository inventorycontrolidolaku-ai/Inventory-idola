#!/bin/bash
set -e

SRC="app/src/main/res/drawable/logo_ic.png"

convert -size 512x512 xc:white \
  -stroke none \
  -fill "#0288D1" -draw "stroke #0288D1 stroke-width 24 fill none arc 60,60 452,452 140,290" \
  -fill "#7CB342" -draw "stroke #7CB342 stroke-width 24 fill none arc 60,60 452,452 -40,110" \
  -fill "#0288D1" -draw "polygon 220,50 270,72 220,94" \
  -fill "#7CB342" -draw "polygon 292,462 242,440 292,418" \
  -fill "#0288D1" -draw "polygon 50,290 72,240 94,290" \
  -fill "#7CB342" -draw "polygon 462,222 440,272 418,222" \
  -fill "#E2E8F0" -stroke "#1E3A5F" -stroke-width 8 -draw "rectangle 180,180 370,290" \
  -fill "#1E3A5F" -stroke none -draw "polygon 165,185 275,120 385,185" \
  -fill "#0F172A" -stroke none -draw "rectangle 220,205 330,290" \
  -fill "#D99B52" -stroke "#B8772D" -stroke-width 3 -draw "rectangle 280,210 330,250" \
  -fill "#F5DEB3" -stroke none -draw "rectangle 300,210 310,250" \
  -fill "#E5AA62" -stroke "#C4843D" -stroke-width 3 -draw "rectangle 245,235 305,290" \
  -fill "#F5DEB3" -stroke none -draw "rectangle 270,235 280,290" \
  -fill "#D99B52" -stroke "#B8772D" -stroke-width 3 -draw "rectangle 290,245 355,295" \
  -fill "#F5DEB3" -stroke none -draw "rectangle 318,245 328,295" \
  -fill "#FFFFFF" -stroke "#1E3A5F" -stroke-width 5 -draw "roundrectangle 135,210 215,310 10,10" \
  -fill "#64748B" -stroke none -draw "roundrectangle 160,202 190,218 4,4" \
  -stroke "#2E7D32" -stroke-width 4 -stroke-linecap round -draw "line 148,235 154,242 line 154,242 166,230" \
  -stroke "#94A3B8" -stroke-width 4 -stroke-linecap round -draw "line 174,236 202,236" \
  -stroke "#2E7D32" -stroke-width 4 -stroke-linecap round -draw "line 148,255 154,262 line 154,262 166,250" \
  -stroke "#94A3B8" -stroke-width 4 -stroke-linecap round -draw "line 174,256 200,256" \
  -stroke "#2E7D32" -stroke-width 4 -stroke-linecap round -draw "line 148,275 154,282 line 154,282 166,270" \
  -stroke "#94A3B8" -stroke-width 4 -stroke-linecap round -draw "line 174,276 202,276" \
  -stroke "#2E7D32" -stroke-width 4 -stroke-linecap round -draw "line 148,295 154,302 line 154,302 166,290" \
  -stroke "#94A3B8" -stroke-width 4 -stroke-linecap round -draw "line 174,296 195,296" \
  -stroke none \
  -fill "#1A365D" -pointsize 42 -font "DejaVu-Sans-Bold" -gravity North -draw "text 0,380 'INVENTORY'" \
  -fill "#2E7D32" -pointsize 38 -font "DejaVu-Sans-Bold" -gravity North -draw "text 0,428 'CONTROL'" \
  PNG32:"$SRC"

cp "$SRC" app/src/main/res/drawable/logo_idol.png
cp "$SRC" app/src/main/res/drawable/logo_template.png

# Generate non-adaptive mipmap PNGs across all densities and clean up .webp
BASE="app/src/main/res"
for spec in mdpi:48 hdpi:72 xhdpi:96 xxhdpi:144 xxxhdpi:192; do
  dir="$BASE/mipmap-${spec%:*}"
  size="${spec#*:}"
  rm -f "$dir/ic_launcher.webp" "$dir/ic_launcher_round.webp"
  convert "$SRC" -resize "${size}x${size}!" "PNG32:$dir/ic_launcher.png"
  radius=$((size / 2))
  convert "$SRC" -resize "${size}x${size}!" \
    \( -size "${size}x${size}" xc:none -fill white \
       -draw "circle $radius,$radius $radius,0" \) \
    -alpha set -compose DstIn -composite "PNG32:$dir/ic_launcher_round.png"
done

echo "Icon generation complete!"

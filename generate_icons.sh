#!/bin/bash
set -e

SRC="app/src/main/res/drawable/logo_ic.png"
FONT="/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"

convert -size 512x512 xc:white \
  -strokewidth 24 -stroke "#0288D1" -fill none -draw "arc 60,60 452,452 140,290" \
  -strokewidth 24 -stroke "#7CB342" -fill none -draw "arc 60,60 452,452 -40,110" \
  -stroke none -fill "#0288D1" -draw "polygon 220,50 270,72 220,94" \
  -stroke none -fill "#7CB342" -draw "polygon 292,462 242,440 292,418" \
  -stroke none -fill "#0288D1" -draw "polygon 50,290 72,240 94,290" \
  -stroke none -fill "#7CB342" -draw "polygon 462,222 440,272 418,222" \
  -strokewidth 8 -stroke "#1E3A5F" -fill "#E2E8F0" -draw "rectangle 180,180 370,290" \
  -stroke none -fill "#1E3A5F" -draw "polygon 165,185 275,120 385,185" \
  -stroke none -fill "#0F172A" -draw "rectangle 220,205 330,290" \
  -strokewidth 3 -stroke "#B8772D" -fill "#D99B52" -draw "rectangle 280,210 330,250" \
  -stroke none -fill "#F5DEB3" -draw "rectangle 300,210 310,250" \
  -strokewidth 3 -stroke "#C4843D" -fill "#E5AA62" -draw "rectangle 245,235 305,290" \
  -stroke none -fill "#F5DEB3" -draw "rectangle 270,235 280,290" \
  -strokewidth 3 -stroke "#B8772D" -fill "#D99B52" -draw "rectangle 290,245 355,295" \
  -stroke none -fill "#F5DEB3" -draw "rectangle 318,245 328,295" \
  -strokewidth 5 -stroke "#1E3A5F" -fill "#FFFFFF" -draw "roundrectangle 135,210 215,310 10,10" \
  -stroke none -fill "#64748B" -draw "roundrectangle 160,202 190,218 4,4" \
  -strokewidth 4 -stroke "#2E7D32" -draw "line 148,235 154,242 line 154,242 166,230" \
  -strokewidth 4 -stroke "#94A3B8" -draw "line 174,236 202,236" \
  -strokewidth 4 -stroke "#2E7D32" -draw "line 148,255 154,262 line 154,262 166,250" \
  -strokewidth 4 -stroke "#94A3B8" -draw "line 174,256 200,256" \
  -strokewidth 4 -stroke "#2E7D32" -draw "line 148,275 154,282 line 154,282 166,270" \
  -strokewidth 4 -stroke "#94A3B8" -draw "line 174,276 202,276" \
  -stroke none -font "$FONT" -fill "#1A365D" -pointsize 40 -gravity North -annotate +0+380 "INVENTORY" \
  -stroke none -font "$FONT" -fill "#2E7D32" -pointsize 36 -gravity North -annotate +0+428 "CONTROL" \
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

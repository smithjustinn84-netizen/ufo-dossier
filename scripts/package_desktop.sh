#!/usr/bin/env bash
# Build a native desktop installer (dmg, msi or deb) from the desktopApp executable jar with jpackage.
# The Kotlin Toolchain has no native-installer packaging, so this replaces Gradle's packageDmg/Msi/Deb.
#
# Usage: scripts/package_desktop.sh <dmg|msi|deb> [output dir, default build/desktop-installer]
# Needs a full JDK (17+) with jpackage on PATH or in JAVA_HOME; msi also needs WiX 3 on PATH.
set -euo pipefail

type="${1:?usage: $0 <dmg|msi|deb> [output dir]}"
dest="${2:-build/desktop-installer}"
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root"

jpackage="jpackage"
if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/jpackage" ]; then jpackage="$JAVA_HOME/bin/jpackage"; fi

# jpackage needs MAJOR > 0, so 0.y.z from androidApp's versionName ships as 1.y.z (prerelease suffix dropped).
version_name=$(sed -nE 's/^ *versionName: *"?([^" ]+)"?.*/\1/p' androidApp/module.yaml)
version_core="${version_name%%-*}"
major="${version_core%%.*}"
rest="${version_core#*.}"
if [ "$major" = "0" ]; then app_version="1.$rest"; else app_version="$version_core"; fi

./kotlin package -m desktopApp -f executable-jar

jar="build/tasks/_desktopApp_executableJarJvm/desktopApp-jvm-executable.jar"
staging="build/desktop-installer-input"
rm -rf "$staging"
mkdir -p "$staging" "$dest"
cp "$jar" "$staging/"

args=(
  --type "$type"
  --input "$staging"
  --main-jar "$(basename "$jar")"
  --dest "$dest"
  --name "UFO Dossier"
  --app-version "$app_version"
  --description "UFO Dossier field terminal"
  --vendor "UFO Dossier"
  --java-options "--enable-native-access=ALL-UNNAMED"
)
case "$type" in
  dmg) args+=(--icon desktopApp/icons/app_icon.icns --mac-package-identifier com.ufo.dossier.desktop) ;;
  msi) args+=(--icon desktopApp/icons/app_icon.ico --win-menu --win-menu-group "UFO Dossier" --win-shortcut) ;;
  deb) args+=(--icon desktopApp/icons/app_icon.png --linux-shortcut) ;;
  *) echo "unknown installer type: $type" >&2; exit 1 ;;
esac

"$jpackage" "${args[@]}"
ls -la "$dest"

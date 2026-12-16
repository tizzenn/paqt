#!/usr/bin/env bash
# Exercise interrupted publication with local fixtures. Git and both publishing tools are stand-ins.
set -eu
scripts=$(cd "$(dirname "$0")" && pwd)
fixture=$(mktemp -d)
trap 'rm -rf "$fixture"' EXIT
export TMPDIR="$fixture" PAQT_FDROID_DIR="$fixture/index" ANDROID_HOME="$fixture/sdk"
export PAQT_FDROID_UPLOAD_CERT_SHA256="0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
export PAQT_FDROID_ICON="$fixture/paqt-icon.png"
export calls="$fixture/calls" record="$fixture/record"
mkdir -p "$ANDROID_HOME/build-tools/37" "$PAQT_FDROID_DIR/repo"
touch "$fixture/demo.apk" "$PAQT_FDROID_ICON"
cat > "$ANDROID_HOME/build-tools/37/apksigner" <<'TOOL'
#!/bin/sh
echo 'Signer #1 certificate SHA-256 digest: 0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef'
TOOL
cat > "$ANDROID_HOME/build-tools/37/aapt2" <<'TOOL'
#!/bin/sh
echo "package: name='com.tizzenn.paqt' versionCode='1' versionName='fixture'"
TOOL
chmod +x "$ANDROID_HOME/build-tools/37/"*
fdroid() { :; }
keytool() { echo 'SHA256: 12:34'; }
git() {
  echo "git $*" >> "$calls"
  case " $* " in
    *' rev-parse '*) echo fixture-source ;;
    *' ls-remote '*) echo fixture-ref ;;
    *' show FETCH_HEAD:README.md '*) cat "$record" ;;
  esac
}
gh() {
  echo "gh $*" >> "$calls"
  if [[ $1 == release && $2 == view ]]; then
    [[ $mode != missing ]] || return 1
    if [[ $mode == complete ]]; then echo paqt-fixture-1.apk; fi
  fi
}
export -f git gh fdroid keytool
export mode
echo 'PAQT for Android fixture (1), the beta, is built from https://github.com/tizzenn/paqt/tree/fixture-source' > "$record"
for mode in missing incomplete complete; do
  : > "$calls"
  bash "$scripts/publish-fdroid.sh" "$fixture/demo.apk" fixture-source >/dev/null
  if grep -q 'push .*refs/tags/' "$calls"; then exit 1; fi
  case "$mode" in
    missing) grep -q 'gh release create ' "$calls" ;;
    incomplete) grep -q 'gh release upload ' "$calls" ;;
    complete) if grep -q 'gh release upload ' "$calls"; then exit 1; fi ;;
  esac
done
echo 'a different source' > "$record"
: > "$calls"
if bash "$scripts/publish-fdroid.sh" "$fixture/demo.apk" fixture-source; then exit 1; fi
if grep -Eq 'push |gh release' "$calls"; then exit 1; fi
# An older beta re-run after a newer one leaves the repository alone.
echo 'PAQT for Android fixture (1), the beta, is built from https://github.com/tizzenn/paqt/tree/fixture-source' > "$record"
touch "$PAQT_FDROID_DIR/repo/com.tizzenn.paqt_2.apk"
: > "$calls"
if bash "$scripts/publish-fdroid.sh" "$fixture/demo.apk" fixture-source 2>/dev/null; then exit 1; fi
if [ -s "$calls" ]; then exit 1; fi
test -e "$PAQT_FDROID_DIR/repo/com.tizzenn.paqt_2.apk"

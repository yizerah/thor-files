#!/bin/bash
# usage: rsh.sh <adb serial> <local script>  -> runs the script as root via pservice
set -e
export MSYS_NO_PATHCONV=1
SDK="$(cygpath -u "$LOCALAPPDATA")/Android/Sdk"
adb() { "$SDK/platform-tools/adb.exe" -s "$SERIAL" "$@"; }
SERIAL="$1"
adb shell mkdir -p /data/local/tmp/thorfiles
adb push "$(cygpath -w "$(dirname "$0")/psx.dex")" /data/local/tmp/thorfiles/psx.dex >/dev/null
adb push "$(cygpath -w "$2")" /data/local/tmp/thorfiles/r.sh >/dev/null
adb shell "CLASSPATH=/data/local/tmp/thorfiles/psx.dex app_process / PsExec 'sh /data/local/tmp/thorfiles/r.sh > /data/local/tmp/thorfiles/r.out 2>&1; chmod 644 /data/local/tmp/thorfiles/r.out'" >/dev/null
adb shell cat /data/local/tmp/thorfiles/r.out

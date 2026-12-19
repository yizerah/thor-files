#!/system/bin/sh
# usage (root, on device): sh status.sh [save]   (save: remember URI grants to compare against)
D=/data/local/tmp/thorfiles
P=com.android.documentsui

grants() {
    abx2xml /data/system/urigrants.xml - | tr '>' '\n' | grep '<uri-grant' |
        sed -E 's/ (modifiedTime|createdTime)="[^"]*"//' | sort
}

[ "$1" = save ] && grants >$D/grants.base

echo "apk: $(pm path $P)"
dumpsys package $P | grep -E '^ +(codePath|signatures|privateFlags)=' | cut -c1-200
echo "granted: $(dumpsys package $P | sed -n '/install permissions:/,/User 0:/p' | grep -c granted=true)"
echo "role: $(dumpsys role | grep -A1 SYSTEM_DOCUMENT_MANAGER | tail -1 | tr -d ' ')"
for a in OPEN_DOCUMENT GET_CONTENT CREATE_DOCUMENT; do
    echo "$a: $(cmd package resolve-activity --brief -a android.intent.action.$a -c android.intent.category.OPENABLE -t '*/*' | tr '\n' ' ' | grep -oE 'priority=[0-9]+|com\.[^ ]+' | tr '\n' ' ')"
done
echo "OPEN_DOCUMENT_TREE: $(cmd package resolve-activity --brief -a android.intent.action.OPEN_DOCUMENT_TREE | tr '\n' ' ' | grep -oE 'priority=[0-9]+|com\.[^ ]+' | tr '\n' ' ')"
echo "mounted: $(grep -c ' /system/priv-app/DocumentsUI ' /proc/$(pidof system_server)/mountinfo)"
echo "grants: $(grants | wc -l) (saved $(wc -l <$D/grants.base))"
grants >$D/grants.now
diff $D/grants.base $D/grants.now | grep '^[-+]<'

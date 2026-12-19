#!/system/bin/sh
# usage (root, on device): sh promote.sh start|update|restore|install
D=/data/local/tmp/thorfiles
SRC=$D/DocumentsUI
DST=/system/priv-app/DocumentsUI

drop_cache() { rm -f /data/system/package_cache/*/DocumentsUI-*; }

place_apk() {
    mkdir -p $SRC
    cp $D/DocumentsUI.apk $SRC/DocumentsUI.tmp
    chown -R root:root $SRC
    chmod 755 $SRC
    chmod 644 $SRC/DocumentsUI.tmp
    chcon -R u:object_r:system_file:s0 $SRC
    mv -f $SRC/DocumentsUI.tmp $SRC/DocumentsUI.apk
}

system_up() {
    new=$(pidof system_server)
    [ -n "$new" ] && [ "$new" != "$1" ] && cmd package path android >/dev/null 2>&1
}

mount_over() {
    mkdir -p $D/backup
    cp -p /data/system/urigrants.xml /data/system/packages.xml $D/backup/
    cp -p /data/system/package_cache/*/DocumentsUI-* $D/backup/
    place_apk
    mount --bind $SRC $DST || { echo "mount failed"; exit 1; }
    drop_cache
}

# $1: system_server pid from before the restart
restart_and_wait() {
    sleep 3
    setprop ctl.restart zygote
    i=0
    while [ $i -lt 48 ]; do
        sleep 5
        system_up "$1" && { sleep 30; system_up "$1" && { drop_cache; echo ok; return 0; }; }
        i=$((i + 1))
    done
    echo "system did not come back, restoring"
    logcat -d -b crash > $D/crash.log
    umount -l $DST
    drop_cache
    reboot
    exit 1
}

case "$1" in
start)
    mount_over
    old=$(pidof system_server)
    : >$D/watch.log
    chmod 644 $D/watch.log
    setsid sh $D/promote.sh watch "$old" </dev/null >$D/watch.log 2>&1 &
    echo "mounted, restarting zygote"
    ;;
watch)
    restart_and_wait "$2"
    ;;
install)
    pm install -r $D/DocumentsUI.apk && exit 0
    pm path com.android.documentsui | grep -q "^package:$DST/" || { echo "not the stock app, nothing changed"; exit 1; }
    mount_over
    restart_and_wait "$(pidof system_server)"
    pm install -r $D/DocumentsUI.apk
    drop_cache
    reboot
    ;;
update)
    place_apk
    am force-stop com.android.documentsui
    echo updated
    ;;
restore)
    pm uninstall com.android.documentsui 2>&1 | head -1
    umount -l $DST
    drop_cache
    echo "restored, rebooting"
    setsid sh -c 'sleep 3; reboot' </dev/null >/dev/null 2>&1 &
    ;;
esac

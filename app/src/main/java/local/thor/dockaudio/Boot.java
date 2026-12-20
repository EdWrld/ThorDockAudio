package local.thor.dockaudio;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class Boot extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()) || !Monitor.enabled(context)) return;
        try {
            context.startForegroundService(new Intent(context, Monitor.class));
        } catch (IllegalStateException | SecurityException denied) {
            Log.w("ThorDockAudio", "Startup blocked. Open the app to resume monitoring.", denied);
        }
    }
}

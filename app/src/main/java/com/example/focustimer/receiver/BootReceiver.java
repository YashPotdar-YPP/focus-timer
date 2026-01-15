package com.example.focustimer.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.focustimer.data.PreferenceStore;
import com.example.focustimer.service.FocusService;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            PreferenceStore store = new PreferenceStore(ctx);
            if (store.isActive()) {
                Intent i = new Intent(ctx, FocusService.class);
                i.setAction(FocusService.ACTION_START);
                i.putExtra(FocusService.EXTRA_END_TS, store.getEndTs());

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ctx.startForegroundService(i);
                } else {
                    ctx.startService(i);
                }
            }
        }
    }
}

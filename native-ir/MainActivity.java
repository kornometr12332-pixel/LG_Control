package com.shahram.lgremote;

import android.content.Context;
import android.hardware.consumerir.ConsumerIrManager;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import org.json.JSONException;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(IrRemotePlugin.class);
        super.onCreate(savedInstanceState);
    }

    @CapacitorPlugin(name = "IrRemote")
    public static class IrRemotePlugin extends Plugin {
        @PluginMethod
        public void transmit(PluginCall call) {
            int frequency = call.getInt("frequency", 38000);
            JSArray patternJson = call.getArray("pattern");

            if (patternJson == null || patternJson.length() == 0) {
                call.reject("pattern is required");
                return;
            }

            ConsumerIrManager ir = (ConsumerIrManager) getContext().getSystemService(Context.CONSUMER_IR_SERVICE);
            if (ir == null || !ir.hasIrEmitter()) {
                call.reject("IR emitter not available");
                return;
            }

            int[] pattern = new int[patternJson.length()];
            try {
                for (int i = 0; i < patternJson.length(); i++) {
                    pattern[i] = patternJson.getInt(i);
                }
            } catch (JSONException e) {
                call.reject("Invalid pattern array");
                return;
            }

            ir.transmit(frequency, pattern);
            JSObject ret = new JSObject();
            ret.put("ok", true);
            call.resolve(ret);
        }
    }
}

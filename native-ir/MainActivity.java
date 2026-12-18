package com.shahram.lgremote;

import android.content.Context;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.lang.reflect.Method;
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

            int[] pattern = new int[patternJson.length()];
            try {
                for (int i = 0; i < patternJson.length(); i++) {
                    pattern[i] = patternJson.getInt(i);
                }
            } catch (JSONException e) {
                call.reject("Invalid pattern array");
                return;
            }

            try {
                Object irService = getContext().getSystemService("consumer_ir");
                if (irService == null) {
                    call.reject("IR service not available");
                    return;
                }

                Method hasIrEmitter = irService.getClass().getMethod("hasIrEmitter");
                Object hasEmitter = hasIrEmitter.invoke(irService);
                if (!(hasEmitter instanceof Boolean) || !((Boolean) hasEmitter)) {
                    call.reject("IR emitter not available");
                    return;
                }

                Method transmitMethod = irService.getClass().getMethod("transmit", int.class, int[].class);
                transmitMethod.invoke(irService, frequency, pattern);

                JSObject ret = new JSObject();
                ret.put("ok", true);
                call.resolve(ret);
            } catch (Exception e) {
                call.reject("IR transmit failed: " + e.getMessage());
            }
        }
    }
}

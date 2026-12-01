package io.github.hyperisland.xposed.hook.SystemUI.animation;

import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.view.View;
import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;

/* loaded from: /workspace/hyper_apk/classes7.dex */
public final class DirectTraceFile {
    private static final int MAX_BYTES = 65000;
    private static final int MAX_EVENTS = 96;
    private static final int MAX_STARTUP = 24;
    private static final String NAME = "HyperIsland_launch_trace_v4.txt";
    private static boolean attachHooked;
    private static int byteCount;
    private static File destination;
    private static int eventCount;
    private static String lastMessage;
    private static boolean started;
    private static final ArrayList<byte[]> pending = new ArrayList<>();
    private static final HashSet<String> startupSeen = new HashSet<>();

    private DirectTraceFile() {
    }

    public static void entry(XposedModule xposedModule, Object obj) {
        try {
            Method method = obj.getClass().getMethod("getPackageName", new Class[0]);
            method.setAccessible(true);
            if ("com.android.systemui".equals(method.invoke(obj, new Object[0]))) {
                synchronized (DirectTraceFile.class) {
                    if (started) {
                        return;
                    }
                    started = true;
                    append("entry-v4 SystemUI onPackageLoaded reached");
                    bindCurrentApplication();
                    try {
                        Method declaredMethod = Application.class.getDeclaredMethod("attach", Context.class);
                        synchronized (DirectTraceFile.class) {
                            if (attachHooked) {
                                return;
                            }
                            attachHooked = true;
                            xposedModule.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile$$ExternalSyntheticLambda0
                                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                    return DirectTraceFile.lambda$0(chain);
                                }
                            });
                        }
                    } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
                        append("sink-attach-hook " + e.getClass().getName());
                    }
                }
            }
        } catch (LinkageError | ReflectiveOperationException | RuntimeException e2) {
        }
    }

    static /* synthetic */ Object lambda$0(XposedInterface.Chain chain) throws Throwable {
        Object proceed = chain.proceed();
        Object obj = chain.getArgs().get(0);
        if (obj instanceof Context) {
            bind((Context) obj);
        }
        return proceed;
    }

    public static void configReady() {
        append("stage configuration ready");
    }

    public static void beforeControls() {
        append("stage before existing media controls hook");
    }

    public static void beforeFix() {
        append("stage before animation repair init");
    }

    public static void afterFix() {
        append("stage after animation repair init");
    }

    public static void observe(Object obj) {
        synchronized (DirectTraceFile.class) {
            if (destination == null && byteCount < MAX_BYTES) {
                if (!(obj instanceof View)) {
                    bindCurrentApplication();
                } else {
                    bind(((View) obj).getContext());
                }
            }
        }
    }

    private static void bindCurrentApplication() {
        try {
            Object invoke = Class.forName("android.app.ActivityThread").getMethod("currentApplication", new Class[0]).invoke(null, new Object[0]);
            if (invoke instanceof Context) {
                bind((Context) invoke);
            }
        } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
        }
    }

    private static synchronized void bind(Context context) {
        synchronized (DirectTraceFile.class) {
            if (destination != null || context == null) {
                return;
            }
            try {
                Context applicationContext = context.getApplicationContext();
                if (applicationContext != null) {
                    context = applicationContext;
                }
            } catch (LinkageError | RuntimeException e) {
            }
            if ("com.android.systemui".equals(context.getPackageName())) {
                Context createDeviceProtectedStorageContext = context.createDeviceProtectedStorageContext();
                if (createDeviceProtectedStorageContext != null) {
                    context = createDeviceProtectedStorageContext;
                }
                File cacheDir = context.getCacheDir();
                if (cacheDir != null && cacheDir.isDirectory()) {
                    File file = new File(cacheDir, NAME);
                    byte[] bytes = ("HyperIsland direct trace v4; pid=" + Process.myPid() + "; time=" + System.currentTimeMillis() + "; max=24 startup + 96 event records, 64KiB\n").getBytes(StandardCharsets.UTF_8);
                    try {
                        FileOutputStream fileOutputStream = new FileOutputStream(file, false);
                        try {
                            fileOutputStream.write(bytes);
                            Iterator<byte[]> it = pending.iterator();
                            while (it.hasNext()) {
                                fileOutputStream.write(it.next());
                            }
                            destination = file;
                            pending.clear();
                        } finally {
                            fileOutputStream.close();
                        }
                    } catch (IOException e) {
                        append("sink-open " + e.getClass().getName());
                    } finally {
                    }
                }
            }
        }
    }

    public static synchronized void append(String str) {
        synchronized (DirectTraceFile.class) {
            if (str != null) {
                if (byteCount < MAX_BYTES) {
                    boolean z = false;
                    if (str.length() > 1500) {
                        str = str.substring(0, 1500);
                    }
                    if (str.equals(lastMessage)) {
                        return;
                    }
                    if (str.contains(" before") || str.contains(" after") || str.startsWith("retire ")) {
                        z = true;
                    }
                    if (z) {
                        if (eventCount >= MAX_EVENTS) {
                            return;
                        } else {
                            eventCount++;
                        }
                    } else {
                        if (startupSeen.size() < MAX_STARTUP) {
                            if (!startupSeen.add(str)) {
                            }
                        }
                        return;
                    }
                    lastMessage = str;
                    byte[] bytes = (SystemClock.uptimeMillis() + " " + str.replace('\n', ' ').replace('\r', ' ') + "\n").getBytes(StandardCharsets.UTF_8);
                    if (byteCount + bytes.length > MAX_BYTES) {
                        return;
                    }
                    byteCount += bytes.length;
                    if (destination == null) {
                        pending.add(bytes);
                        return;
                    }
                    try {
                        FileOutputStream fileOutputStream = new FileOutputStream(destination, true);
                        Throwable th = null;
                        try {
                            fileOutputStream.write(bytes);
                        } catch (Throwable th2) {
                            th = th2;
                            throw th2;
                        } finally {
                            if (fileOutputStream != null) {
                                if (th != null) {
                                    try {
                                        fileOutputStream.close();
                                    } catch (Throwable th3) {
                                        th.addSuppressed(th3);
                                    }
                                } else {
                                    fileOutputStream.close();
                                }
                            }
                        }
                    } catch (java.io.IOException | RuntimeException ignored) {
                    }
                }
            }
        }
    }

    public static void retireAttempt(Object obj, Object obj2, Object obj3) {
        synchronized (DirectTraceFile.class) {
            if (eventCount < MAX_EVENTS && byteCount < MAX_BYTES) {
                try {
                    Object call = call(obj, "getHandler", obj2, new Object[0]);
                    Object call2 = call == null ? null : call(obj, "getCurrent", call, new Object[0]);
                    observe(call2);
                    String str = "retire attempt main=" + (Looper.myLooper() == Looper.getMainLooper()) + " target=" + type(obj3) + " card=" + type(call2);
                    if (call2 instanceof View) {
                        View view = (View) call2;
                        String str2 = str + " attached=" + view.isAttachedToWindow() + " shown=" + view.isShown() + " visibility=" + view.getVisibility() + " alpha=" + view.getAlpha();
                        Object call3 = call(obj, "getState", call2, new Object[0]);
                        Object call4 = call(obj, "getData", call2, new Object[0]);
                        String str3 = str2 + " state=" + type(call3) + " data=" + type(call4);
                        Object call5 = call(obj, "getWindow", obj2, new Object[0]);
                        if (call5 != null && call4 != null) {
                            str3 = str3 + " media=" + String.valueOf(call(obj, "isMedia", call5, call4));
                        }
                        Bundle bundle = call4 == null ? null : (Bundle) call4.getClass().getMethod("getExtras", new Class[0]).invoke(call4, new Object[0]);
                        str = str3 + " extras=" + (bundle != null);
                        if (bundle != null) {
                            Method declaredMethod = obj.getClass().getDeclaredMethod("matches", Bundle.class, Object.class);
                            declaredMethod.setAccessible(true);
                            str = str + " targetMatches=" + String.valueOf(declaredMethod.invoke(null, bundle, obj3));
                        }
                    }
                    append(str);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
                    append("retire inspect failed=" + e.getClass().getName());
                }
            }
        }
    }

    public static void retireResult(boolean z) {
        append("retire result=" + z);
    }

    private static Object call(Object obj, String str, Object obj2, Object... objArr) throws ReflectiveOperationException {
        Field declaredField = obj.getClass().getDeclaredField(str);
        declaredField.setAccessible(true);
        return ((Method) declaredField.get(obj)).invoke(obj2, objArr);
    }

    private static String type(Object obj) {
        return obj == null ? "null" : obj.getClass().getName();
    }
}

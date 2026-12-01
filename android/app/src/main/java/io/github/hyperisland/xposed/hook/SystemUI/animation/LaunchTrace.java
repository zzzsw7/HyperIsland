package io.github.hyperisland.xposed.hook.SystemUI.animation;

/* loaded from: /workspace/hyper_apk/classes6.dex */
public final class LaunchTrace {
    private static final java.lang.String ROOT = "miui.systemui.dynamicisland.";
    private static final java.lang.String TAG = "HyperIsland[LaunchTrace3]";
    private static volatile long activeUntil;
    private static final java.util.concurrent.atomic.AtomicInteger TOTAL = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger EVENTS = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.Set<java.lang.Class<?>> SEEN = java.util.Collections.newSetFromMap(new java.util.WeakHashMap());
    private static final java.util.Set<java.lang.Class<?>> REGISTERED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap());
    private static java.lang.ref.WeakReference<io.github.libxposed.api.XposedModule> owner = new java.lang.ref.WeakReference<>(null);

    private LaunchTrace() {
    }

    public static void init(io.github.libxposed.api.XposedModule xposedModule, java.lang.ClassLoader classLoader) {
        owner = new java.lang.ref.WeakReference<>(xposedModule);
        write("diagnostic-v3 init loader=" + identity(classLoader));
        install(xposedModule, classLoader);
        try {
            java.lang.Class<?> cls = java.lang.Class.forName("io.github.hyperisland.xposed.utils.HookUtils");
            synchronized (REGISTERED) {
                if (REGISTERED.size() < 8 && REGISTERED.add(cls)) {
                    java.lang.Object obj = cls.getField("INSTANCE").get(null);
                    for (java.lang.reflect.Method method : cls.getDeclaredMethods()) {
                        java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                        if (method.getName().equals("hookDynamicClassLoaders") && parameterTypes.length == 3 && parameterTypes[0] == io.github.libxposed.api.XposedModule.class && parameterTypes[1] == java.lang.ClassLoader.class && parameterTypes[2].isInterface()) {
                            final java.lang.ref.WeakReference weakReference = new java.lang.ref.WeakReference(xposedModule);
                            method.invoke(obj, xposedModule, classLoader, java.lang.reflect.Proxy.newProxyInstance(parameterTypes[2].getClassLoader(), new java.lang.Class[]{parameterTypes[2]}, new java.lang.reflect.InvocationHandler() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace$$ExternalSyntheticLambda0
                                @Override // java.lang.reflect.InvocationHandler
                                public final java.lang.Object invoke(java.lang.Object obj2, java.lang.reflect.Method method2, java.lang.Object[] objArr) throws java.lang.Throwable {
                                    return io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.lambda$0(weakReference, obj2, method2, objArr);
                                }
                            }));
                            write("loader-listener registered");
                            return;
                        }
                    }
                    write("loader-listener method missing");
                }
            }
        } catch (java.lang.LinkageError | java.lang.ReflectiveOperationException | java.lang.RuntimeException e) {
            failure(e);
        }
    }

    static /* synthetic */ java.lang.Object lambda$0(java.lang.ref.WeakReference weakReference, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        if (method.getDeclaringClass() == java.lang.Object.class) {
            if (method.getName().equals("hashCode")) {
                return java.lang.Integer.valueOf(java.lang.System.identityHashCode(obj));
            }
            if (method.getName().equals("equals")) {
                return obj == objArr[0];
            }
            return "LaunchTrace3";
        }
        io.github.libxposed.api.XposedModule xposedModule = (io.github.libxposed.api.XposedModule) weakReference.get();
        if (xposedModule != null && objArr != null && objArr.length == 1 && (objArr[0] instanceof java.lang.ClassLoader)) {
            write("plugin-ready loader=" + identity(objArr[0]));
            install(xposedModule, (java.lang.ClassLoader) objArr[0]);
            return null;
        }
        return null;
    }

    public static void failure(java.lang.Throwable th) {
        if (TOTAL.get() >= 96) {
            return;
        }
        if ((th instanceof java.lang.reflect.InvocationTargetException) && th.getCause() != null) {
            th = th.getCause();
        }
        java.lang.String name = th.getClass().getName();
        if ((th instanceof java.lang.ReflectiveOperationException) && th.getMessage() != null) {
            name = name + ":" + th.getMessage();
        }
        java.lang.StackTraceElement[] stackTrace = th.getStackTrace();
        if (stackTrace.length > 0) {
            name = name + " at " + stackTrace[0].getClassName() + "." + stackTrace[0].getMethodName();
        }
        write("hook-or-retire-failure " + name);
    }

    private static void install(io.github.libxposed.api.XposedModule xposedModule, java.lang.ClassLoader classLoader) {
        watch(xposedModule, classLoader, "com.android.systemui.statusbar.notification.DynamicIslandController", "host");
        watch(xposedModule, classLoader, "com.android.systemui.statusbar.notification.DynamicIslandWindowAnimController", "hostAnim");
        watch(xposedModule, classLoader, "miui.systemui.dynamicisland.event.DynamicIslandEventCoordinator", "event");
        watch(xposedModule, classLoader, "miui.systemui.dynamicisland.window.content.DynamicIslandContentView", "card");
        watch(xposedModule, classLoader, "miui.systemui.dynamicisland.window.content.DynamicIslandBaseContentView", "base");
        watch(xposedModule, classLoader, "miui.systemui.dynamicisland.window.DynamicIslandWindowView", "window");
        watch(xposedModule, classLoader, "miui.systemui.dynamicisland.window.DynamicIslandWindowViewController", "controller");
        watch(xposedModule, classLoader, "miui.systemui.dynamicisland.anim.DynamicIslandAnimationDelegate", "animation");
        watch(xposedModule, classLoader, "miui.systemui.dynamicisland.anim.ui.animator.FakeViewAnimator", "fake");
        watch(xposedModule, classLoader, "miui.systemui.dynamicisland.anim.ui.animator.IslandTransitionExecutor", "executor");
        watch(xposedModule, classLoader, "miui.systemui.util.FocusNotificationUtil", "action");
    }

    private static void watch(io.github.libxposed.api.XposedModule xposedModule, java.lang.ClassLoader classLoader, java.lang.String str, final java.lang.String str2) {
        try {
            java.lang.Class<?> cls = java.lang.Class.forName(str, false, classLoader);
            synchronized (SEEN) {
                if (SEEN.size() < 64 && SEEN.add(cls)) {
                    try {
                        int i = 0;
                        for (final java.lang.reflect.Method method : cls.getDeclaredMethods()) {
                            if (wanted(str2, method.getName()) && !method.isSynthetic()) {
                                final java.lang.String str3 = str2 + "." + method.getName();
                                final boolean trigger = trigger(str2, method.getName());
                                try {
                                    xposedModule.hook(method).intercept(new io.github.libxposed.api.XposedInterface.Hooker() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace$$ExternalSyntheticLambda1
                                        public final java.lang.Object intercept(io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
                                            return io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.lambda$1(trigger, str2, method, str3, chain);
                                        }
                                    });
                                    i++;
                                } catch (java.lang.LinkageError | java.lang.RuntimeException e) {
                                    failure(e);
                                }
                            }
                        }
                        write("bound " + str2 + " hooks=" + i + " loader=" + identity(cls.getClassLoader()));
                    } catch (java.lang.LinkageError | java.lang.RuntimeException e2) {
                        failure(e2);
                    }
                }
            }
        } catch (java.lang.ClassNotFoundException e3) {
        } catch (java.lang.LinkageError | java.lang.RuntimeException e4) {
            failure(e4);
        }
    }

    static /* synthetic */ java.lang.Object lambda$1(boolean z, java.lang.String str, java.lang.reflect.Method method, java.lang.String str2, io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
        if (z) {
            activeUntil = android.os.SystemClock.uptimeMillis() + 3000;
        }
        if (!(EVENTS.get() < 72 && android.os.SystemClock.uptimeMillis() <= activeUntil)) {
            return chain.proceed();
        }
        EVENTS.incrementAndGet();
        java.lang.Object thisObject = chain.getThisObject();
        java.util.Iterator it = chain.getArgs().iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            java.lang.Object next = it.next();
            if (next instanceof android.view.View) {
                thisObject = next;
                break;
            }
        }
        java.lang.String str3 = (str.equals("event") && method.getName().equals("dispatchEvent") && !chain.getArgs().isEmpty()) ? " event=" + className(chain.getArgs().get(0)) : "";
        if (str.equals("host") && !chain.getArgs().isEmpty() && (chain.getArgs().get(0) instanceof java.lang.String)) {
            str3 = " callback=" + safeCallback((java.lang.String) chain.getArgs().get(0));
        }
        if (str.equals("base") && method.getName().equals("setState") && !chain.getArgs().isEmpty()) {
            str3 = " next=" + className(chain.getArgs().get(0));
        }
        if (str.equals("card") && method.getName().equals("onVisibilityChanged") && chain.getArgs().size() > 1) {
            str3 = " visibility=" + java.lang.String.valueOf(chain.getArgs().get(1));
        }
        event(str2 + " before" + str3 + snapshot(thisObject));
        try {
            return chain.proceed();
        } finally {
            if (!str.equals("executor")) {
                event(str2 + " after" + snapshot(thisObject));
            }
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private static boolean wanted(java.lang.String str, java.lang.String str2) {
        switch (str.hashCode()) {
            case -1422950858:
                if (str.equals("action")) {
                    return str2.equals("onActionClick");
                }
                return false;
            case -787751952:
                if (str.equals("window")) {
                    return str2.equals("removeDynamicIslandData") || str2.equals("clearAfterDelete") || str2.equals("appEnter");
                }
                return false;
            case -301131815:
                if (str.equals("hostAnim")) {
                    return str2.startsWith("openApp") || str2.equals("updateAppExpandedStateWhenAnimStart");
                }
                return false;
            case 3016401:
                if (str.equals("base")) {
                    return str2.equals("setOpenAppFromIsland") || str2.equals("setState");
                }
                return false;
            case 3046160:
                if (str.equals("card")) {
                    return str2.equals("handleOpenApp") || str2.equals("onIslandClick") || str2.equals("onVisibilityChanged");
                }
                return false;
            case 3135317:
                if (str.equals("fake")) {
                    return str2.equals("fakeViewToDeleted") || str2.equals("fakeViewToExpanded") || str2.equals("fakeViewToHidden");
                }
                return false;
            case 3208616:
                if (str.equals("host")) {
                    return str2.equals("onDynamicPluginCallback");
                }
                return false;
            case 96891546:
                if (str.equals("event")) {
                    return str2.equals("openApp") || str2.equals("dispatchEvent");
                }
                return false;
            case 637428636:
                if (str.equals("controller")) {
                    return str2.equals("removeDynamicIslandView");
                }
                return false;
            case 1118509956:
                if (str.equals("animation")) {
                    return str2.startsWith("expandedTo") || str2.startsWith("appExpandedTo");
                }
                return false;
            case 2043017427:
                if (str.equals("executor")) {
                    return str2.equals("execute") || str2.equals("setTo") || str2.equals("cancel");
                }
                return false;
            default:
                return false;
        }
    }

    private static boolean trigger(java.lang.String str, java.lang.String str2) {
        if (str.equals("card") && (str2.equals("handleOpenApp") || str2.equals("onIslandClick"))) {
            return true;
        }
        if ((str.equals("event") && str2.equals("openApp")) || str.equals("action")) {
            return true;
        }
        if (str.equals("hostAnim") && str2.startsWith("openApp")) {
            return true;
        }
        return str.equals("animation") && str2.equals("expandedToAppExpandedAnimation");
    }

    private static java.lang.String snapshot(java.lang.Object obj) {
        io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.observe(obj);
        if (!(obj instanceof android.view.View)) {
            return " object=" + identity(obj);
        }
        android.view.View view = (android.view.View) obj;
        java.lang.String str = " view=" + identity(view) + " attached=" + view.isAttachedToWindow() + " shown=" + view.isShown() + " visibility=" + view.getVisibility() + " alpha=" + view.getAlpha();
        java.lang.Object obj2 = getter(view, "getState");
        if (obj2 != null) {
            str = str + " state=" + className(obj2);
        }
        java.lang.Object obj3 = getter(view, "getFakeView");
        if (!(obj3 instanceof android.view.View)) {
            return str;
        }
        java.lang.String identity = identity(obj3);
        android.view.View view2 = (android.view.View) obj3;
        return str + " fake=" + identity + " fakeShown=" + view2.isShown() + " fakeAlpha=" + view2.getAlpha();
    }

    private static java.lang.Object getter(java.lang.Object obj, java.lang.String str) {
        try {
            return obj.getClass().getMethod(str, new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]);
        } catch (java.lang.LinkageError | java.lang.ReflectiveOperationException | java.lang.RuntimeException e) {
            return null;
        }
    }

    private static java.lang.String safeCallback(java.lang.String str) {
        return str.matches("[A-Za-z0-9_]{1,90}") ? str : "other";
    }

    private static java.lang.String className(java.lang.Object obj) {
        return obj == null ? "null" : obj.getClass().getName();
    }

    private static java.lang.String identity(java.lang.Object obj) {
        return className(obj) + "@" + java.lang.Integer.toHexString(java.lang.System.identityHashCode(obj));
    }

    private static void event(java.lang.String str) {
        io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.append(str);
        if (TOTAL.get() < 96) {
            write(str);
        }
    }

    private static void write(java.lang.String str) {
        io.github.libxposed.api.XposedModule xposedModule;
        io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.append(str);
        if (TOTAL.getAndIncrement() < 96 && (xposedModule = owner.get()) != null) {
            try {
                xposedModule.log(4, TAG, str);
            } catch (java.lang.LinkageError | java.lang.RuntimeException e) {
            }
        }
    }
}

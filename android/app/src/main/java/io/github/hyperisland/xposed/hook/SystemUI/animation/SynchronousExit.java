package io.github.hyperisland.xposed.hook.SystemUI.animation;

/* loaded from: /workspace/hyper_apk/classes8.dex */
public final class SynchronousExit {
    private static final java.lang.String DELETED = "miui.systemui.dynamicisland.event.DynamicIslandState$Deleted";
    private static final java.lang.String EXPANDED = "miui.systemui.dynamicisland.event.DynamicIslandState$Expanded";
    private static final java.util.Set<java.lang.Class<?>> INSTALLED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap());
    private static final java.util.Map<java.lang.Object, io.github.hyperisland.xposed.hook.SystemUI.animation.SynchronousExit.Mark> RETIRING = new java.util.WeakHashMap();
    private static final java.lang.String ROOT = "miui.systemui.dynamicisland.";

    private SynchronousExit() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class Mark {
        boolean active;
        final java.lang.ref.WeakReference<java.lang.Object> data;

        Mark(java.lang.Object obj) {
            this.data = new java.lang.ref.WeakReference<>(obj);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r10v4, types: [java.lang.Class, java.lang.Object] */
    public static void install(io.github.libxposed.api.XposedModule xposedModule, java.lang.ClassLoader classLoader) {
        java.lang.Class<?> cls;
        java.lang.reflect.Method method = null;
        try {
            cls = java.lang.Class.forName("miui.systemui.dynamicisland.event.DynamicIslandEventCoordinator", false, classLoader);
        } catch (java.lang.ClassNotFoundException e) {
            return;
        } catch (java.lang.LinkageError | java.lang.RuntimeException e2) {
            note("load failed " + e2.getClass().getName());
            return;
        }
        try {
            java.lang.reflect.Method[] declaredMethods = cls.getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i < length) {
                    java.lang.reflect.Method method2 = declaredMethods[i];
                    java.lang.Class<?>[] parameterTypes = method2.getParameterTypes();
                    if (method2.getName().equals("dispatchEvent") && parameterTypes.length == 2 && parameterTypes[0].getName().equals("miui.systemui.dynamicisland.event.DynamicIslandEvent") && android.view.View.class.isAssignableFrom(parameterTypes[1])) {
                        method = method2;
                        break;
                    }
                    i++;
                } else {
                    break;
                }
            }
            if (method == null) {
                return;
            }
            synchronized (INSTALLED) {
                if (INSTALLED.size() < 16 && INSTALLED.add(cls)) {
                    xposedModule.hook(method).intercept(new io.github.libxposed.api.XposedInterface.Hooker() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.SynchronousExit$$ExternalSyntheticLambda1
                        public final java.lang.Object intercept(io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
                            return io.github.hyperisland.xposed.hook.SystemUI.animation.SynchronousExit.lambda$0(chain);
                        }
                    });
                    note("event-order guard installed");
                }
            }
        } catch (java.lang.LinkageError | java.lang.RuntimeException e3) {
            if (cls != null) {
                synchronized (INSTALLED) {
                    INSTALLED.remove(cls);
                }
            }
            note("install failed " + e3.getClass().getName());
        }
    }

    static /* synthetic */ java.lang.Object lambda$0(io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
        if (skip(chain.getArgs().get(0), chain.getArgs().get(1))) {
            return null;
        }
        return chain.proceed();
    }

    private static boolean skip(java.lang.Object obj, java.lang.Object obj2) {
        io.github.hyperisland.xposed.hook.SystemUI.animation.SynchronousExit.Mark mark;
        java.lang.Object obj3;
        java.lang.Object obj4;
        if (obj == null || obj2 == null || android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            return false;
        }
        synchronized (RETIRING) {
            mark = RETIRING.get(obj2);
        }
        if (mark == null) {
            return false;
        }
        try {
            obj3 = get(obj2, "getCurrentIslandData");
            obj4 = get(obj2, "getState");
        } catch (java.lang.LinkageError | java.lang.ReflectiveOperationException | java.lang.RuntimeException e) {
            return false;
        }
        if (obj3 == mark.data.get() && (!mark.active || named(obj4, DELETED))) {
            java.lang.String name = obj.getClass().getName();
            if (mark.active && (name.equals("miui.systemui.dynamicisland.event.DynamicIslandEvent$EnterApp") || name.equals("miui.systemui.dynamicisland.event.DynamicIslandEvent$DeletedDynamicIsland"))) {
                note("skipped stale " + obj.getClass().getSimpleName());
                return true;
            }
            return false;
        }
        synchronized (RETIRING) {
            RETIRING.remove(obj2);
        }
        return false;
    }

    public static void prepare(java.lang.Object obj, java.lang.Object obj2) {
        io.github.hyperisland.xposed.hook.SystemUI.animation.SynchronousExit.Mark mark;
        java.lang.Object obj3;
        java.lang.reflect.Method method;
        if (obj == null || obj2 == null || android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            return;
        }
        java.lang.Object obj4 = null;
        boolean z = false;
        try {
            java.lang.Object invoke = obj.getClass().getMethod("getViewFromList", java.lang.String.class).invoke(obj, (java.lang.String) get(obj2, "getKey"));
            try {
                if (!(invoke instanceof android.view.View) || !((android.view.View) invoke).isAttachedToWindow() || get(invoke, "getCurrentIslandData") != obj2 || !named(get(invoke, "getState"), EXPANDED) || (obj3 = get(obj, "getEventCoordinator")) == null) {
                    return;
                }
                synchronized (INSTALLED) {
                    if (!INSTALLED.contains(obj3.getClass())) {
                        return;
                    }
                    java.lang.Class<?> cls = java.lang.Class.forName("miui.systemui.dynamicisland.event.DynamicIslandEvent", false, obj3.getClass().getClassLoader());
                    java.lang.Object obj5 = java.lang.Class.forName("miui.systemui.dynamicisland.event.DynamicIslandEvent$DeletedDynamicIsland", false, obj3.getClass().getClassLoader()).getField("INSTANCE").get(null);
                    java.lang.reflect.Method[] methods = obj3.getClass().getMethods();
                    int length = methods.length;
                    int i = 0;
                    while (true) {
                        if (i < length) {
                            method = methods[i];
                            java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                            if (method.getName().equals("dispatchEvent") && parameterTypes.length == 2 && parameterTypes[0] == cls && parameterTypes[1].isInstance(invoke)) {
                                break;
                            } else {
                                i++;
                            }
                        } else {
                            method = null;
                            break;
                        }
                    }
                    if (method == null) {
                        return;
                    }
                    java.lang.Object obj6 = get(invoke, "getState");
                    java.lang.reflect.Method method2 = obj6.getClass().getMethod("setDeleteNoAnimation", java.lang.Boolean.TYPE);
                    synchronized (RETIRING) {
                        try {
                            RETIRING.entrySet().removeIf(new java.util.function.Predicate() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.SynchronousExit$$ExternalSyntheticLambda0
                                @Override // java.util.function.Predicate
                                public final boolean test(java.lang.Object obj7) {
                                    return io.github.hyperisland.xposed.hook.SystemUI.animation.SynchronousExit.lambda$1((java.util.Map.Entry) obj7);
                                }
                            });
                            if (!RETIRING.containsKey(invoke) && RETIRING.size() < 64) {
                                mark = new io.github.hyperisland.xposed.hook.SystemUI.animation.SynchronousExit.Mark(obj2);
                                try {
                                    RETIRING.put(invoke, mark);
                                    try {
                                        method2.invoke(obj6, false);
                                        method.invoke(obj3, obj5, invoke);
                                        if (named(get(invoke, "getState"), DELETED)) {
                                            mark.active = true;
                                            note("native Expanded->Deleted started before app launch");
                                        } else {
                                            synchronized (RETIRING) {
                                                RETIRING.remove(invoke);
                                            }
                                            note("native delete did not enter Deleted");
                                        }
                                    } catch (java.lang.LinkageError | java.lang.ReflectiveOperationException | java.lang.RuntimeException e) {
                                        obj4 = invoke;
                                        if (obj4 != null) {
                                            try {
                                                z = named(get(obj4, "getState"), DELETED);
                                            } catch (java.lang.LinkageError | java.lang.ReflectiveOperationException | java.lang.RuntimeException e2) {
                                            }
                                            synchronized (RETIRING) {
                                                if (!z || mark == null) {
                                                    RETIRING.remove(obj4);
                                                } else {
                                                    mark.active = true;
                                                }
                                            }
                                        }
                                        note("prepare failed");
                                    }
                                } catch (java.lang.Throwable th) {
                                    throw th;
                                }
                            }
                        } catch (java.lang.Throwable th2) {
                        }
                    }
                }
            } catch (java.lang.LinkageError | java.lang.ReflectiveOperationException | java.lang.RuntimeException e3) {
                mark = null;
            }
        } catch (java.lang.LinkageError | java.lang.ReflectiveOperationException | java.lang.RuntimeException e4) {
            mark = null;
        }
    }

    static /* synthetic */ boolean lambda$1(java.util.Map.Entry entry) {
        return ((io.github.hyperisland.xposed.hook.SystemUI.animation.SynchronousExit.Mark) entry.getValue()).data.get() == null || ((entry.getKey() instanceof android.view.View) && !((android.view.View) entry.getKey()).isAttachedToWindow());
    }

    private static java.lang.Object get(java.lang.Object obj, java.lang.String str) throws java.lang.ReflectiveOperationException {
        return obj.getClass().getMethod(str, new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]);
    }

    private static boolean named(java.lang.Object obj, java.lang.String str) {
        return obj != null && obj.getClass().getName().equals(str);
    }

    private static void note(java.lang.String str) {
        io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.append("retire v5 " + str);
    }
}

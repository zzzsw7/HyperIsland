package io.github.hyperisland.xposed.hook.SystemUI.animation;

/* loaded from: /workspace/hyper_apk/classes5.dex */
public final class ExpandedLaunchAnimation {
    private static final java.lang.String ROOT = "miui.systemui.dynamicisland.";
    private static final java.util.Set<java.lang.Class<?>> INSTALLED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap());
    private static final java.util.Set<java.lang.Class<?>> HOST_INSTALLED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap());
    private static final java.util.Set<io.github.libxposed.api.XposedModule> REGISTERED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap());
    private static final java.util.Set<io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime> RUNTIMES = java.util.Collections.newSetFromMap(new java.util.WeakHashMap());
    private static final java.lang.ThreadLocal<io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Launch> ACTIVE_LAUNCH = new java.lang.ThreadLocal<>();

    private ExpandedLaunchAnimation() {
    }

    public static void init(io.github.libxposed.api.XposedModule xposedModule, java.lang.ClassLoader classLoader) {
        io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.init(xposedModule, classLoader);
        install(xposedModule, classLoader);
        synchronized (REGISTERED) {
            try {
                if (REGISTERED.size() < 16 && REGISTERED.add(xposedModule)) {
                    try {
                        java.lang.Class<?> cls = java.lang.Class.forName("io.github.hyperisland.xposed.utils.HookUtils");
                        java.lang.Object obj = cls.getField("INSTANCE").get(null);
                        for (java.lang.reflect.Method method : cls.getDeclaredMethods()) {
                            java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                            if (method.getName().equals("hookDynamicClassLoaders") && parameterTypes.length == 3 && parameterTypes[0] == io.github.libxposed.api.XposedModule.class && parameterTypes[1] == java.lang.ClassLoader.class && parameterTypes[2].isInterface()) {
                                final java.lang.ref.WeakReference weakReference = new java.lang.ref.WeakReference(xposedModule);
                                java.lang.Object newProxyInstance = java.lang.reflect.Proxy.newProxyInstance(parameterTypes[2].getClassLoader(), new java.lang.Class[]{parameterTypes[2]}, new java.lang.reflect.InvocationHandler() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation$$ExternalSyntheticLambda0
                                    @Override // java.lang.reflect.InvocationHandler
                                    public final java.lang.Object invoke(java.lang.Object obj2, java.lang.reflect.Method method2, java.lang.Object[] objArr) throws java.lang.Throwable {
                                        return io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.lambda$0(weakReference, obj2, method2, objArr);
                                    }
                                });
                                method.setAccessible(true);
                                method.invoke(obj, xposedModule, java.lang.ClassLoader.getSystemClassLoader(), newProxyInstance);
                                return;
                            }
                        }
                    } catch (java.lang.LinkageError | java.lang.ReflectiveOperationException | java.lang.RuntimeException e) {
                        io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.failure(e);
                    }
                }
            } finally {
            }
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
            return "ExpandedLaunchAnimation ready-loader callback";
        }
        io.github.libxposed.api.XposedModule xposedModule = (io.github.libxposed.api.XposedModule) weakReference.get();
        if (xposedModule != null && objArr != null && objArr.length == 1 && (objArr[0] instanceof java.lang.ClassLoader)) {
            install(xposedModule, (java.lang.ClassLoader) objArr[0]);
            return null;
        }
        return null;
    }

    public static void install(io.github.libxposed.api.XposedModule xposedModule, java.lang.ClassLoader classLoader) {
        java.lang.Class<?> cls;
        java.lang.reflect.Method method = null;
        io.github.hyperisland.xposed.hook.SystemUI.animation.SynchronousExit.install(xposedModule, classLoader);
        installHostFallback(xposedModule, classLoader);
        try {
            java.lang.Class<?> cls2 = java.lang.Class.forName("miui.systemui.dynamicisland.event.DynamicIslandEventCoordinator", false, classLoader);
            java.lang.reflect.Method declaredMethod = cls2.getDeclaredMethod("openApp", android.os.Bundle.class);
            java.lang.reflect.Method method2 = cls2.getMethod("getWindowView", new java.lang.Class[0]);
            java.lang.Class<?> returnType = method2.getReturnType();
            java.lang.reflect.Method method3 = cls2.getMethod("getExpandedStateHandler", new java.lang.Class[0]);
            java.lang.reflect.Method method4 = method3.getReturnType().getMethod("getCurrent", new java.lang.Class[0]);
            java.lang.Class<?> returnType2 = method4.getReturnType();
            java.lang.reflect.Method method5 = returnType2.getMethod("getCurrentIslandData", new java.lang.Class[0]);
            java.lang.reflect.Method method6 = returnType2.getMethod("getState", new java.lang.Class[0]);
            java.lang.reflect.Method method7 = returnType2.getMethod("getDynamicIslandEventCoordinator", new java.lang.Class[0]);
            java.lang.reflect.Method method8 = returnType.getMethod("getWindowViewController", new java.lang.Class[0]);
            java.lang.reflect.Method method9 = returnType.getMethod("isMediaApp", method5.getReturnType());
            java.lang.reflect.Method method10 = method8.getReturnType().getMethod("removeDynamicIslandView", java.lang.String.class, java.lang.Boolean.TYPE);
            java.lang.reflect.Method method11 = returnType.getMethod("getEventCoordinator", new java.lang.Class[0]);
            java.lang.reflect.Method method12 = returnType.getMethod("setEventCoordinator", cls2);
            java.lang.reflect.Method method13 = method7;
            io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime2 = new io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime(method2, method3, method4, method5, method6, method8, method10, method9);
            synchronized (INSTALLED) {
                try {
                    if (INSTALLED.size() < 16 && INSTALLED.add(cls2)) {
                        final io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtimeF1 = runtime2;
                        xposedModule.hook(declaredMethod).intercept(new io.github.libxposed.api.XposedInterface.Hooker() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation$$ExternalSyntheticLambda1
                            public final java.lang.Object intercept(io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
                                return io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.lambda$1(runtimeF1, chain);
                            }
                        });
                        synchronized (RUNTIMES) {
                            try {
                                if (RUNTIMES.size() >= 16) {
                                    RUNTIMES.remove(RUNTIMES.iterator().next());
                                }
                                RUNTIMES.add(runtime2);
                            } finally {
                            }
                        }
                        java.lang.reflect.Method[] declaredMethods = returnType2.getDeclaredMethods();
                        int length = declaredMethods.length;
                        int i = 0;
                        while (i < length) {
                            final io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime3 = runtime2;
                            java.lang.reflect.Method method14 = method11;
                            java.lang.reflect.Method method15 = declaredMethods[i];
                            if (!method15.getName().equals("handleOpenApp")) {
                                method = method13;
                            } else if (method15.getParameterCount() != 1) {
                                method = method13;
                            } else {
                                if (method15.getParameterTypes()[0] != android.service.notification.StatusBarNotification.class) {
                                    method = method13;
                                } else {
                                    final java.lang.reflect.Method methodFinal = method13;
                                    xposedModule.hook(method15).intercept(new io.github.libxposed.api.XposedInterface.Hooker() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation$$ExternalSyntheticLambda2
                                        public final java.lang.Object intercept(io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
                                            return io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.lambda$2(methodFinal, runtime3, chain);
                                        }
                                    });
                                }
                                i++;
                                runtime2 = runtime3;
                                method11 = method14;
                                method13 = method;
                            }
                            i++;
                            runtime2 = runtime3;
                            method11 = method14;
                            method13 = method;
                        }
                        final io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtimeF3 = runtime2;
                        xposedModule.hook(method12).intercept(new io.github.libxposed.api.XposedInterface.Hooker() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation$$ExternalSyntheticLambda3
                            public final java.lang.Object intercept(io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
                                return io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.lambda$3(runtimeF3, chain);
                            }
                        });
                        java.lang.reflect.Constructor<?>[] declaredConstructors = returnType.getDeclaredConstructors();
                        int length2 = declaredConstructors.length;
                        int i2 = 0;
                        final io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime4base = runtime2;
                        final java.lang.reflect.Method method16base = method11;
                        while (i2 < length2) {
                            final io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime4 = runtime4base;
                            final java.lang.reflect.Method method16 = method16base;
                            xposedModule.hook(declaredConstructors[i2]).intercept(new io.github.libxposed.api.XposedInterface.Hooker() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation$$ExternalSyntheticLambda4
                                public final java.lang.Object intercept(io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
                                    return io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.lambda$4(runtime4, method16, chain);
                                }
                            });
                            i2++;
                        }
                        try {
                            final io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime5 = runtime4base;
                            for (java.lang.reflect.Method method17 : java.lang.Class.forName("miui.systemui.util.FocusNotificationUtil", false, classLoader).getDeclaredMethods()) {
                                if (method17.getName().equals("onActionClick") && method17.getParameterCount() == 1 && ((cls = method17.getParameterTypes()[0]) == android.app.PendingIntent.class || cls == android.content.Intent.class)) {
                                    final io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtimeF5 = runtime5;
                                    xposedModule.hook(method17).intercept(new io.github.libxposed.api.XposedInterface.Hooker() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation$$ExternalSyntheticLambda5
                                        public final java.lang.Object intercept(io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
                                            return io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.lambda$5(runtimeF5, chain);
                                        }
                                    });
                                }
                            }
                        } catch (java.lang.LinkageError | java.lang.ReflectiveOperationException | java.lang.RuntimeException e) {
                        }
                    }
                } finally {
                }
            }
        } catch (java.lang.LinkageError | java.lang.ReflectiveOperationException | java.lang.RuntimeException e2) {
        }
    }

    static /* synthetic */ java.lang.Object lambda$1(io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime, io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
        java.lang.Object thisObject = chain.getThisObject();
        runtime.register(thisObject);
        io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Launch launch = ACTIVE_LAUNCH.get();
        ACTIVE_LAUNCH.set(new io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Launch(runtime, thisObject, chain.getArgs().get(0)));
        try {
            java.lang.Object proceed = chain.proceed();
            java.lang.ThreadLocal<io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Launch> threadLocal = ACTIVE_LAUNCH;
            if (launch == null) {
                threadLocal.remove();
            } else {
                threadLocal.set(launch);
            }
            return proceed;
        } catch (java.lang.Throwable th) {
            io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.failure(th);
            java.lang.ThreadLocal<io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Launch> threadLocal2 = ACTIVE_LAUNCH;
            if (launch == null) {
                threadLocal2.remove();
            } else {
                threadLocal2.set(launch);
            }
            throw th;
        }
    }

    static /* synthetic */ java.lang.Object lambda$2(java.lang.reflect.Method method, io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime, io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
        try {
            runtime.register(method.invoke(chain.getThisObject(), new java.lang.Object[0]));
        } catch (java.lang.ReflectiveOperationException | java.lang.RuntimeException e) {
            io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.failure(e);
        }
        return chain.proceed();
    }

    static /* synthetic */ java.lang.Object lambda$3(io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime, io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
        java.lang.Object proceed = chain.proceed();
        runtime.register(chain.getArgs().get(0));
        return proceed;
    }

    static /* synthetic */ java.lang.Object lambda$4(io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime, java.lang.reflect.Method method, io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
        java.lang.Object proceed = chain.proceed();
        try {
            runtime.register(method.invoke(chain.getThisObject(), new java.lang.Object[0]));
        } catch (java.lang.ReflectiveOperationException | java.lang.RuntimeException e) {
            io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.failure(e);
        }
        return proceed;
    }

    static /* synthetic */ java.lang.Object lambda$5(io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime, io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
        java.lang.Object obj = chain.getArgs().get(0);
        if (!(obj instanceof android.app.PendingIntent) || ((android.app.PendingIntent) obj).isActivity()) {
            runtime.retireAction(obj);
        }
        return chain.proceed();
    }

    private static void installHostFallback(io.github.libxposed.api.XposedModule xposedModule, java.lang.ClassLoader classLoader) {
        try {
            java.lang.Class<?> cls = java.lang.Class.forName("com.android.systemui.statusbar.notification.DynamicIslandWindowAnimController", false, classLoader);
            java.lang.reflect.Method declaredMethod = cls.getDeclaredMethod("openAppUseDefaultAnim", java.lang.String.class, android.app.PendingIntent.class);
            synchronized (HOST_INSTALLED) {
                if (HOST_INSTALLED.size() < 16 && HOST_INSTALLED.add(cls)) {
                    xposedModule.hook(declaredMethod).intercept(new io.github.libxposed.api.XposedInterface.Hooker() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation$$ExternalSyntheticLambda6
                        public final java.lang.Object intercept(io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
                            return io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.lambda$6(chain);
                        }
                    });
                }
            }
        } catch (java.lang.LinkageError | java.lang.ReflectiveOperationException | java.lang.RuntimeException th) {
            io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.failure(th);
        }
    }

    static /* synthetic */ java.lang.Object lambda$6(io.github.libxposed.api.XposedInterface.Chain chain) throws java.lang.Throwable {
        java.util.ArrayList arrayList;
        java.lang.Object obj = chain.getArgs().get(1);
        if ((obj instanceof android.app.PendingIntent) && ((android.app.PendingIntent) obj).isActivity()) {
            io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Launch launch = ACTIVE_LAUNCH.get();
            if (launch != null) {
                launch.runtime.retire(launch.coordinator, launch.target);
            } else {
                synchronized (RUNTIMES) {
                    try {
                        arrayList = new java.util.ArrayList(RUNTIMES);
                    } catch (java.lang.Throwable th) {
                        io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.failure(th);
                        throw th;
                    }
                }
                java.util.Iterator it = arrayList.iterator();
                while (it.hasNext() && !((io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime) it.next()).retireAction(obj)) {
                }
            }
        }
        return chain.proceed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class Launch {
        final java.lang.Object coordinator;
        final io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime;
        final java.lang.Object target;

        Launch(io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime runtime, java.lang.Object obj, java.lang.Object obj2) {
            this.runtime = runtime;
            this.coordinator = obj;
            this.target = obj2;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class Runtime {
        private final java.lang.reflect.Method getController;
        private final java.lang.reflect.Method getCurrent;
        private final java.lang.reflect.Method getData;
        private final java.lang.reflect.Method getHandler;
        private final java.lang.reflect.Method getState;
        private final java.lang.reflect.Method getWindow;
        private final java.lang.reflect.Method isMedia;
        private final java.lang.reflect.Method remove;
        private final java.util.Set<java.lang.Object> coordinators = java.util.Collections.newSetFromMap(new java.util.WeakHashMap());
        private final java.util.Map<java.lang.Object, java.lang.Long> requested = new java.util.WeakHashMap();

        Runtime(java.lang.reflect.Method method, java.lang.reflect.Method method2, java.lang.reflect.Method method3, java.lang.reflect.Method method4, java.lang.reflect.Method method5, java.lang.reflect.Method method6, java.lang.reflect.Method method7, java.lang.reflect.Method method8) {
            this.getWindow = method;
            this.getHandler = method2;
            this.getCurrent = method3;
            this.getData = method4;
            this.getState = method5;
            this.getController = method6;
            this.remove = method7;
            this.isMedia = method8;
        }

        void register(java.lang.Object obj) {
            if (obj == null) {
                return;
            }
            synchronized (this.coordinators) {
                try {
                    if (this.coordinators.contains(obj)) {
                        return;
                    }
                    if (this.coordinators.size() >= 8) {
                        this.coordinators.remove(this.coordinators.iterator().next());
                    }
                    this.coordinators.add(obj);
                } catch (java.lang.Throwable th) {
                    io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.failure(th);
                    throw th;
                }
            }
        }

        boolean retireAction(java.lang.Object obj) {
            java.util.ArrayList arrayList;
            synchronized (this.coordinators) {
                try {
                    arrayList = new java.util.ArrayList(this.coordinators);
                } catch (java.lang.Throwable th) {
                    io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.failure(th);
                    throw th;
                }
            }
            java.util.Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                if (retire(it.next(), obj)) {
                    return true;
                }
            }
            return false;
        }

        boolean retire(java.lang.Object obj, java.lang.Object obj2) {
            java.lang.Object invoke;
            io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.retireAttempt(this, obj, obj2);
            if (obj == null || android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
                io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.retireResult(false);
                return false;
            }
            try {
                java.lang.Object invoke2 = this.getHandler.invoke(obj, new java.lang.Object[0]);
                if (invoke2 != null) {
                    invoke = this.getCurrent.invoke(invoke2, new java.lang.Object[0]);
                } else {
                    invoke = null;
                }
                if ((invoke instanceof android.view.View) && ((android.view.View) invoke).isAttachedToWindow() && ((android.view.View) invoke).isShown()) {
                    java.lang.Object invoke3 = this.getState.invoke(invoke, new java.lang.Object[0]);
                    if (invoke3 != null && invoke3.getClass().getName().equals("miui.systemui.dynamicisland.event.DynamicIslandState$Expanded")) {
                        java.lang.Object invoke4 = this.getData.invoke(invoke, new java.lang.Object[0]);
                        if (invoke4 == null) {
                            io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.retireResult(false);
                            return false;
                        }
                        java.lang.Object invoke5 = this.getWindow.invoke(obj, new java.lang.Object[0]);
                        if (invoke5 != null && !java.lang.Boolean.TRUE.equals(this.isMedia.invoke(invoke5, invoke4))) {
                            android.os.Bundle bundle = (android.os.Bundle) invoke4.getClass().getMethod("getExtras", new java.lang.Class[0]).invoke(invoke4, new java.lang.Object[0]);
                            if (bundle != null && matches(bundle, obj2)) {
                                java.lang.String str = (java.lang.String) invoke4.getClass().getMethod("getKey", new java.lang.Class[0]).invoke(invoke4, new java.lang.Object[0]);
                                if (str != null && !str.isEmpty()) {
                                    final long elapsedRealtime = android.os.SystemClock.elapsedRealtime();
                                    synchronized (this.requested) {
                                        try {
                                            this.requested.entrySet().removeIf(new java.util.function.Predicate() { // from class: io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation$Runtime$$ExternalSyntheticLambda0
                                                @Override // java.util.function.Predicate
                                                public final boolean test(java.lang.Object obj3) {
                                                    return io.github.hyperisland.xposed.hook.SystemUI.animation.ExpandedLaunchAnimation.Runtime.lambda$0(elapsedRealtime, (java.util.Map.Entry) obj3);
                                                }
                                            });
                                            if (!this.requested.containsKey(invoke4) && this.requested.size() < 64) {
                                                this.requested.put(invoke4, java.lang.Long.valueOf(elapsedRealtime));
                                                io.github.hyperisland.xposed.hook.SystemUI.animation.SynchronousExit.prepare(invoke5, invoke4);
                                                java.lang.Object invoke6 = this.getController.invoke(invoke5, new java.lang.Object[0]);
                                                if (invoke6 != null) {
                                                    this.remove.invoke(invoke6, str, false);
                                                    io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.retireResult(true);
                                                    return true;
                                                }
                                                throw new java.lang.IllegalStateException("window unavailable");
                                            }
                                            io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.retireResult(false);
                                            return false;
                                        } finally {
                                        }
                                    }
                                }
                                io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.retireResult(false);
                                return false;
                            }
                            io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.retireResult(false);
                            return false;
                        }
                        io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.retireResult(false);
                        return false;
                    }
                    io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.retireResult(false);
                    return false;
                }
                io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.retireResult(false);
                return false;
            } catch (java.lang.ReflectiveOperationException | java.lang.RuntimeException th) {
                if (0 != 0) {
                    synchronized (this.requested) {
                        try {
                            this.requested.remove(null);
                        } finally {
                        }
                    }
                }
                io.github.hyperisland.xposed.hook.SystemUI.animation.DirectTraceFile.retireResult(false);
                return false;
            }
        }

        static /* synthetic */ boolean lambda$0(long j, java.util.Map.Entry entry) {
            return j - ((java.lang.Long) entry.getValue()).longValue() > 2000;
        }

        private static boolean matches(android.os.Bundle bundle, java.lang.Object obj) {
            android.service.notification.StatusBarNotification statusBarNotification = (android.service.notification.StatusBarNotification) bundle.getParcelable("miui.sbn", android.service.notification.StatusBarNotification.class);
            android.app.PendingIntent pendingIntent = (android.app.PendingIntent) bundle.getParcelable("miui.pending.intent", android.app.PendingIntent.class);
            if (pendingIntent == null && statusBarNotification != null && statusBarNotification.getNotification() != null) {
                pendingIntent = statusBarNotification.getNotification().contentIntent;
            }
            if (obj instanceof android.service.notification.StatusBarNotification) {
                return pendingIntent != null && pendingIntent.isActivity() && same(statusBarNotification, (android.service.notification.StatusBarNotification) obj);
            }
            if (obj instanceof android.os.Bundle) {
                android.os.Bundle bundle2 = (android.os.Bundle) obj;
                if (pendingIntent == null || !pendingIntent.isActivity()) {
                    return false;
                }
                android.service.notification.StatusBarNotification statusBarNotification2 = (android.service.notification.StatusBarNotification) bundle2.getParcelable("miui.sbn", android.service.notification.StatusBarNotification.class);
                android.app.PendingIntent pendingIntent2 = (android.app.PendingIntent) bundle2.getParcelable("miui.pending.intent", android.app.PendingIntent.class);
                return bundle2 == bundle || same(statusBarNotification, statusBarNotification2) || (pendingIntent2 != null && pendingIntent2.equals(pendingIntent));
            }
            if (obj instanceof android.app.PendingIntent) {
                android.app.PendingIntent pendingIntent3 = (android.app.PendingIntent) obj;
                if (!pendingIntent3.isActivity()) {
                    return false;
                }
                if (pendingIntent3.equals(pendingIntent)) {
                    return true;
                }
                if (pendingIntent != null && pendingIntent.isActivity() && bundle.getString("miui.pkg.name") != null && bundle.getString("miui.pkg.name").equals(pendingIntent3.getCreatorPackage())) {
                    if (sameUser(pendingIntent3, bundle.getInt("miui.user.id", statusBarNotification == null ? 0 : statusBarNotification.getUserId()))) {
                        return true;
                    }
                }
                return false;
            }
            if (!(obj instanceof android.content.Intent)) {
                return false;
            }
            android.content.Intent intent = (android.content.Intent) obj;
            java.lang.String str = intent.getComponent() == null ? intent.getPackage() : intent.getComponent().getPackageName();
            return str != null && str.equals(bundle.getString("miui.pkg.name")) && pendingIntent != null && pendingIntent.isActivity();
        }

        private static boolean same(android.service.notification.StatusBarNotification statusBarNotification, android.service.notification.StatusBarNotification statusBarNotification2) {
            return statusBarNotification != null && statusBarNotification2 != null && statusBarNotification.getKey().equals(statusBarNotification2.getKey()) && statusBarNotification.getPostTime() == statusBarNotification2.getPostTime() && statusBarNotification.getUid() == statusBarNotification2.getUid();
        }

        private static boolean sameUser(android.app.PendingIntent pendingIntent, int i) {
            try {
                android.os.UserHandle creatorUserHandle = pendingIntent.getCreatorUserHandle();
                if (creatorUserHandle != null) {
                    if (((java.lang.Number) creatorUserHandle.getClass().getMethod("getIdentifier", new java.lang.Class[0]).invoke(creatorUserHandle, new java.lang.Object[0])).intValue() == i) {
                        return true;
                    }
                }
                return false;
            } catch (java.lang.ReflectiveOperationException | java.lang.RuntimeException e) {
                io.github.hyperisland.xposed.hook.SystemUI.animation.LaunchTrace.failure(e);
                return false;
            }
        }
    }
}

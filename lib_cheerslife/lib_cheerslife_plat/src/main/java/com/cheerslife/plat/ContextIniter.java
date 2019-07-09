package com.cheerslife.plat;

import android.app.Application;
import android.content.Context;
import android.util.Log;

import com.cheerslife.plat.pojos.dictionary.ServerOpt;
import com.cheerslife.plat.service.CrashLogService;
import com.cheerslife.plat.service.PlatExecutorService;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.api.PreferenceUtils;
import com.cheerslife.utils.api.ResourcesUtils;
import com.cheerslife.utils.api.ToastUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import io.realm.Realm;
import io.realm.RealmConfiguration;
import io.realm.internal.async.RealmThreadPoolExecutor;

/**
 * Author:rent
 * date:2018/11/5
 * des: 平台框架容器
 */
public class ContextIniter {
    public static Context cx;

    public static void init(Application cx) {
        synchronized (ContextIniter.class) {
            if (ContextIniter.cx != null)
                return;
            ContextIniter.cx = cx;
        }
        ToastUtils.init(cx);
        ResourcesUtils.init(cx);
        PreferenceUtils.init(cx);
        CrashLogService.getInstance().init(cx);

        Realm.init(cx);
        RealmConfiguration realmConfig = new RealmConfiguration
                .Builder().deleteRealmIfMigrationNeeded().schemaVersion(1)
                .build();
        Realm.setDefaultConfiguration(realmConfig);
        Plat.getRealm();
        PlatExecutorService.newSingleThreadExecutor();

        try {
            Class executorClass = RealmThreadPoolExecutor.class;
//            Method calculateCorePoolSize = executorClass.getDeclaredMethod("calculateCorePoolSize");
//            calculateCorePoolSize.setAccessible(true);
//            int corecpu = (int) calculateCorePoolSize.invoke(RealmThreadPoolExecutor.class);
//            calculateCorePoolSize.setAccessible(false);
            Constructor constructor = executorClass.getDeclaredConstructor(int.class, int.class);
            constructor.setAccessible(true);
            RealmThreadPoolExecutor realmThreadPoolExecutor = (RealmThreadPoolExecutor) constructor.newInstance(5, 10);
            constructor.setAccessible(false);

            Field field = Realm.class.getSuperclass().getDeclaredField("asyncTaskExecutor");
            field.setAccessible(true);
            field.set(Realm.class, realmThreadPoolExecutor);
            field.setAccessible(false);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (InstantiationException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }
    }
}

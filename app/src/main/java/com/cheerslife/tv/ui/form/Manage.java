package com.cheerslife.tv.ui.form;

import android.app.AlarmManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.icu.util.TimeZone;
import android.os.Build;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.support.v7.app.AppCompatActivity;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.lib_common.view.CircleTextView;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Wave;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.tv.R;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.cheerslife.utils.third.QRCodeUtil;
import com.google.common.collect.Lists;

import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.logging.ConsoleHandler;
import java.util.logging.Handler;

import am.widget.wraplayout.WrapLayout;
import io.realm.ImportFlag;
import io.realm.OrderedCollectionChangeSet;
import io.realm.OrderedRealmCollectionChangeListener;
import io.realm.Realm;
import io.realm.RealmObject;
import io.realm.RealmResults;

/**
 * Author:rent
 * date:2018/12/20
 * des:
 */
public class Manage extends com.cheerslife.lib_common.Manage {
    public static final String TAG = "Manage";
    static RealmResults<P_Wave> realmResults;
}

package com.cheerslife.lib_common;

import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.api.TimeUtils;

import java.util.Calendar;

/**
 * Author:rent
 * date:2019/1/28
 * des:
 */
public class Manage {
    static short Old_Minute = -1;

    private static int times = 0;

    //定时轮询刷新数据
    public static void refreshData(long[] lastTimes) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(TimeUtils.getNowTime());
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);
        if (Old_Minute == -1) {
            Old_Minute = (short) minute;
            lastTimes[0] = calendar.getTimeInMillis();
        }
        if (minute != Old_Minute && calendar.getTimeInMillis() - lastTimes[0] > 15 * 1000) {
            lastTimes[0] = calendar.getTimeInMillis();
            if (hour == 0 && minute == 0) {
                RestfulService.Init_Request_Url.clear();
            }
            Old_Minute = (short) minute;
            times++;
            if (Plat.IsResume) {
                HttpRestCloudService.ModelHttp.refresh();
            } else {
                if (times > 4) {
                    times = 0;
                    HttpRestCloudService.ModelHttp.refresh();
                }
            }
        }
    }

}

package com.cheerslife.lib_common;

/**
 * Author:rent
 * date:2018/11/3
 * des:
 */
public class Event {

    /**
     * app启动成功与否的问题
     */
    public static class AppHttpDataInitErrorEvent {
        public boolean isSuccess;

        public AppHttpDataInitErrorEvent(boolean isSuc) {
            isSuccess = isSuc;
        }
    }

    public static class AppInitEvent {

        public AppInitEvent() {
        }
    }

    public static class HttpRefreshEvent {
        public HttpRefreshEvent() {
        }
    }

    //床头屏挂电话
    public static class HungUpEvent {
        public HungUpEvent( ) {
        }
    }

    /**
     * 返回主页
     */
    public static class ReturnEvent {

    }

    /**
     * 秒定时
     */
    public static class DateTimeEvent {
        public DateTimeEvent(String time) {
            this.time = time;
        }

        public String time;
    }


    //打开灯
    public static class GreenLampEvent {
        public boolean isOpen;
        public GreenLampEvent(boolean isOpen) {
            this.isOpen = isOpen;
        }
    }

    /**
     * 分钟定时
     */
    public static class MinuteTimeEvent {
        public MinuteTimeEvent(String time) {
            this.time = time;
        }

        public String time;
    }

    public static class PatientInfoAndPatientEvent{

    }

    public static class DoorInfoAndDoorEvent{

    }



}

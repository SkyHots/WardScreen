package com.cheerslife.events;

/**
 * Author:rent
 * date:2018/12/20
 * des:
 */
public class Event {

    /**首页显示隐藏事件
     * */
    public static class HomePageEvent {
        public boolean isHomePage;

        public HomePageEvent(boolean isHomePage) {
            this.isHomePage = isHomePage;
        }
    }
}

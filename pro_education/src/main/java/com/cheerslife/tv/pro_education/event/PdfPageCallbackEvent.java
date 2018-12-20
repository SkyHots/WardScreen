package com.cheerslife.tv.pro_education.event;

public class PdfPageCallbackEvent {
    private int pageIndex;

    public PdfPageCallbackEvent(int pageIndex) {
        this.pageIndex = pageIndex;
    }

    public int getPageIndex() {
        return pageIndex;
    }
}

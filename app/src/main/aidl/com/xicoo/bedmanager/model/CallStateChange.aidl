package com.xicoo.bedmanager.model;

interface CallStateChange {
    oneway void onKey();
    oneway void onCallSpeaking();
    oneway void onCallFinished();
    oneway void onCallRinging();
}

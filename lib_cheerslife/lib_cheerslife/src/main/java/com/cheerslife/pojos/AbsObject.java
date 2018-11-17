package com.cheerslife.pojos;

import android.content.Context;

import com.cheerslife.interfaces.IDispose;
import com.cheerslife.interfaces.Initialization;
import com.cheerslife.utils.third.EventUtils;


abstract public class AbsObject implements Initialization, IDispose {
	protected Context cx;
	protected Object[] params;

	@Override
	public void dispose() {
	}

	@Override
	public void init(Context cx, Object... params) {
		this.cx = cx;
		this.params = params;
	}

	protected void postEvent(Object event) {
		EventUtils.postEvent(event);
	}

}

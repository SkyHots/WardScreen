package com.cheerslife.ui.interfaces;


import android.content.Context;

import com.cheerslife.ui.pojos.IMenuListener;
import com.cheerslife.ui.service.UIService;
/**
 * Author:rent
 * date:2018/11/9
 * des:
 */
public class DefaultMenuListener implements IMenuListener {

	private static DefaultMenuListener instance = new DefaultMenuListener();

	synchronized public static DefaultMenuListener getInstance() {
		return instance;
	}

	private DefaultMenuListener() {
	}

	@Override
	public void onMenuClick(Context cx, String menuKey) {

		String pageKey = menuKey;
		UIService.getInstance().postPage(pageKey, null);
	}

}

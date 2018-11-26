package com.cheerslife.lib_common.skin.callback;

/**
 * Author:rent
 * date:2018/11/1
 * des:
 */
public interface ISkinChangingCallback
{
    void onStart();

    void onError(Exception e);

    void onComplete();

    public static DefaultSkinChangingCallback DEFAULT_SKIN_CHANGING_CALLBACK = new DefaultSkinChangingCallback();

    public class DefaultSkinChangingCallback implements ISkinChangingCallback
    {
        @Override
        public void onStart()
        {

        }

        @Override
        public void onError(Exception e)
        {

        }

        @Override
        public void onComplete()
        {

        }
    }

}

package debug;


import android.arch.lifecycle.ViewModelProviders;
import android.os.Bundle;

import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.lib_common.viewmodel.TitleDateViewModel;

public class MainActivity extends BaseActivity {
    static final String FORM_KEY = "NurseForm";

    @Override
    protected String createFormKey() {
        return FORM_KEY;
    }



    @Override
    protected void init() {
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
}

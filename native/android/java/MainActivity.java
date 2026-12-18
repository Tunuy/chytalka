package com.tunuy.chytalka;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onPause() {
        super.onPause();
        ChytalkaWidget.refreshAll(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        ChytalkaWidget.refreshAll(this);
    }
}

package id.mabar.rcadventure;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import com.google.androidbrowserhelper.trusted.LauncherActivity;
import com.google.androidbrowserhelper.trusted.TwaLauncher;

public class ChromeLauncherActivity extends LauncherActivity {

    private static final String CHROME_PACKAGE = "com.android.chrome";
    private static final String ACTION_CUSTOM_TABS_CONNECTION =
            "android.support.customtabs.action.CustomTabsService";

    @Override
    protected TwaLauncher createTwaLauncher() {
        if (isChromeCustomTabsAvailable()) {
            return new TwaLauncher(this, CHROME_PACKAGE);
        }
        return super.createTwaLauncher();
    }

    private boolean isChromeCustomTabsAvailable() {
        Intent serviceIntent = new Intent(ACTION_CUSTOM_TABS_CONNECTION);
        serviceIntent.setPackage(CHROME_PACKAGE);
        ResolveInfo resolveInfo = getPackageManager()
                .resolveService(serviceIntent, PackageManager.MATCH_DEFAULT_ONLY);
        return resolveInfo != null;
    }
}

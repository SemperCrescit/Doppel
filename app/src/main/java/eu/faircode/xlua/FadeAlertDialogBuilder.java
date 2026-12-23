package eu.faircode.xlua;

import android.content.Context;
import android.view.Window;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Material dialog construction with an opt-in, native text-only visual treatment. */
public class FadeAlertDialogBuilder extends MaterialAlertDialogBuilder {
    public FadeAlertDialogBuilder(Context context) {
        super(context);
    }

    public FadeAlertDialogBuilder(Context context, int overrideThemeResId) {
        super(context, overrideThemeResId);
    }

    @Override
    public AlertDialog create() {
        AlertDialog dialog = super.create();
        // Inflate AlertController's views before visiting them. This neither shows
        // the dialog nor replaces listeners, window configuration or return types.
        dialog.create();
        Window window = dialog.getWindow();
        if (window != null) {
            FadeTextView.install(window.getDecorView());
            // List/adapter children may not exist until the first layout. A posted
            // second visit preserves the caller's own OnShowListener unchanged.
            window.getDecorView().post(() -> FadeTextView.install(window.getDecorView()));
        }
        return dialog;
    }
}

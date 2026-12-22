package oday.alqarra.gazapos_odayalqarra;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PinActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable lockoutUpdater = this::updateLockout;
    private PinManager pinManager;
    private EditText pinInput;
    private EditText confirmationInput;
    private TextView statusView;
    private Button submitButton;
    private boolean creatingPin;
    private boolean showingLockout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_GazaPOS_OdayAlqarra);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin);

        pinManager = new PinManager(this);
        pinInput = findViewById(R.id.pin_input);
        confirmationInput = findViewById(R.id.pin_confirmation);
        statusView = findViewById(R.id.pin_status);
        submitButton = findViewById(R.id.pin_submit);
        pinInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        confirmationInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});

        creatingPin = !pinManager.hasPin();
        confirmationInput.setVisibility(creatingPin ? View.VISIBLE : View.GONE);
        ((TextView) findViewById(R.id.pin_title)).setText(
                creatingPin ? R.string.pin_create_title : R.string.pin_enter_title);
        submitButton.setOnClickListener(view -> submitPin());
        updateLockout();
    }

    private void submitPin() {
        String pin = pinInput.getText().toString();
        if (!pin.matches("[0-9]{4}")) {
            statusView.setText(R.string.pin_invalid);
            return;
        }

        try {
            if (creatingPin) {
                String confirmation = confirmationInput.getText().toString();
                if (!pin.equals(confirmation)) {
                    statusView.setText(R.string.pin_mismatch);
                    return;
                }
                pinManager.savePin(pin);
            } else {
                if (pinManager.getLockoutRemainingMillis() > 0) {
                    updateLockout();
                    return;
                }
                if (!pinManager.verifyPin(pin)) {
                    int remaining = pinManager.recordFailedAttempt();
                    if (remaining == 0) {
                        updateLockout();
                    } else {
                        statusView.setText(getString(R.string.pin_wrong, remaining));
                    }
                    pinInput.setText("");
                    return;
                }
                pinManager.resetFailedAttempts();
            }
            pinInput.setText("");
            confirmationInput.setText("");
            openMainScreen();
        } catch (IllegalStateException exception) {
            statusView.setText(R.string.pin_unavailable);
        }
    }

    private void openMainScreen() {
        PinManager.grantSessionUnlock();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void updateLockout() {
        long remaining = pinManager.getLockoutRemainingMillis();
        if (remaining <= 0) {
            submitButton.setEnabled(true);
            if (statusView != null && showingLockout) {
                statusView.setText("");
            }
            showingLockout = false;
            return;
        }
        showingLockout = true;
        submitButton.setEnabled(false);
        long seconds = (remaining + 999) / 1000;
        statusView.setText(getString(R.string.pin_locked, seconds));
        handler.removeCallbacks(lockoutUpdater);
        handler.postDelayed(lockoutUpdater, Math.min(1000, remaining));
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(lockoutUpdater);
        super.onDestroy();
    }
}

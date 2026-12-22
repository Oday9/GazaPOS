package oday.alqarra.gazapos_odayalqarra;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import oday.alqarra.gazapos_odayalqarra.data.PosRepository;

public class MainActivity extends AppCompatActivity {
    private PosRepository repository;
    private TextView statusView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        statusView = new TextView(this);
        statusView.setGravity(Gravity.CENTER);
        statusView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        statusView.setTextSize(20);
        statusView.setText(R.string.app_name);
        setContentView(statusView, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        repository = new PosRepository(getApplicationContext());
        repository.getCategories().observe(this, categories ->
                statusView.setText(getString(R.string.phase1_database_ready, categories.size())));
        repository.getDatabaseErrors().observe(this, error -> {
            if (error != null) {
                statusView.setText(getString(R.string.phase1_database_error, error));
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (repository != null) {
            repository.close();
        }
        super.onDestroy();
    }
}

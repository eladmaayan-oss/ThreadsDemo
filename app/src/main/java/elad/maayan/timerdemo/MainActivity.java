package elad.maayan.timerdemo;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private Handler handler;
    private TextView tvTimer, tvCounter;
    private Button btnStart;
    int counter = 0;
    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTimer = findViewById(R.id.tvTimer);
        tvCounter = findViewById(R.id.tvCounter);
        btnStart = findViewById(R.id.btnStart);

        btnStart.setOnClickListener(v -> {
            if (!isRunning) {
                Toast.makeText(this, "מתחיל ספירה...", Toast.LENGTH_SHORT).show();
                isRunning = true;

                startCountdownHandler();


            }
        });
    }

    private void startCountdownHandler() {
        counter = 10;
        handler = new Handler();
        isRunning = true;
        tvTimer.setText("Countdown: " + counter);

        Runnable countdownRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isRunning) return;

                if (counter <= 0) {
                    tvTimer.setText("Boom! 💥 (0)");
                    isRunning = false;
                    return; // Stop the loop here
                }
                counter--;

                tvTimer.setText("Countdown: " + counter);

                handler.postDelayed(this, 1000);
            }
        };

        // Start the first tick after 1 second (or immediately if you prefer)
        handler.postDelayed(countdownRunnable, 1000);
    }

}

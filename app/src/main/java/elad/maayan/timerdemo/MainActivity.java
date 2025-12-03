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
//                startTimerWithAnimation_BROKEN();
                // *** הדרך הלא נכונה (ללא Threads) ***

                startTimerWithAnimation();
                // הרצת הפונקציה הזו תגרום לקיפאון מוחלט של האפליקציה!
//                startTimerBadWay();

                // *** הדרך הנכונה (עם Threads) - בטל הערה כדי לתקן ***
//                 startTimerGoodWay();
            }
        });
    }

    private void startTimerWithAnimation_BROKEN() {
        isRunning = true;

        for (int i = 1; i <= 10; i++) {
            // פקודת האנימציה רק "רושמת בקשה" לאנימציה וממשיכה מיד לשורה הבאה!
            // היא לא עוצרת את הקוד כמו Thread.sleep.
            tvTimer.animate()
                    .alpha(0.5f)      // סתם אפקט
                    .setDuration(1000); // משך שנייה

            // עדכון המונה
            counter = i;
            tvTimer.setText("שניות: " + counter);

            // לוג לראות שזה קורה מיידית
            Log.d("TimerError", "Loop index: " + i);
        }

        // המשתמש יראה ישר "סיימנו" עוד לפני שהאנימציה הראשונה התחילה ויזואלית
        tvTimer.setText("סיימנו !");
        isRunning = false;
    }

    private void startTimerWithAnimation() {
        // קוראים לפונקציה הרקורסיבית בפעם הראשונה
        runOneSecondAnimation();
    }

    private void runOneSecondAnimation() {
        // בדיקת תנאי עצירה (למשל עד 10)
        if (counter >= 10 || !isRunning) {
            tvTimer.setText("סיימנו!");
            isRunning = false;
            return;
        }

        // שימוש ב-animate כדי "למשוך זמן" של שנייה
        tvTimer.animate()
                .alpha(1f) // שינוי דמה (לא באמת משנה כלום אם זה כבר 1)
                .setDuration(1000) // משך הזמן: שנייה אחת
                .withEndAction(new Runnable() { // מה קורה כשנגמרה השנייה?
                    @Override
                    public void run() {
                        // 1. מעדכנים לוגיקה
                        counter++;
                        // 2. מעדכנים תצוגה
                        tvTimer.setText("שניות: " + counter);

                        // 3. קוראים לפונקציה שוב (רקורסיה) לשנייה הבאה
                        runOneSecondAnimation();
                    }
                })
                .start();
    }
    private Handler handler = new Handler();

    private void startCountdownHandler() {
        // Set initial state
        counter = 10;
        isRunning = true;
        tvTimer.setText("Countdown: " + counter);

        Runnable countdownRunnable = new Runnable() {
            @Override
            public void run() {
                // 1. Check if we should stop (if manually stopped or reached 0)
                if (!isRunning) return;

                if (counter <= 0) {
                    tvTimer.setText("Boom! 💥 (0)");
                    isRunning = false;
                    return; // Stop the loop here
                }
                counter--;

                tvTimer.setText("Countdown: " + counter);

                // 4. Schedule the next run in 1000ms (Recursion-like loop)
                handler.postDelayed(this, 1000);
            }
        };

        // Start the first tick after 1 second (or immediately if you prefer)
        handler.postDelayed(countdownRunnable, 1000);
    }

    /**
     * ❌ הדרך הגרועה: הרצת לולאה כבדה ב-Main Thread (UI Thread).
     * התוצאה:
     * 1. הכפתור נשאר "לחוץ" ולא משתחרר.
     * 2. שום דבר לא מתעדכן במסך (הטקסט לא משתנה).
     * 3. אם מנסים ללחוץ על משהו אחר, האפליקציה קורסת עם הודעת "Application Not Responding" (ANR).
     */
    private void startTimerBadWay() {
        for (int i = 1; i <= 10; i++) {
            try {
                tvCounter.setText(""+counter);
                // הדמייה של עבודה קשה (המתנה של שנייה)
                Thread.sleep(1000);
                counter++;
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // ניסיון (כושל) לעדכן את המסך
            // למרות שאנחנו משנים את הטקסט, המשתמש לא יראה כלום
            // כי ה-UI Thread עסוק בשינה ולא פנוי לצייר את המסך מחדש!
            int finalI = i;
            tvTimer.setText("שניות: " + finalI);
            Log.d("Timer", "Seconds: " + i);
        }
        tvTimer.setText("סיימנו (בדרך הקשה)!");
        isRunning = false;

    }


    /**
     * ✅ הדרך הנכונה: שימוש ב-Thread נפרד לעבודה הכבדה.
     * ה-UI נשאר משוחרר ומגיב, והמסך מתעדכן בזמן אמת.
     */

    private void startTimerGoodWay() {
        // יצירת Thread חדש שירוץ במקביל
        new Thread(new Runnable() {
            @Override
            public void run() {
                // הקוד כאן רץ ברקע (Background Thread)
                for (int i = 1; i <= 10; i++) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    // אי אפשר לעדכן UI ישירות מ-Thread נפרד!
                    // חייבים לחזור ל-Main Thread בשביל זה:
                    int finalI = i;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvTimer.setText("שניות: " + finalI);
                        }
                    });
                }

                // עדכון סופי ב-UI Thread
                runOnUiThread(() -> {
                    tvTimer.setText("סיימנו (בדרך הנכונה)!");
                    isRunning = false;
                });
            }
        }).start(); // לא לשכוח להפעיל את ה-Thread!
    }

}

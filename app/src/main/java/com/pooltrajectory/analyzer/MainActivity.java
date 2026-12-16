package com.pooltrajectory.analyzer;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.view.MotionEvent;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new PoolView());
    }

    class PoolView extends View {

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float targetX = 700;
        float targetY = 400;

        PoolView() {
            super(MainActivity.this);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            canvas.drawColor(Color.rgb(25, 25, 25));

            float left = 30;
            float top = 150;
            float right = getWidth() - 30;
            float bottom = getHeight() - 80;

            paint.setColor(Color.rgb(20, 110, 65));
            canvas.drawRect(left, top, right, bottom, paint);

            paint.setColor(Color.BLACK);
            float r = 22;

            canvas.drawCircle(left, top, r, paint);
            canvas.drawCircle(right, top, r, paint);
            canvas.drawCircle(left, bottom, r, paint);
            canvas.drawCircle(right, bottom, r, paint);
            canvas.drawCircle((left + right) / 2, top, r, paint);
            canvas.drawCircle((left + right) / 2, bottom, r, paint);

            float cueX = getWidth() * 0.30f;
            float cueY = getHeight() * 0.55f;

            paint.setColor(Color.WHITE);
            canvas.drawCircle(cueX, cueY, 13, paint);

            paint.setColor(Color.YELLOW);
            canvas.drawCircle(targetX, targetY, 13, paint);

            paint.setColor(Color.RED);
            paint.setStrokeWidth(4);
            canvas.drawLine(cueX, cueY, targetX, targetY, paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(32);
            canvas.drawText("POOL TRAJECTORY ANALYZER", 25, 65, paint);

            paint.setTextSize(22);
            canvas.drawText("Toque na mesa para escolher o alvo", 25, 110, paint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                targetX = event.getX();
                targetY = event.getY();
                invalidate();
                return true;
            }
            return true;
        }
    }
        }

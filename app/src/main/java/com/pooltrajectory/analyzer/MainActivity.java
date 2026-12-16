
package com.pooltrajectory.analyzer;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.MotionEvent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.DashPathEffect;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new PoolView());
    }

    class PoolView extends View {

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float targetX = 0.70f;
        float targetY = 0.55f;

        PoolView() {
            super(MainActivity.this);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            canvas.drawColor(Color.rgb(25, 25, 25));

            float left = 30;
            float top = 160;
            float right = getWidth() - 30;
            float bottom = getHeight() - 70;

            float w = right - left;
            float h = bottom - top;

            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(20, 110, 65));
            canvas.drawRect(left, top, right, bottom, p);

            // Bordas da mesa
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(12);
            p.setColor(Color.rgb(115, 70, 35));
            canvas.drawRect(left, top, right, bottom, p);

            p.setStyle(Paint.Style.FILL);

            // Seis caçapas: quatro cantos e duas laterais centrais
            p.setColor(Color.BLACK);
            float r = 24;

            canvas.drawCircle(left, top, r, p);
            canvas.drawCircle(right, top, r, p);
            canvas.drawCircle(left, bottom, r, p);
            canvas.drawCircle(right, bottom, r, p);

            canvas.drawCircle(left, (top + bottom) / 2, r, p);
            canvas.drawCircle(right, (top + bottom) / 2, r, p);

            // Bola branca
            float cueX = left + w * 0.28f;
            float cueY = top + h * 0.55f;

            p.setColor(Color.WHITE);
            canvas.drawCircle(cueX, cueY, 14, p);

            // Alvo escolhido pelo toque
            float tx = left + targetX * w;
            float ty = top + targetY * h;

            p.setColor(Color.YELLOW);
            canvas.drawCircle(tx, ty, 14, p);

            // Linha principal da tacada
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(4);
            p.setColor(Color.RED);
            canvas.drawLine(cueX, cueY, tx, ty, p);

            // Continuação pontilhada após o alvo
            float dx = tx - cueX;
            float dy = ty - cueY;
            float length = (float) Math.sqrt(dx * dx + dy * dy);

            if (length > 1) {
                dx /= length;
                dy /= length;

                p.setColor(Color.YELLOW);
                p.setStrokeWidth(3);
                p.setPathEffect(new DashPathEffect(
                    new float[]{12, 10}, 0));

                float[] hit = nextWall(tx, ty, dx, dy,
                    left, top, right, bottom);

                canvas.drawLine(tx, ty, hit[0], hit[1], p);

                // Trajetória depois de bater na tabela
                float reflectedX = dx;
                float reflectedY = dy;

                if (hit[0] <= left + 1 || hit[0] >= right - 1) {
                    reflectedX = -dx;
                } else {
                    reflectedY = -dy;
                }

                float[] second = nextWall(
                    hit[0], hit[1],
                    reflectedX, reflectedY,
                    left, top, right, bottom
                );

                p.setColor(Color.CYAN);
                canvas.drawLine(
                    hit[0], hit[1],
                    second[0], second[1], p
                );

                p.setPathEffect(null);
            }

            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.WHITE);
            p.setTextSize(27);
            canvas.drawText("POOL TRAJECTORY ANALYZER", 25, 55, p);

            p.setTextSize(19);
            canvas.drawText("Toque na mesa para escolher o alvo", 25, 105, p);

            p.setTextSize(16);
            canvas.drawText("Vermelho: tacada", 25, 130, p);
            canvas.drawText("Amarelo: continuacao", 220, 130, p);
            canvas.drawText("Azul: ricochete simulado", 25, getHeight() - 25, p);
        }

        private float[] nextWall(
            float x, float y, float dx, float dy,
            float left, float top, float right, float bottom
        ) {
            float t = Float.MAX_VALUE;

            if (dx > 0) t = Math.min(t, (right - x) / dx);
            if (dx < 0) t = Math.min(t, (left - x) / dx);
            if (dy > 0) t = Math.min(t, (bottom - y) / dy);
            if (dy < 0) t = Math.min(t, (top - y) / dy);

            if (t == Float.MAX_VALUE || t < 0) t = 0;

            return new float[]{x + dx * t, y + dy * t};
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                float left = 30;
                float top = 160;
                float right = getWidth() - 30;
                float bottom = getHeight() - 70;

                targetX = (event.getX() - left) / (right - left);
                targetY = (event.getY() - top) / (bottom - top);

                targetX = Math.max(0, Math.min(1, targetX));
                targetY = Math.max(0, Math.min(1, targetY));

                invalidate();
                return true;
            }
            return true;
        }
    }
}

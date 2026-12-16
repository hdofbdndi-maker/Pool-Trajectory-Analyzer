
package com.pooltrajectory.analyzer;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.provider.Settings;
import android.net.Uri;
import android.os.Build;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int REQUEST_CAPTURE = 1001;
private boolean waitingForOverlayPermission = false;
    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(12, 24, 19));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(18), dp(14), dp(12));

        TextView title = new TextView(this);
        title.setText("POOL TRAJECTORY ANALYZER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Análise e treino de trajetórias");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(5), 0, dp(12));

        content.addView(title);
        content.addView(subtitle);

        TableView table = new TableView();
        content.addView(table, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12), dp(12), dp(12), dp(12));
        panel.setBackground(roundBackground(
                Color.rgb(24, 35, 31),
                dp(16),
                Color.rgb(190, 151, 65)));

        TextView panelTitle = new TextView(this);
        panelTitle.setText("FERRAMENTAS");
        panelTitle.setTextColor(Color.WHITE);
        panelTitle.setTextSize(15);
        panelTitle.setTypeface(null, Typeface.BOLD);
        panelTitle.setGravity(Gravity.CENTER);
        panelTitle.setPadding(0, 0, 0, dp(8));
        panel.addView(panelTitle);

        addTool(panel, "Linha estendida");
        addTool(panel, "Ponto de parada");
        addTool(panel, "Analisar possível tacada");
        addTool(panel, "Força e efeito");
        addTool(panel, "Ativar bola flutuante");
        addTool(panel, "Compartilhar tela com o app");

        Button stopButton = new Button(this);
        stopButton.setText("Parar compartilhamento");
        stopButton.setTextSize(12);
        stopButton.setAllCaps(false);
        stopButton.setTextColor(Color.WHITE);
        stopButton.setBackground(roundBackground(
                Color.rgb(110, 45, 40), dp(10),
                Color.rgb(170, 85, 75)));

        panel.addView(stopButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

        stopButton.setOnClickListener(v -> {
            stopService(new Intent(
                    MainActivity.this,
                    ScreenCaptureService.class));

            Toast.makeText(this,
                    "Compartilhamento encerrado",
                    Toast.LENGTH_SHORT).show();
        });

        FrameLayout.LayoutParams panelParams =
                new FrameLayout.LayoutParams(
                        dp(235),
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM | Gravity.END);

        panelParams.setMargins(dp(10), dp(10), dp(12), dp(88));
        root.addView(panel, panelParams);
        panel.setVisibility(View.GONE);

        EightBallButton ballButton = new EightBallButton();

        FrameLayout.LayoutParams ballParams =
                new FrameLayout.LayoutParams(
                        dp(62), dp(62),
                        Gravity.BOTTOM | Gravity.END);

        ballParams.setMargins(dp(10), dp(10), dp(14), dp(16));
        root.addView(ballButton, ballParams);

        ballButton.setOnClickListener(v -> {
            panel.setVisibility(
                    panel.getVisibility() == View.VISIBLE
                            ? View.GONE : View.VISIBLE);
        });

        setContentView(root);
    }

    private void requestScreenCapture() {

        MediaProjectionManager manager =
                (MediaProjectionManager)
                getSystemService(MEDIA_PROJECTION_SERVICE);

        startActivityForResult(
                manager.createScreenCaptureIntent(),
                REQUEST_CAPTURE
        );
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CAPTURE) {

            if (resultCode == RESULT_OK && data != null) {

                Intent serviceIntent =
                        new Intent(this, ScreenCaptureService.class);

                serviceIntent.putExtra("resultCode", resultCode);
                serviceIntent.putExtra("permissionData", data);

                try {
                    if (android.os.Build.VERSION.SDK_INT >= 26) {
                        startForegroundService(serviceIntent);
                    } else {
                        startService(serviceIntent);
                    }

                    Toast.makeText(this,
                            "Compartilhamento autorizado",
                            Toast.LENGTH_LONG).show();

                } catch (Exception e) {
                    Toast.makeText(this,
                            "Não foi possível iniciar a captura",
                            Toast.LENGTH_LONG).show();
                }

            } else {
                Toast.makeText(this,
                        "Compartilhamento cancelado",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private GradientDrawable roundBackground(
            int color, int radius, int stroke) {

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        shape.setStroke(dp(1), stroke);
        return shape;
    }

    private void addTool(LinearLayout panel, String name) {

        Button button = new Button(this);
        button.setText(name);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackground(roundBackground(
                Color.rgb(39, 70, 54),
                dp(10),
                Color.rgb(90, 125, 95)));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(44));

        params.setMargins(0, dp(3), 0, dp(3));
        panel.addView(button, params);

        button.setOnClickListener(v -> {
            if (name.equals("Compartilhar tela com o app")) {
    requestScreenCapture();

} else if (name.equals("Ativar bola flutuante")) {

    if (Build.VERSION.SDK_INT >= 23
            && !Settings.canDrawOverlays(this)) {

        waitingForOverlayPermission = true;

        Intent permissionIntent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));

        startActivity(permissionIntent);

    } else {
        startFloatingBall();
    }

} else {
                Toast.makeText(this,
                        name + ": ferramenta em desenvolvimento",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private class EightBallButton extends View {

        private final Paint paint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        EightBallButton() {
            super(MainActivity.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            setContentDescription("Abrir ou fechar ferramentas");
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float r = Math.min(cx, cy) - dp(5);

            paint.setColor(Color.rgb(185, 139, 49));
            canvas.drawCircle(cx, cy, r + dp(3), paint);

            paint.setShader(new RadialGradient(
                    cx - r * 0.3f, cy - r * 0.35f,
                    r * 1.5f,
                    new int[]{
                            Color.rgb(75, 75, 75),
                            Color.rgb(20, 20, 20),
                            Color.BLACK
                    },
                    null,
                    Shader.TileMode.CLAMP));

            canvas.drawCircle(cx, cy, r, paint);
            paint.setShader(null);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1.5f));
            paint.setColor(Color.rgb(224, 190, 105));
            canvas.drawCircle(cx, cy, r - dp(2), paint);
            paint.setStyle(Paint.Style.FILL);

            paint.setColor(Color.WHITE);
            canvas.drawCircle(cx, cy, r * 0.43f, paint);

            paint.setColor(Color.BLACK);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.create(
                    "sans-serif-black", Typeface.BOLD));
            paint.setTextSize(r * 0.55f);
            canvas.drawText("8", cx, cy + r * 0.19f, paint);

            paint.setColor(Color.rgb(224, 190, 105));
            canvas.drawCircle(cx, cy - r * 0.72f, dp(2), paint);
            canvas.drawCircle(cx, cy + r * 0.72f, dp(2), paint);
        }
    }

    private class TableView extends View {

        private final Paint paint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        TableView() {
            super(MainActivity.this);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float w = getWidth();
            float h = getHeight();

            float tableW = w * 0.92f;
            float tableH = tableW * 0.56f;

            if (tableH > h * 0.72f) {
                tableH = h * 0.72f;
                tableW = tableH / 0.56f;
            }

            float left = (w - tableW) / 2f;
            float top = (h - tableH) / 2f;
            float right = left + tableW;
            float bottom = top + tableH;

            paint.setColor(Color.rgb(91, 48, 25));
            canvas.drawRoundRect(
                    left - dp(9), top - dp(9),
                    right + dp(9), bottom + dp(9),
                    dp(12), dp(12), paint);

            paint.setColor(Color.rgb(24, 112, 65));
            canvas.drawRect(left, top, right, bottom, paint);

            float pocketR = tableW * 0.035f;
            paint.setColor(Color.BLACK);

            canvas.drawCircle(left, top, pocketR, paint);
            canvas.drawCircle(right, top, pocketR, paint);
            canvas.drawCircle(left, bottom, pocketR, paint);
            canvas.drawCircle(right, bottom, pocketR, paint);

            canvas.drawCircle((left + right) / 2f, top,
                    pocketR, paint);

            canvas.drawCircle((left + right) / 2f, bottom,
                    pocketR, paint);

            paint.setColor(Color.WHITE);
            canvas.drawCircle(
                    left + tableW * 0.28f,
                    top + tableH * 0.52f,
                    tableW * 0.022f, paint);

            paint.setColor(Color.YELLOW);
            canvas.drawCircle(
                    left + tableW * 0.70f,
                    top + tableH * 0.48f,
                    tableW * 0.022f, paint);

            paint.setColor(Color.argb(90, 255, 255, 255));
            paint.setStrokeWidth(dp(1));
            canvas.drawLine(
                    left, top + tableH * 0.5f,
                    right, top + tableH * 0.5f, paint);
        }
    }
@Override
protected void onResume() {
    super.onResume();

    if (waitingForOverlayPermission
            && (Build.VERSION.SDK_INT < 23
            || Settings.canDrawOverlays(this))) {

        waitingForOverlayPermission = false;
        startFloatingBall();
    }
}

private void startFloatingBall() {

    Intent serviceIntent =
            new Intent(this, FloatingBallService.class);

    if (Build.VERSION.SDK_INT >= 26) {
        startForegroundService(serviceIntent);
    } else {
        startService(serviceIntent);
    }

    Toast.makeText(this,
            "Bola 8 flutuante ativada!",
            Toast.LENGTH_SHORT).show();
                }}


package com.pooltrajectory.analyzer;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {

    LinearLayout root, panel;
    boolean panelOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 18, 16, 16);
        root.setBackgroundColor(Color.rgb(24, 27, 30));

        TextView title = new TextView(this);
        title.setText("POOL TRAJECTORY ANALYZER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(21);
        title.setGravity(17);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Analisador e simulador de bilhar");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(17);
        root.addView(subtitle);

        TableView table = new TableView();
        LinearLayout.LayoutParams tableParams =
            new LinearLayout.LayoutParams(
                -1, 0, 1
            );
        tableParams.setMargins(0, 16, 0, 12);
        root.addView(table, tableParams);

        Button share = new Button(this);
        share.setText("ATIVAR PAINEL FLUTUANTE");
        root.addView(share);

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(10, 8, 10, 8);
        panel.setVisibility(View.GONE);
        root.addView(panel);

        addTool("Linha estendida");
        addTool("Ponto de parada");
        addTool("Analisar possível tacada");
        addTool("Analisar imagem");
        addTool("Força e efeito");

        share.setOnClickListener(v -> {
            panelOpen = !panelOpen;
            panel.setVisibility(
                panelOpen ? View.VISIBLE : View.GONE
            );
            share.setText(panelOpen
                ? "FECHAR PAINEL"
                : "ATIVAR PAINEL FLUTUANTE");
        });

        setContentView(root);
    }

    void addTool(String name) {
        Button b = new Button(this);
        b.setText(name);
        panel.addView(b);
        b.setOnClickListener(v ->
            Toast.makeText(
                this,
                name + " - ferramenta em desenvolvimento",
                Toast.LENGTH_SHORT
            ).show()
        );
    }

    class TableView extends View {

        Paint p = new Paint(3);

        TableView() {
            super(MainActivity.this);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            c.drawColor(Color.rgb(24, 27, 30));

            float w = getWidth();
            float h = getHeight();

            float tableW = w * 0.88f;
            float tableH = Math.min(h * 0.55f, tableW * 0.56f);

            float left = (w - tableW) / 2;
            float top = (h - tableH) / 2;
            float right = left + tableW;
            float bottom = top + tableH;

            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(115, 72, 39));
            c.drawRoundRect(
                left - 12, top - 12,
                right + 12, bottom + 12,
                18, 18, p
            );

            p.setColor(Color.rgb(18, 112, 65));
            c.drawRect(left, top, right, bottom, p);

            // Quatro caçapas dos cantos
            p.setColor(Color.BLACK);
            float r = Math.max(12, tableW * 0.025f);

            c.drawCircle(left, top, r, p);
            c.drawCircle(right, top, r, p);
            c.drawCircle(left, bottom, r, p);
            c.drawCircle(right, bottom, r, p);

            // Duas caçapas no centro das laterais
            c.drawCircle(left, (top + bottom) / 2, r, p);
            c.drawCircle(right, (top + bottom) / 2, r, p);

            // Bola branca de referência
            p.setColor(Color.WHITE);
            c.drawCircle(
                left + tableW * 0.27f,
                top + tableH * 0.50f,
                r * 0.48f, p
            );

            // Bola de referência
            p.setColor(Color.YELLOW);
            c.drawCircle(
                left + tableW * 0.68f,
                top + tableH * 0.50f,
                r * 0.48f, p
            );

            p.setColor(Color.WHITE);
            p.setTextSize(25);
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText(
                "MESA DE BILHAR",
                w / 2,
                bottom + 42,
                p
            );
        }
    }
}

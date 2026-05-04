package br.ifsul.ads;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Tronco {
    float x, y, velocidade;
    int largura, altura;
    private int larguraTela;

    public Tronco(float x, float y, float velocidade, int largura, int altura) {
        this.x = x;
        this.y = y;
        this.velocidade = velocidade;
        this.largura = largura;
        this.altura = altura;
    }

    public void setLarguraTela(int larguraTela) {
        this.larguraTela = larguraTela;
    }

    public void update() {
        x += velocidade;
        if (velocidade > 0 && x > larguraTela) x = -largura;
        if (velocidade < 0 && x < -largura) x = larguraTela;
    }

    public void draw(Canvas canvas) {
        Paint p = new Paint();
        p.setColor(Color.parseColor("#8B4513"));
        canvas.drawRect(x, y, x + largura, y + altura, p);
        p.setColor(Color.parseColor("#5D2E0A"));
        p.setStrokeWidth(3);
        for (int i = 10; i < altura; i += 25) {
            canvas.drawLine(x + 5, y + i, x + largura - 5, y + i, p);
        }
    }

    public boolean colide(float fx, float fy, int tamanhoSapo) {
        return fx < x + largura && fx + tamanhoSapo > x &&
               fy < y + altura && fy + tamanhoSapo > y;
    }
}
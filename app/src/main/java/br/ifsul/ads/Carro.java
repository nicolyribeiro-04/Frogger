package br.ifsul.ads;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;

public class Carro {
    float x, y, velocidade;
    Bitmap imagem;
    private int larguraTela;

    public Carro(float x, float y, float velocidade, Bitmap imagem) {
        this.x = x;
        this.y = y;
        this.velocidade = velocidade;
        this.imagem = imagem;
    }

    public void setLarguraTela(int larguraTela) {
        this.larguraTela = larguraTela;
    }

    public void update() {
        x += velocidade;
        if (velocidade > 0 && x > larguraTela) x = -imagem.getWidth();
        if (velocidade < 0 && x < -imagem.getWidth()) x = larguraTela;
    }

    public void draw(Canvas canvas) {
        if (imagem == null) return;
        if (velocidade < 0) {
            Matrix matrix = new Matrix();
            matrix.postScale(-1, 1, imagem.getWidth() / 2f, imagem.getHeight() / 2f);
            matrix.postTranslate(x, y);
            canvas.drawBitmap(imagem, matrix, null);
        } else {
            canvas.drawBitmap(imagem, x, y, null);
        }
    }
}
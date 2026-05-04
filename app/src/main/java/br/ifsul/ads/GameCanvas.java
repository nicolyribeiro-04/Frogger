package br.ifsul.ads;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.*;
import java.util.ArrayList;
import java.util.List;

public class GameCanvas extends SurfaceView implements SurfaceHolder.Callback {

    public interface GameListener {
        void onGameOver(int pontuacao, boolean venceu);
    }

    private GameListener listener;
    private GameThread gameThread;
    private int larguraTela, alturaTela;
    private float frogX, frogY;
    private float maxFrogY;
    private Bitmap frog;
    private List<Carro> carros;
    private List<Tronco> troncos;
    private int pontuacao = 0;
    private boolean gameOver = false, vitoria = false;
    private int tamanhoSapo;
    private float hFaixa;
    private float topoRio, baseRio, topoEstrada, baseEstrada, meta;

    public GameCanvas(Context context, AttributeSet attrs) {
        super(context, attrs);
        getHolder().addCallback(this);
        carros = new ArrayList<>();
        for(int i=0; i<3; i++) carros.add(new Carro(0, 0, 0, null));
        troncos = new ArrayList<>();
        for(int i=0; i<3; i++) troncos.add(new Tronco(0, 0, 0, 0, 0));
    }

    public void setListener(GameListener listener) { this.listener = listener; }

    @Override public void surfaceCreated(SurfaceHolder holder) { resume(); }
    @Override public void surfaceDestroyed(SurfaceHolder holder) { pause(); }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        larguraTela = width;
        alturaTela = height;
        hFaixa = height / 9f;
        tamanhoSapo = (int)(hFaixa * 0.75f);
        meta = hFaixa;
        topoRio = hFaixa;
        baseRio = topoRio + hFaixa * 3;
        topoEstrada = baseRio + hFaixa;
        baseEstrada = topoEstrada + hFaixa * 3;

        Bitmap sO = BitmapFactory.decodeResource(getResources(), R.drawable.sapo);
        if(sO != null) frog = Bitmap.createScaledBitmap(sO, tamanhoSapo, tamanhoSapo, false);
        
        Bitmap cO = BitmapFactory.decodeResource(getResources(), R.drawable.carro);
        if(cO != null) {
            Bitmap cE = Bitmap.createScaledBitmap(cO, (int)(hFaixa*2), (int)(hFaixa*0.8f), false);
            float[] vC = {7f, -10f, 12f};
            for (int i = 0; i < 3; i++) {
                carros.get(i).imagem = cE;
                carros.get(i).velocidade = vC[i];
                carros.get(i).y = topoEstrada + (i * hFaixa) + (hFaixa - cE.getHeight())/2f;
                carros.get(i).x = (float)(Math.random() * width);
                carros.get(i).setLarguraTela(width);
            }
        }

        float[] vT = {5f, -7f, 9f};
        for (int i = 0; i < 3; i++) {
            troncos.get(i).largura = (int)(width * 0.45f);
            troncos.get(i).altura = (int)(hFaixa * 0.8f);
            troncos.get(i).velocidade = vT[i];
            troncos.get(i).y = topoRio + (i * hFaixa) + (hFaixa - troncos.get(i).altura)/2f;
            troncos.get(i).x = (float)(Math.random() * width);
            troncos.get(i).setLarguraTela(width);
        }
        resetSapo();
    }

    private void resetSapo() {
        if (larguraTela > 0) {
            frogX = (larguraTela - tamanhoSapo) / 2f;
            frogY = alturaTela - hFaixa + (hFaixa - tamanhoSapo)/2f;
            maxFrogY = frogY;
        }
    }

    public void update() {
        if (gameOver || frog == null) return;
        for (Carro c : carros) {
            c.update();
            if (colide(c)) morrer();
        }
        boolean noT = false;
        for (Tronco t : troncos) {
            t.update();
            if (t.colide(frogX, frogY, tamanhoSapo)) {
                noT = true;
                frogX += t.velocidade;
                break;
            }
        }
        float cY = frogY + tamanhoSapo/2f;
        if (cY > topoRio && cY < baseRio && !noT) morrer();
        if (frogY < meta) vencer();
        manterNoLimite();
    }

    private void manterNoLimite() {
        if (larguraTela <= 0) return;
        if (frogX < 0) frogX = 0;
        if (frogX > larguraTela - tamanhoSapo) frogX = larguraTela - tamanhoSapo;
        float limI = alturaTela - hFaixa + (hFaixa - tamanhoSapo)/2f;
        if (frogY > limI) frogY = limI;
    }

    private void morrer() {
        gameOver = true; vitoria = false;
        if (listener != null) post(() -> listener.onGameOver(pontuacao, false));
    }

    private void vencer() {
        gameOver = true; vitoria = true;
        pontuacao += 500;
        if (listener != null) post(() -> listener.onGameOver(pontuacao, true));
    }

    private boolean colide(Carro c) {
        if (c.imagem == null) return false;
        float m = tamanhoSapo * 0.2f;
        return frogX+m < c.x+c.imagem.getWidth() && frogX+tamanhoSapo-m > c.x && 
               frogY+m < c.y+c.imagem.getHeight() && frogY+tamanhoSapo-m > c.y;
    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        if (canvas == null || frog == null) return;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        p.setColor(Color.parseColor("#FFD700"));
        canvas.drawRect(0, 0, larguraTela, meta, p);
        
        p.setColor(Color.parseColor("#0044AA"));
        canvas.drawRect(0, topoRio, larguraTela, baseRio, p);
        for (Tronco t : troncos) t.draw(canvas);

        p.setColor(Color.parseColor("#1B5E20"));
        canvas.drawRect(0, baseRio, larguraTela, topoEstrada, p);
        canvas.drawRect(0, baseEstrada, larguraTela, alturaTela, p);

        p.setColor(Color.parseColor("#1A1A1A"));
        canvas.drawRect(0, topoEstrada, larguraTela, baseEstrada, p);
        for (Carro c : carros) c.draw(canvas);

        canvas.drawBitmap(frog, frogX, frogY, null);

        p.setColor(Color.WHITE); p.setTextSize(60); p.setFakeBoldText(true);
        canvas.drawText("PONTOS: " + pontuacao, 40, 100, p);

        if (gameOver) {
            p.setColor(Color.BLACK); p.setAlpha(180);
            canvas.drawRect(0, 0, larguraTela, alturaTela, p);
            p.setColor(vitoria ? Color.GREEN : Color.RED); p.setAlpha(255);
            p.setTextSize(100); p.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(vitoria ? "VITÓRIA!" : "FIM DE JOGO", larguraTela/2f, alturaTela/2f, p);
            p.setTextSize(50);
            canvas.drawText("Toque para reiniciar", larguraTela/2f, alturaTela/2f + 100, p);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            if (gameOver) { reiniciar(); return true; }
            float tx = event.getX(), ty = event.getY();
            
            if (ty < frogY) {
                pularFrente();
            } else {
                if (tx < frogX) {
                    frogX -= hFaixa;
                } else if (tx > frogX + tamanhoSapo) {
                    frogX += hFaixa;
                } else {
                    pularFrente();
                }
            }
            manterNoLimite();
        }
        return true;
    }

    private void pularFrente() {
        frogY -= hFaixa;
        if (frogY < maxFrogY) { pontuacao += 10; maxFrogY = frogY; }
    }

    public void reiniciar() { pontuacao = 0; gameOver = false; vitoria = false; resetSapo(); }
    public void resume() {
        if (gameThread == null || !gameThread.isAlive()) {
            gameThread = new GameThread(this);
            gameThread.setRunning(true);
            gameThread.start();
        }
    }
    public void pause() {
        if (gameThread != null) {
            gameThread.setRunning(false);
            try { gameThread.join(); } catch (Exception e) {}
            gameThread = null;
        }
    }
}
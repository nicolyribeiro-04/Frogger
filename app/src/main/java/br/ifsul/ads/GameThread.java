package br.ifsul.ads;

import android.graphics.Canvas;
import android.view.SurfaceHolder;

public class GameThread extends Thread {

    private GameCanvas gameView;
    private boolean running;
    private static final int FPS = 60;
    private static final int TARGET_TIME = 1000 / FPS;

    public GameThread(GameCanvas gameView) {
        this.gameView = gameView;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    @Override
    public void run() {
        SurfaceHolder holder = gameView.getHolder();
        while (running) {
            long startTime = System.currentTimeMillis();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                synchronized (holder) {
                    if (canvas != null) {
                        gameView.update();
                        gameView.draw(canvas);
                    }
                }
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas);
                }
            }
            long timeMillis = System.currentTimeMillis() - startTime;
            long waitTime = TARGET_TIME - timeMillis;
            try {
                if (waitTime > 0) sleep(waitTime);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
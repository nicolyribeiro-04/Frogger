package br.ifsul.ads;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity implements GameCanvas.GameListener {

    private GameCanvas gameCanvas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gameCanvas = new GameCanvas(this, null);
        gameCanvas.setListener(this);
        setContentView(gameCanvas);
    }

    @Override
    public void onGameOver(int pontuacao, boolean venceu) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(venceu ? "Vitória!" : "Fim de Jogo");
        builder.setMessage("Sua pontuação: " + pontuacao + "\nDigite suas iniciais:");

        final EditText input = new EditText(this);
        input.setMaxLines(1);
        builder.setView(input);

        builder.setPositiveButton("Salvar", (dialog, which) -> {
            String iniciais = input.getText().toString().trim();
            if (iniciais.isEmpty()) iniciais = "---";
            if (iniciais.length() > 3) iniciais = iniciais.substring(0, 3);
            
            Ranking.adicionar(new Jogador(iniciais, pontuacao), this);
            finish();
        });

        builder.setNegativeButton("Sair", (dialog, which) -> finish());
        builder.setCancelable(false);
        builder.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameCanvas.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameCanvas.pause();
    }
}
package br.ifsul.ads;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RankingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ranking);

        Ranking.carregar(this);

        TextView txt = findViewById(R.id.txtRanking);
        txt.setGravity(Gravity.CENTER_HORIZONTAL);

        StringBuilder sb = new StringBuilder();
        sb.append("=== HALL OF FAME ===\n\n");

        if (Ranking.lista.isEmpty()) {
            sb.append("SEM RECORDES AINDA\n\nSEJA O PRIMEIRO!");
        } else {
            int pos = 1;
            for (Jogador j : Ranking.lista) {
                String iniciais = (j.iniciais != null) ? j.iniciais : "---";
                sb.append(pos).append(". ")
                  .append(String.format("%-3s", iniciais).toUpperCase())
                  .append(" - ")
                  .append(j.pontos)
                  .append(" PTS\n");
                pos++;
            }
        }

        txt.setText(sb.toString());

        Button btVoltar = findViewById(R.id.btVoltarRanking);
        btVoltar.setOnClickListener(v -> finish());
    }
}
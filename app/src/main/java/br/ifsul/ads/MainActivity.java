package br.ifsul.ads;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btIniciar, btRanking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Ranking.carregar(this);

        btIniciar = findViewById(R.id.bt_iniciar);
        btRanking = findViewById(R.id.bt_ranking);

        btIniciar.setOnClickListener(v ->
                startActivity(new Intent(this, GameActivity.class)));

        btRanking.setOnClickListener(v ->
                startActivity(new Intent(this, RankingActivity.class)));
    }
}
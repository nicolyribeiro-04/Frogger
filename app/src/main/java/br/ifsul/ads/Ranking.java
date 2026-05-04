package br.ifsul.ads;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;

public class Ranking {

    public static List<Jogador> lista = new ArrayList<>();
    private static final String PREF_NAME = "RankingPrefs";
    private static final String KEY_RANKING = "listaRanking";

    public static void adicionar(Jogador j, Context context) {
        carregar(context); 
        lista.add(j);
        
        Collections.sort(lista, (a, b) -> b.pontos - a.pontos);

        if (lista.size() > 10) {
            lista.remove(lista.size() - 1);
        }
        salvar(context);
    }

    public static void salvar(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        StringBuilder sb = new StringBuilder();
        for (Jogador j : lista) {
            sb.append(j.iniciais).append(":").append(j.pontos).append(";");
        }
        editor.putString(KEY_RANKING, sb.toString());
        editor.apply();
    }

    public static void carregar(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String dados = prefs.getString(KEY_RANKING, "");
        
        lista.clear();
        if (!dados.isEmpty()) {
            String[] jogadores = dados.split(";");
            for (String s : jogadores) {
                if (s.contains(":")) {
                    String[] partes = s.split(":");
                    try {
                        lista.add(new Jogador(partes[0], Integer.parseInt(partes[1])));
                    } catch (Exception e) {}
                }
            }
        }
    }
}
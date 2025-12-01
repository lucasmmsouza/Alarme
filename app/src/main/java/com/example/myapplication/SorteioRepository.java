package com.example.myapplication;

import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class SorteioRepository {

    // Interface para callback (evitando lambdas complexas)
    public interface DadosCallback {
        void onSuccess(CartelaData data);
        void onError(String error);
    }

    public void buscarDados(final DadosCallback callback) {
        final Handler handler = new Handler(Looper.getMainLooper());

        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // URL de Exemplo (JSON hospedado no GitHub Gist ou similar)
                    // Estrutura esperada: { "cartelas": [ ["01","02"...], ... ], "sorteio": ["01", "02"...] }
                    URL url = new URL("https://raw.githubusercontent.com/willy44/json-host/refs/heads/main/sorteio.json");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(5000);

                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder stringBuilder = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        stringBuilder.append(line);
                    }
                    reader.close();

                    // Parse manual do JSON
                    JSONObject jsonObject = new JSONObject(stringBuilder.toString());
                    final CartelaData data = new CartelaData();

                    // Ler sorteio
                    JSONArray jsonSorteio = jsonObject.getJSONArray("sorteio");
                    List<String> sorteioList = new ArrayList<>();
                    for (int i = 0; i < jsonSorteio.length(); i++) {
                        sorteioList.add(jsonSorteio.getString(i));
                    }
                    data.setSorteio(sorteioList);

                    // Ler cartelas
                    JSONArray jsonCartelas = jsonObject.getJSONArray("cartelas");
                    List<List<String>> listaDeCartelas = new ArrayList<>();
                    for (int i = 0; i < jsonCartelas.length(); i++) {
                        JSONArray cartelaIndividual = jsonCartelas.getJSONArray(i);
                        List<String> numeros = new ArrayList<>();
                        for (int j = 0; j < cartelaIndividual.length(); j++) {
                            numeros.add(cartelaIndividual.getString(j));
                        }
                        listaDeCartelas.add(numeros);
                    }
                    data.setCartelas(listaDeCartelas);

                    // Retorna para a Thread Principal
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onSuccess(data);
                        }
                    });

                } catch (final Exception e) {
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError(e.getMessage());
                        }
                    });
                }
            }
        });
        thread.start();
    }
}
package com.example.myapplication;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import java.util.List;

public class ResultadoActivity extends AppCompatActivity {

    private ResultadoViewModel viewModel;
    private RadioGroup radioGroupCartelas;
    private Button btnConfirmar;
    private TextView tvResultado;
    private TextView tvNumerosSorteados;
    private CartelaData dadosAtuais;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultado);

        // Iniciar Música imediatamente (Foreground Service)
        Intent serviceIntent = new Intent(this, MusicService.class);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }

        radioGroupCartelas = findViewById(R.id.radioGroupCartelas);
        btnConfirmar = findViewById(R.id.btnConfirmar);
        tvResultado = findViewById(R.id.tvResultado);
        tvNumerosSorteados = findViewById(R.id.tvNumerosSorteados);

        viewModel = new ViewModelProvider(this).get(ResultadoViewModel.class);

        // Observer para os dados
        viewModel.getDadosSorteio().observe(this, new Observer<CartelaData>() {
            @Override
            public void onChanged(CartelaData cartelaData) {
                dadosAtuais = cartelaData;
                preencherCartelas(cartelaData.getCartelas());
            }
        });

        // Observer para erros
        viewModel.getMensagemErro().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String s) {
                Toast.makeText(ResultadoActivity.this, "Erro ao carregar: " + s, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.carregarDados();

        btnConfirmar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int idSelecionado = radioGroupCartelas.getCheckedRadioButtonId();
                if (idSelecionado != -1) {
                    processarEscolha(idSelecionado);
                } else {
                    Toast.makeText(ResultadoActivity.this, "Escolha uma cartela primeiro!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void preencherCartelas(List<List<String>> cartelas) {
        radioGroupCartelas.removeAllViews();
        for (int i = 0; i < cartelas.size(); i++) {
            List<String> numeros = cartelas.get(i);
            RadioButton rb = new RadioButton(this);
            rb.setId(i); // Usamos o índice como ID
            rb.setText("Cartela " + (i + 1) + ": " + numeros.toString());
            radioGroupCartelas.addView(rb);
        }
    }

    private void processarEscolha(int indexCartela) {
        // Parar a música
        Intent serviceIntent = new Intent(this, MusicService.class);
        stopService(serviceIntent);

        if (dadosAtuais != null) {
            List<String> sorteados = dadosAtuais.getSorteio();
            List<String> meusNumeros = dadosAtuais.getCartelas().get(indexCartela);

            int acertos = viewModel.contarAcertos(meusNumeros, sorteados);

            // Exibir Resultado
            tvResultado.setVisibility(View.VISIBLE);
            tvNumerosSorteados.setText("Números sorteados: " + sorteados.toString());

            String mensagem;
            if (acertos == 6) {
                mensagem = "INCRÍVEL! Você acertou TUDO!";
                tvResultado.setTextColor(Color.GREEN);
            } else if (acertos >= 4) {
                mensagem = "Parabéns, você acertou " + acertos + " números!";
                tvResultado.setTextColor(Color.BLUE);
            } else {
                mensagem = "Quase... só " + acertos + " acerto(s).";
                tvResultado.setTextColor(Color.RED);
            }

            tvResultado.setText(mensagem);

            // Desabilitar botão para não clicar de novo
            btnConfirmar.setEnabled(false);
            for(int i = 0; i < radioGroupCartelas.getChildCount(); i++){
                radioGroupCartelas.getChildAt(i).setEnabled(false);
            }
        }
    }
}
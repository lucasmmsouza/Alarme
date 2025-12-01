package com.example.myapplication;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.List;

public class ResultadoViewModel extends ViewModel {
    private SorteioRepository repository;
    private MutableLiveData<CartelaData> dadosSorteio;
    private MutableLiveData<String> mensagemErro;

    public ResultadoViewModel() {
        this.repository = new SorteioRepository();
        this.dadosSorteio = new MutableLiveData<>();
        this.mensagemErro = new MutableLiveData<>();
    }

    public LiveData<CartelaData> getDadosSorteio() {
        return dadosSorteio;
    }

    public LiveData<String> getMensagemErro() {
        return mensagemErro;
    }

    public void carregarDados() {
        repository.buscarDados(new SorteioRepository.DadosCallback() {
            @Override
            public void onSuccess(CartelaData data) {
                dadosSorteio.setValue(data);
            }

            @Override
            public void onError(String error) {
                mensagemErro.setValue(error);
            }
        });
    }

    public int contarAcertos(List<String> cartelaEscolhida, List<String> sorteio) {
        int acertos = 0;
        for (String numCartela : cartelaEscolhida) {
            if (sorteio.contains(numCartela)) {
                acertos++;
            }
        }
        return acertos;
    }
}
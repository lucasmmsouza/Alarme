package com.example.myapplication;


import java.util.List;

public class CartelaData {
    // Usaremos classes públicas simples para facilitar o parsing sem bibliotecas complexas se necessário
    private List<List<String>> cartelas;
    private List<String> sorteio;

    public List<List<String>> getCartelas() {
        return cartelas;
    }

    public void setCartelas(List<List<String>> cartelas) {
        this.cartelas = cartelas;
    }

    public List<String> getSorteio() {
        return sorteio;
    }

    public void setSorteio(List<String> sorteio) {
        this.sorteio = sorteio;
    }
}

package com.restaurante.funcionarios.domain.valueobject;

import java.util.Objects;

public final class Cpf {
    private final String valor;

    public Cpf(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("CPF não pode ser nulo ou vazio");
        }
        
        String cpfLimpo = valor.replaceAll("\\D", "");
        
        if (!isValidCpf(cpfLimpo)) {
            throw new IllegalArgumentException("CPF inválido: " + valor);
        }
        
        this.valor = cpfLimpo;
    }

    private boolean isValidCpf(String cpf) {
        if (cpf.length() != 11) {
            return false;
        }
        
        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        try {
            int[] digitos = cpf.chars().map(c -> c - '0').toArray();
            
            int primeiroDigito = calcularDigito(digitos, 10);
            int segundoDigito = calcularDigito(digitos, 11);
            
            return digitos[9] == primeiroDigito && digitos[10] == segundoDigito;
        } catch (Exception e) {
            return false;
        }
    }

    private int calcularDigito(int[] digitos, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < pesoInicial - 1; i++) {
            soma += digitos[i] * (pesoInicial - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    public String getValor() {
        return valor;
    }

    public String getValorFormatado() {
        return String.format("%s.%s.%s-%s",
            valor.substring(0, 3),
            valor.substring(3, 6),
            valor.substring(6, 9),
            valor.substring(9, 11)
        );
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Cpf cpf = (Cpf) obj;
        return Objects.equals(valor, cpf.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }

    @Override
    public String toString() {
        return getValorFormatado();
    }
}
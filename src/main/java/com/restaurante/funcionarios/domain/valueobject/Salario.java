package com.restaurante.funcionarios.domain.valueobject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Salario {
    private static final BigDecimal SALARIO_MINIMO = new BigDecimal("1412.00");
    private final BigDecimal valor;

    public Salario(BigDecimal valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Salário não pode ser nulo");
        }
        
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Salário deve ser maior que zero");
        }
        
        if (valor.compareTo(SALARIO_MINIMO) < 0) {
            throw new IllegalArgumentException("Salário não pode ser menor que o salário mínimo: R$ " + SALARIO_MINIMO);
        }

        this.valor = valor.setScale(2, RoundingMode.HALF_UP);
    }

    public Salario(double valor) {
        this(BigDecimal.valueOf(valor));
    }

    public BigDecimal getValor() {
        return valor;
    }

    public boolean isMaiorQue(Salario outro) {
        return this.valor.compareTo(outro.valor) > 0;
    }

    public boolean isMenorQue(Salario outro) {
        return this.valor.compareTo(outro.valor) < 0;
    }

    public Salario aumentar(BigDecimal percentual) {
        if (percentual.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Percentual de aumento não pode ser negativo");
        }
        
        BigDecimal multiplicador = BigDecimal.ONE.add(percentual.divide(BigDecimal.valueOf(100)));
        BigDecimal novoValor = valor.multiply(multiplicador);
        return new Salario(novoValor);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Salario salario = (Salario) obj;
        return Objects.equals(valor, salario.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }

    @Override
    public String toString() {
        return String.format("R$ %.2f", valor);
    }
}
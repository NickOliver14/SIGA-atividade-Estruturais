package siga;

/** Peça do subsistema de matrícula. Pronta. */
public class ValidadorCpf {

    /**
     * Confere se o CPF tem exatamente 11 dígitos.
     *
     * <p>Atenção: só conta os dígitos, ou seja, os dígitos verificadores não são
     * calculados e um CPF como {@code "000.000.000-00"} é aceito.</p>
     *
     * @param cpf CPF com ou sem pontuação; tudo que não for dígito é ignorado
     * @return {@code true} se sobrarem 11 dígitos; {@code false} se for nulo ou
     *         tiver outra quantidade
     */
    public boolean valido(String cpf) {
        if (cpf == null) {
            return false;
        }
        String apenasDigitos = cpf.replaceAll("\\D", "");
        return apenasDigitos.length() == 11;
    }
}

package siga;

/** Peça do subsistema de matrícula. Pronta. */
public class CalculadoraDesconto {

    /**
     * Define o desconto da matrícula a partir do aluno.
     *
     * @param aluno aluno que vai ser matriculado; não pode ser nulo
     * @return o desconto em fração e não em porcentagem: {@code 0.50} se o aluno
     *         for bolsista e {@code 0.0} se não for
     * @throws NullPointerException se {@code aluno} for nulo
     */
    public double calcular(Aluno aluno) {
        return aluno.isBolsista() ? 0.50 : 0.0;
    }
}

package siga;

/**
 * Tela de matrícula(simulada no console).
 *
 * <p>Depois da refatoração ela recebe só a {@link FachadaMatricula} e cuida
 * apenas de chamar a matrícula e mostrar o resultado ou o erro.</p>
 */
public class TelaMatricula {

    private final FachadaMatricula fachada;

    /**
     * Cria a tela com o único colaborador que ela precisa.
     *
     * @param fachada fachada que faz todo o processo de matrícula; não pode ser
     *                nula
     */
    public TelaMatricula(FachadaMatricula fachada) {
        this.fachada = fachada;
    }

    /**
     * Simula o clique no botão de matricular.
     *
     * <p>Imprime {@code [tela] Matrícula realizada} com a matrícula criada ou
     * {@code [tela] Erro} com a mensagem do problema. Só as exceções de regra
     * ({@code IllegalArgumentException} e {@code IllegalStateException}) são
     * tratadas aqui; qualquer outra sobe para quem chamou.</p>
     *
     * @param matricula   matrícula do aluno digitada na tela
     * @param cpf         CPF digitado, com ou sem pontuação
     * @param codigoTurma turma escolhida, por exemplo {@code "DSM-2A"}
     */
    public void aoClicarEmMatricular(String matricula, String cpf, String codigoTurma) {
        try {
            Matricula nova = fachada.matricular(matricula, cpf, codigoTurma);
            System.out.println("   [tela] Matrícula realizada: " + nova);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("   [tela] Erro: " + e.getMessage());
        }
    }
}
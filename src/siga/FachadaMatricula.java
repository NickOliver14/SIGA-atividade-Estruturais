package siga;

/**
 * Ponto único de entrada do processo de matrícula.
 *
 * <p>Eu tirei da {@link TelaMatricula} a orquestração dos seis colaboradores e
 * trouxe para cá, pois a ordem das chamadas(gravar a matrícula antes de reservar
 * a vaga) é regra de negócio e não da tela (veja o ADR 0002).</p>
 */
public class FachadaMatricula {

    private final ValidadorCpf validadorCpf;
    private final AlunoDAO alunoDAO;
    private final ControleVagas controleVagas;
    private final CalculadoraDesconto calculadoraDesconto;
    private final MatriculaDAO matriculaDAO;
    private final NotificadorEmail notificador;

    /**
     * Cria a fachada com as peças do subsistema de matrícula.
     *
     * <p>Nenhum parâmetro pode ser nulo; o construtor não confere isso, logo o
     * erro só aparece como {@code NullPointerException} na primeira chamada de
     * {@link #matricular(String, String, String)}.</p>
     *
     * @param validadorCpf        confere o formato do CPF antes de tudo
     * @param alunoDAO            onde o aluno é buscado pela matrícula; precisa
     *                            já ter os alunos importados
     * @param controleVagas       controla e reserva as vagas de cada turma
     * @param calculadoraDesconto define o desconto a partir do aluno
     * @param matriculaDAO        onde a matrícula nova é gravada
     * @param notificador         envia a confirmação depois da gravação
     */
    public FachadaMatricula(ValidadorCpf validadorCpf, AlunoDAO alunoDAO,
                            ControleVagas controleVagas,
                            CalculadoraDesconto calculadoraDesconto,
                            MatriculaDAO matriculaDAO,
                            NotificadorEmail notificador) {
        this.validadorCpf = validadorCpf;
        this.alunoDAO = alunoDAO;
        this.controleVagas = controleVagas;
        this.calculadoraDesconto = calculadoraDesconto;
        this.matriculaDAO = matriculaDAO;
        this.notificador = notificador;
    }

    /**
     * Matricula o aluno na turma, fazendo todas as etapas na ordem certa.
     *
     * <p>A ordem é: validar o CPF, buscar o aluno, conferir a vaga, calcular o
     * desconto, gravar a matrícula, reservar a vaga e por fim enviar a
     * confirmação. Se alguma das três conferências falhar nada é gravado nem
     * reservado. Não existe controle de duplicidade, ou seja, matricular o
     * mesmo aluno duas vezes na mesma turma grava duas matrículas e gasta duas
     * vagas.</p>
     *
     * @param matricula   matrícula do aluno, que já precisa estar no
     *                    {@link AlunoDAO}
     * @param cpf         CPF com ou sem pontuação; só é conferido se tem 11
     *                    dígitos(os dígitos verificadores não são calculados)
     * @param codigoTurma código da turma, por exemplo {@code "DSM-2A"}; uma
     *                    turma que o {@link ControleVagas} não conhece é tratada
     *                    como turma sem vagas
     * @return a matrícula gravada, com o desconto em fração entre {@code 0.0} e
     *         {@code 1.0}(por exemplo {@code 0.50} para bolsista) e não em
     *         porcentagem
     * @throws IllegalArgumentException se o CPF for nulo ou não tiver 11 dígitos
     * @throws IllegalStateException    se nenhum aluno tiver essa matrícula ou se
     *                                  a turma não tiver vaga
     */
    public Matricula matricular(String matricula, String cpf, String codigoTurma) {
        if (!validadorCpf.valido(cpf)) {
            throw new IllegalArgumentException("CPF inválido.");
        }
        Aluno aluno = alunoDAO.buscarPorMatricula(matricula);
        if (aluno == null) {
            throw new IllegalStateException("Aluno não encontrado: " + matricula);
        }
        if (!controleVagas.haVaga(codigoTurma)) {
            throw new IllegalStateException("Turma sem vagas: " + codigoTurma);
        }

        double desconto = calculadoraDesconto.calcular(aluno);
        Matricula nova = new Matricula(aluno, codigoTurma, desconto);

        matriculaDAO.inserir(nova);
        controleVagas.reservar(codigoTurma);
        notificador.enviarConfirmacao(aluno, nova);

        return nova;
    }
}
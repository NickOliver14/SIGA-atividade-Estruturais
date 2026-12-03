package siga;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapta o {@link SecretariaLegadoWS} para a interface {@link FonteDeAlunos}.
 *
 * <p>É o único lugar do sistema que conhece o formato da tabela legada(coluna 0
 * é a matrícula, 1 é o nome e 2 é a situação), logo a regra da letra minúscula
 * fica aplicada uma vez só.</p>
 */
public class AdaptadorSecretariaLegado implements FonteDeAlunos {

    private static final int COLUNA_MATRICULA = 0;
    private static final int COLUNA_NOME = 1;
    private static final int COLUNA_SITUACAO = 2;

    private final SecretariaLegadoWS servico;

    /**
     * Cria o adaptador em cima do serviço legado, que é usado por composição.
     *
     * @param servico serviço da secretaria consultado a cada chamada de
     *                {@link #listar()}; não pode ser nulo(o construtor não
     *                confere, mas o {@link #listar()} falha com
     *                {@code NullPointerException})
     */
    public AdaptadorSecretariaLegado(SecretariaLegadoWS servico) {
        this.servico = servico;
    }

    /**
     * Consulta o serviço legado e converte cada linha em um {@link Aluno}.
     *
     * <p>A situação {@code "A"} ou {@code "a"} vira ativo e qualquer outro valor
     * ({@code "I"}, {@code "i"}, vazio ou nulo) vira inativo. O campo bolsista
     * sempre sai {@code false}, pois o legado não informa isso. Cada chamada
     * consulta o serviço de novo e cria objetos {@link Aluno} novos, então
     * alterar um aluno devolvido não muda o que vem na próxima chamada.</p>
     *
     * @return uma lista nova com um aluno por linha da tabela legada, na mesma
     *         ordem do serviço
     * @throws ArrayIndexOutOfBoundsException se alguma linha do legado tiver
     *                                        menos de três colunas
     */
    @Override
    public List<Aluno> listar() {
        List<Aluno> alunos = new ArrayList<>();
        for (String[] linha : servico.consultarTabelaAlunos()) {
            Aluno aluno = new Aluno(linha[COLUNA_MATRICULA], linha[COLUNA_NOME]);
            aluno.setAtivo("A".equalsIgnoreCase(linha[COLUNA_SITUACAO]));
            alunos.add(aluno);
        }
        return alunos;
    }
}
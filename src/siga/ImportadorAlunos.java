package siga;

/**
 * Copia os alunos de uma {@link FonteDeAlunos} para o {@link AlunoDAO}.
 *
 * <p>Depende só da interface, logo não sabe que hoje os alunos vêm do sistema
 * legado.</p>
 */
public class ImportadorAlunos {

    private final FonteDeAlunos fonte;
    private final AlunoDAO dao;

    /**
     * Cria o importador com a origem e o destino dos alunos.
     *
     * @param fonte de onde os alunos são lidos; não pode ser nula
     * @param dao   onde os alunos são gravados; não pode ser nulo
     */
    public ImportadorAlunos(FonteDeAlunos fonte, AlunoDAO dao) {
        this.fonte = fonte;
        this.dao = dao;
    }

    /**
     * Lê todos os alunos da fonte e insere um por um no DAO.
     *
     * <p>Não é transacional: se a inserção falhar no meio, os alunos anteriores
     * continuam gravados. Por isso chamar duas vezes com o mesmo
     * {@link AlunoDAOMemoria} falha já no primeiro aluno da segunda chamada.</p>
     *
     * @return quantos alunos foram inseridos; zero se a fonte estiver vazia
     * @throws IllegalStateException se o DAO recusar um aluno com matrícula
     *                               que já existe(é o que o
     *                               {@link AlunoDAOMemoria} faz)
     */
    public int importar() {
        int importados = 0;
        for (Aluno aluno : fonte.listar()) {
            dao.inserir(aluno);
            importados++;
        }
        return importados;
    }
}
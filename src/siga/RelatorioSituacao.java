package siga;

/**
 * Relatório da situação(ativo ou inativo) dos alunos, impresso no console.
 *
 * <p>Usa a mesma {@link FonteDeAlunos} que o {@link ImportadorAlunos}, logo os
 * dois mostram a mesma situação para cada aluno.</p>
 */
public class RelatorioSituacao {

    private final FonteDeAlunos fonte;

    /**
     * Cria o relatório em cima da fonte de alunos.
     *
     * @param fonte de onde os alunos são lidos a cada impressão; não pode ser
     *              nula
     */
    public RelatorioSituacao(FonteDeAlunos fonte) {
        this.fonte = fonte;
    }

    /**
     * Imprime no console um cabeçalho e uma linha por aluno, na ordem da fonte.
     *
     * <p>Cada chamada consulta a fonte de novo, ou seja, não usa o que já foi
     * importado no {@link AlunoDAO}. Com a fonte vazia sai só o cabeçalho.</p>
     */
    public void imprimir() {
        System.out.println("   Situação segundo o relatório:");
        for (Aluno aluno : fonte.listar()) {
            System.out.println("     " + aluno);
        }
    }
}
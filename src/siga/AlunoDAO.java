package siga;

import java.util.List;

/** Interface do DAO, estabelecida na Aula 7. Pronta. */
public interface AlunoDAO {

    /**
     * Guarda o aluno usando a matrícula como chave.
     *
     * @param aluno aluno a ser guardado; não pode ser nulo e a matrícula dele
     *              identifica o registro
     */
    void inserir(Aluno aluno);

    /**
     * Procura o aluno pela matrícula.
     *
     * @param matricula matrícula exatamente como foi inserida(por exemplo
     *                  {@code "2024001"})
     * @return o aluno com essa matrícula, ou {@code null} se não existir; quem
     *         chama precisa tratar o {@code null}
     */
    Aluno buscarPorMatricula(String matricula);

    /**
     * Lista todos os alunos guardados.
     *
     * @return lista com todos os alunos; vazia se nenhum foi inserido
     */
    List<Aluno> listarTodos();
}

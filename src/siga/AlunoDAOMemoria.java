package siga;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Implementação em memória, concluída na Aula 8. Pronta. */
public class AlunoDAOMemoria implements AlunoDAO {

    private final Map<String, Aluno> armazem = new LinkedHashMap<>();

    /**
     * Guarda o aluno em memória(nada é gravado em disco).
     *
     * @param aluno aluno a ser guardado; não pode ser nulo
     * @throws IllegalStateException se já existir um aluno com a mesma
     *                               matrícula; o aluno antigo não é substituído
     * @throws NullPointerException  se {@code aluno} for nulo
     */
    @Override
    public void inserir(Aluno aluno) {
        if (armazem.containsKey(aluno.getMatricula())) {
            throw new IllegalStateException(
                    "Já existe aluno com a matrícula " + aluno.getMatricula());
        }
        armazem.put(aluno.getMatricula(), aluno);
    }

    @Override
    public Aluno buscarPorMatricula(String matricula) {
        return armazem.get(matricula);
    }

    @Override
    public List<Aluno> listarTodos() {
        return new ArrayList<>(armazem.values());
    }
}

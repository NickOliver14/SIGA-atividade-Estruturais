package siga;

import java.util.List;

/**
 * Origem dos alunos que o resto do sistema consome, sem saber de onde eles vêm.
 *
 * <p>Eu criei esta interface para que o {@link ImportadorAlunos} e o
 * {@link RelatorioSituacao} não fiquem presos ao {@link SecretariaLegadoWS};
 * logo trocar a origem dos alunos é criar outra implementação e passar ela pelo
 * construtor (veja o ADR 0001).</p>
 */
public interface FonteDeAlunos {

    /**
     * Devolve os alunos da origem já convertidos para {@link Aluno}.
     *
     * <p>A situação de cada aluno ({@link Aluno#isAtivo()}) já vem resolvida
     * aqui, ou seja, quem chama não precisa conhecer o formato da origem nem
     * tratar letra maiúscula ou minúscula.</p>
     *
     * @return lista com um {@link Aluno} por registro da origem, na mesma ordem
     *         em que a origem devolve; vazia se a origem não tiver registros
     */
    List<Aluno> listar();
}
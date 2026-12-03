package siga;

import java.util.HashMap;
import java.util.Map;

/** Peça do subsistema de matrícula. Pronta. */
public class ControleVagas {

    private final Map<String, Integer> vagasPorTurma = new HashMap<>();

    /**
     * Cria o controle com as turmas fixas no código: {@code DSM-2A} com 2 vagas
     * e {@code DSM-2B} com nenhuma.
     */
    public ControleVagas() {
        vagasPorTurma.put("DSM-2A", 2);
        vagasPorTurma.put("DSM-2B", 0);
    }

    /**
     * Diz se a turma ainda tem vaga, sem reservar nada.
     *
     * @param codigoTurma código da turma; uma turma desconhecida conta como
     *                    zero vagas
     * @return {@code true} se restar pelo menos uma vaga
     */
    public boolean haVaga(String codigoTurma) {
        return vagasPorTurma.getOrDefault(codigoTurma, 0) > 0;
    }

    /**
     * Reserva uma vaga, diminuindo em um o número de vagas da turma.
     *
     * @param codigoTurma código da turma que perde uma vaga
     * @throws IllegalStateException se a turma não tiver vaga ou não existir
     */
    public void reservar(String codigoTurma) {
        int restantes = vagasPorTurma.getOrDefault(codigoTurma, 0);
        if (restantes <= 0) {
            throw new IllegalStateException("Sem vagas em " + codigoTurma);
        }
        vagasPorTurma.put(codigoTurma, restantes - 1);
    }
}

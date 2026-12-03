package siga;

import java.util.List;

/** Porta de persistência das matrículas. Pronta. */
public interface MatriculaDAO {

    /**
     * Guarda uma matrícula nova.
     *
     * @param matricula matrícula já montada pela {@link FachadaMatricula}; não
     *                  pode ser nula
     */
    void inserir(Matricula matricula);

    /**
     * Lista todas as matrículas guardadas, na ordem em que foram inseridas.
     *
     * @return lista com as matrículas; vazia se nenhuma foi inserida
     */
    List<Matricula> listarTodas();
}

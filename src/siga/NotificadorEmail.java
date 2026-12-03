package siga;

/** Peça do subsistema de matrícula. Pronta (apenas imprime no console). */
public class NotificadorEmail {

    /**
     * Simula o envio do e-mail de confirmação; só imprime uma linha no console
     * e nenhum e-mail é enviado de verdade.
     *
     * @param aluno     aluno que recebe a confirmação(o nome vai na mensagem)
     * @param matricula matrícula confirmada, impressa junto com o nome
     */
    public void enviarConfirmacao(Aluno aluno, Matricula matricula) {
        System.out.println("   [e-mail] Confirmação enviada a " + aluno.getNome()
                + ": " + matricula);
    }
}

/**
 * Exceção lançada quando não é possível criar uma marcação, por exemplo porque a aula de
 * grupo já atingiu a capacidade máxima ou porque o sócio já tem essa marcação.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class MarcacaoInvalidaException extends Exception {

    /**
     * Versão da classe para efeitos de serialização.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com o motivo pelo qual a marcação foi recusada.
     *
     * @param mensagem Motivo da recusa
     */
    public MarcacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}

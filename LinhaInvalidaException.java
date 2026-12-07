/**
 * Exceção lançada quando uma linha de um ficheiro de texto (socios.txt, instrutores.txt ou
 * atividades.txt) não respeita o formato esperado: número de campos errado, tipo
 * desconhecido, número ou data inválidos, ou dados que violam as regras das classes.
 * <p>
 * É uma exceção verificada ({@code checked}): quem lê os ficheiros é obrigado a tratá-la,
 * o que permite ignorar apenas a linha com erro e continuar a carregar as restantes.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class LinhaInvalidaException extends Exception {

    /**
     * Versão da classe para efeitos de serialização.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com a descrição do problema encontrado na linha.
     *
     * @param mensagem Descrição do problema
     */
    public LinhaInvalidaException(String mensagem) {
        super(mensagem);
    }
}

/**
 * Enumeração dos níveis de treino disponíveis para as sessões de Personal Training, cada um
 * com o respetivo custo base (em euros).
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public enum NivelPT {

    /**
     * Iniciação (18,00€).
     */
    INICIACAO("Iniciação", 18.00),

    /**
     * Intermédio (22,00€).
     */
    INTERMEDIO("Intermédio", 22.00),

    /**
     * Avançado (28,00€).
     */
    AVANCADO("Avançado", 28.00);

    /**
     * Nome do nível apresentado ao utilizador.
     */
    private final String descricao;

    /**
     * Custo base de uma sessão deste nível, em euros.
     */
    private final double custoBase;

    /**
     * Construtor da enumeração.
     *
     * @param descricao Nome do nível apresentado ao utilizador
     * @param custoBase Custo base em euros
     */
    NivelPT(String descricao, double custoBase) {
        this.descricao = descricao;
        this.custoBase = custoBase;
    }

    /**
     * Devolve o custo base de uma sessão deste nível.
     *
     * @return Custo base em euros
     */
    public double getCustoBase() {
        return custoBase;
    }

    /**
     * Devolve o nome do nível apresentado ao utilizador.
     *
     * @return Nome do nível (ex.: "Intermédio")
     */
    @Override
    public String toString() {
        return descricao;
    }
}

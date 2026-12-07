/**
 * Enumeração das modalidades disponíveis para as aulas de grupo, cada uma com o respetivo
 * custo base (em euros).
 * <p>
 * Guardar o custo dentro da própria enumeração evita a necessidade de um {@code switch}
 * nas aulas de grupo e deixa a tabela de preços num único sítio.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public enum Modalidade {

    /**
     * Yoga (8,00€).
     */
    YOGA("Yoga", 8.00),

    /**
     * Spinning (9,00€).
     */
    SPINNING("Spinning", 9.00),

    /**
     * Zumba (8,50€).
     */
    ZUMBA("Zumba", 8.50),

    /**
     * CrossFit (12,00€).
     */
    CROSSFIT("CrossFit", 12.00);

    /**
     * Nome da modalidade apresentado ao utilizador.
     */
    private final String descricao;

    /**
     * Custo base de uma aula desta modalidade, em euros.
     */
    private final double custoBase;

    /**
     * Construtor da enumeração.
     *
     * @param descricao Nome da modalidade apresentado ao utilizador
     * @param custoBase Custo base em euros
     */
    Modalidade(String descricao, double custoBase) {
        this.descricao = descricao;
        this.custoBase = custoBase;
    }

    /**
     * Devolve o custo base de uma aula desta modalidade.
     *
     * @return Custo base em euros
     */
    public double getCustoBase() {
        return custoBase;
    }

    /**
     * Devolve o nome da modalidade apresentado ao utilizador.
     *
     * @return Nome da modalidade (ex.: "CrossFit")
     */
    @Override
    public String toString() {
        return descricao;
    }
}

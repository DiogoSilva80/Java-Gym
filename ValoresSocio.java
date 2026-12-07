/**
 * Acumula, para um sócio, o número de marcações, o valor total gasto e o valor total poupado
 * em descontos. É usada nas funcionalidades "Valores sócio", "Valores de todos os sócios" e
 * "Sócio que mais poupou".
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class ValoresSocio {

    /**
     * Sócio a que os valores dizem respeito.
     */
    private final Socio socio;

    /**
     * Número de marcações somadas.
     */
    private int numeroMarcacoes;

    /**
     * Soma dos custos finais das marcações (em euros).
     */
    private double totalGasto;

    /**
     * Soma dos descontos obtidos nas marcações (em euros).
     */
    private double totalPoupado;

    /**
     * Cria um acumulador vazio (sem marcações) para um sócio.
     *
     * @param socio Sócio a que os valores dizem respeito
     */
    public ValoresSocio(Socio socio) {
        Validacao.naoNulo(socio, "sócio");
        this.socio = socio;
    }

    /**
     * Soma os valores de uma marcação deste sócio.
     *
     * @param marcacao Marcação a acrescentar
     */
    public void adicionar(Marcacao marcacao) {
        numeroMarcacoes++;
        totalGasto += marcacao.calcularCustoFinal();
        totalPoupado += marcacao.calcularValorDesconto();
    }

    /**
     * Devolve o sócio a que os valores dizem respeito.
     *
     * @return Sócio
     */
    public Socio getSocio() {
        return socio;
    }

    /**
     * Devolve o número de marcações somadas.
     *
     * @return Número de marcações
     */
    public int getNumeroMarcacoes() {
        return numeroMarcacoes;
    }

    /**
     * Devolve o valor total gasto pelo sócio.
     *
     * @return Total gasto em euros
     */
    public double getTotalGasto() {
        return totalGasto;
    }

    /**
     * Devolve o valor total poupado pelo sócio graças aos descontos.
     *
     * @return Total poupado em euros
     */
    public double getTotalPoupado() {
        return totalPoupado;
    }

    /**
     * Devolve uma linha de texto com o resumo dos valores do sócio.
     *
     * @return String com número, nome, marcações, total gasto e total poupado
     */
    @Override
    public String toString() {
        return String.format("Sócio nº %-3d %-22s | Marcações: %2d | Gasto: %7.2f€ | Poupado: %6.2f€",
                socio.getNumeroSocio(), socio.getNome(), numeroMarcacoes, totalGasto, totalPoupado);
    }
}

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Classe que representa a marcação de uma atividade por parte de um sócio numa determinada
 * data e hora.
 * <p>
 * O custo base e a taxa de desconto são obtidos polimorficamente da atividade e do sócio no
 * momento da marcação e ficam guardados: se os preços ou a idade do sócio mudarem no futuro,
 * as marcações antigas mantêm o valor que foi efetivamente cobrado.
 * <p>
 * Implementa {@link Serializable} para ser guardada no ficheiro marcacoes.obj e
 * {@link Comparable} para permitir ordenar marcações pelo custo final.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class Marcacao implements Serializable, Comparable<Marcacao> {

    /**
     * Versão da classe para efeitos de serialização.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Sócio associado à marcação.
     */
    private final Socio socio;

    /**
     * Atividade associada à marcação.
     */
    private final Atividade atividade;

    /**
     * Data e hora da marcação.
     */
    private final LocalDateTime dataHora;

    /**
     * Custo base da atividade no momento da marcação (em euros).
     */
    private final double custoBase;

    /**
     * Taxa de desconto do sócio no momento da marcação (entre 0.0 e 1.0).
     */
    private final double taxaDesconto;

    /**
     * Cria uma nova marcação. O custo base e a taxa de desconto são pedidos à atividade e ao
     * sócio, sem ser necessário saber de que subclasse são (polimorfismo).
     *
     * @param socio     Sócio que efetua a marcação
     * @param atividade Atividade marcada
     * @param dataHora  Data e hora da marcação
     * @throws IllegalArgumentException se algum dos argumentos for nulo
     */
    public Marcacao(Socio socio, Atividade atividade, LocalDateTime dataHora) {
        // Os testes "== null" evitam um NullPointerException aqui; a validação propriamente
        // dita (com mensagem de erro) é feita no construtor privado.
        this(socio, atividade, dataHora,
                atividade == null ? 0.0 : atividade.getCustoBase(),
                socio == null ? 0.0 : socio.getTaxaDesconto());
    }

    /**
     * Construtor completo, usado internamente para criar cópias que mantêm os valores
     * originalmente cobrados (ver {@link #reassociar(Socio, Atividade)}).
     *
     * @param socio        Sócio que efetua a marcação
     * @param atividade    Atividade marcada
     * @param dataHora     Data e hora da marcação
     * @param custoBase    Custo base em euros
     * @param taxaDesconto Taxa de desconto do sócio
     */
    private Marcacao(Socio socio, Atividade atividade, LocalDateTime dataHora,
                     double custoBase, double taxaDesconto) {
        Validacao.naoNulo(socio, "sócio");
        Validacao.naoNulo(atividade, "atividade");
        Validacao.naoNulo(dataHora, "data e hora da marcação");
        this.socio = socio;
        this.atividade = atividade;
        this.dataHora = dataHora;
        this.custoBase = custoBase;
        this.taxaDesconto = taxaDesconto;
    }

    /**
     * Cria uma cópia desta marcação associada a outro sócio e a outra atividade, mantendo a
     * data e os valores cobrados.
     * <p>
     * É usado depois de ler o ficheiro de objetos: a leitura cria cópias novas dos sócios e
     * atividades, e é preciso voltar a ligar cada marcação aos objetos carregados dos
     * ficheiros de texto, para que exista um único objeto por sócio e por atividade.
     *
     * @param novoSocio     Sócio (já carregado) com o mesmo número
     * @param novaAtividade Atividade (já carregada) com o mesmo código
     * @return Nova marcação com as referências atualizadas
     */
    public Marcacao reassociar(Socio novoSocio, Atividade novaAtividade) {
        return new Marcacao(novoSocio, novaAtividade, dataHora, custoBase, taxaDesconto);
    }

    /**
     * Devolve o sócio associado à marcação.
     *
     * @return Sócio da marcação
     */
    public Socio getSocio() {
        return socio;
    }

    /**
     * Devolve a atividade associada à marcação.
     *
     * @return Atividade da marcação
     */
    public Atividade getAtividade() {
        return atividade;
    }

    /**
     * Devolve a data e hora da marcação.
     *
     * @return Data e hora da marcação
     */
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    /**
     * Devolve o custo base da atividade no momento da marcação.
     *
     * @return Custo base em euros
     */
    public double getCustoBase() {
        return custoBase;
    }

    /**
     * Devolve a taxa de desconto aplicada na marcação.
     *
     * @return Taxa de desconto (entre 0.0 e 1.0)
     */
    public double getTaxaDesconto() {
        return taxaDesconto;
    }

    /**
     * Calcula o valor poupado graças ao desconto, arredondado ao cêntimo.
     *
     * @return Valor do desconto em euros
     */
    public double calcularValorDesconto() {
        return Math.round(custoBase * taxaDesconto * 100) / 100.0;
    }

    /**
     * Calcula o custo final da marcação depois de aplicado o desconto.
     *
     * @return Custo final em euros
     */
    public double calcularCustoFinal() {
        return custoBase - calcularValorDesconto();
    }

    /**
     * Compara duas marcações pelo custo final (ordem natural: do mais barato para o mais caro).
     *
     * @param outra Marcação a comparar
     * @return Valor negativo, zero ou positivo se esta marcação custar menos, o mesmo ou mais
     */
    @Override
    public int compareTo(Marcacao outra) {
        return Double.compare(calcularCustoFinal(), outra.calcularCustoFinal());
    }

    /**
     * Devolve uma representação textual completa da marcação e respetivos custos.
     *
     * @return String com os dados da marcação
     */
    @Override
    public String toString() {
        return String.format("%s | Sócio nº %d (%s) | %s [cód. %d] | Base: %.2f€ | Desconto %d%%: -%.2f€ | Final: %.2f€",
                DataHora.formatar(dataHora), socio.getNumeroSocio(), socio.getNome(),
                atividade.getNome(), atividade.getCodigo(), custoBase, Math.round(taxaDesconto * 100),
                calcularValorDesconto(), calcularCustoFinal());
    }
}

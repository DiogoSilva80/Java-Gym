import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Classe abstrata que representa uma atividade genérica do ginásio POOGym.
 * <p>
 * Cada subclasse define o seu custo base ({@link #getCustoBase()}) e a sua categoria
 * ({@link #getCategoria()}). As regras de lotação são dadas por
 * {@link #aceitaMaisMarcacoes(int)}: por omissão uma atividade não tem limite, e as
 * subclasses com lotação (aulas de grupo) redefinem esse método.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public abstract class Atividade implements Serializable, RegistoTexto {

    /**
     * Versão da classe para efeitos de serialização.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Código único da atividade.
     */
    private final int codigo;

    /**
     * Nome da atividade.
     */
    private final String nome;

    /**
     * Instrutor responsável pela atividade.
     */
    private final Instrutor instrutor;

    /**
     * Data e hora de início da atividade.
     */
    private final LocalDateTime dataHoraInicio;

    /**
     * Duração da atividade em minutos.
     */
    private final int duracaoMinutos;

    /**
     * Construtor usado pelas subclasses para inicializar os dados comuns a todas as atividades.
     *
     * @param codigo         Código único da atividade (maior do que zero)
     * @param nome           Nome da atividade
     * @param instrutor      Instrutor responsável
     * @param dataHoraInicio Data e hora de início
     * @param duracaoMinutos Duração em minutos (maior do que zero)
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    protected Atividade(int codigo, String nome, Instrutor instrutor, LocalDateTime dataHoraInicio,
                        int duracaoMinutos) {
        Validacao.naoNulo(instrutor, "instrutor");
        Validacao.naoNulo(dataHoraInicio, "data e hora de início");
        this.codigo = Validacao.positivo(codigo, "código da atividade");
        this.nome = Validacao.textoObrigatorio(nome, "nome da atividade");
        this.instrutor = instrutor;
        this.dataHoraInicio = dataHoraInicio;
        this.duracaoMinutos = Validacao.positivo(duracaoMinutos, "duração");
    }

    /**
     * Devolve o código único da atividade.
     *
     * @return Código da atividade
     */
    public int getCodigo() {
        return codigo;
    }

    /**
     * Devolve o nome da atividade.
     *
     * @return Nome da atividade
     */
    public String getNome() {
        return nome;
    }

    /**
     * Devolve o instrutor responsável pela atividade.
     *
     * @return Instrutor responsável
     */
    public Instrutor getInstrutor() {
        return instrutor;
    }

    /**
     * Devolve a data e hora de início da atividade.
     *
     * @return Data e hora de início
     */
    public LocalDateTime getDataHoraInicio() {
        return dataHoraInicio;
    }

    /**
     * Devolve a duração da atividade em minutos.
     *
     * @return Duração em minutos
     */
    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    /**
     * Devolve o custo base (em euros) de uma sessão desta atividade, antes de descontos.
     *
     * @return Custo base em euros
     */
    public abstract double getCustoBase();

    /**
     * Devolve a categoria da atividade (ex.: "Aula de grupo" ou "Personal training"),
     * usada nas listagens, no resumo e na faturação por categoria.
     *
     * @return Categoria da atividade
     */
    public abstract String getCategoria();

    /**
     * Indica se a atividade aceita mais uma marcação, sabendo quantas já tem.
     * Por omissão não existe limite de participantes.
     *
     * @param marcacoesAtuais Número de marcações já existentes para esta atividade
     * @return {@code true} se ainda for possível marcar
     */
    public boolean aceitaMaisMarcacoes(int marcacoesAtuais) {
        return true;
    }

    /**
     * Descreve a ocupação da atividade para as listagens.
     *
     * @param marcacoesAtuais Número de marcações já existentes para esta atividade
     * @return Texto com a ocupação (ex.: "Marcações: 2")
     */
    public String descreverOcupacao(int marcacoesAtuais) {
        return "Marcações: " + marcacoesAtuais;
    }

    /**
     * Devolve os campos comuns a todas as atividades no formato dos ficheiros de texto
     * (codigo;nome;codigoInstrutor;dataHora;duracao). As subclasses acrescentam o tipo e os
     * seus próprios campos.
     *
     * @return Campos comuns separados por {@link RegistoTexto#SEPARADOR}
     */
    protected String camposComunsTexto() {
        return codigo + SEPARADOR + nome + SEPARADOR + instrutor.getCodigo() + SEPARADOR
                + DataHora.formatar(dataHoraInicio) + SEPARADOR + duracaoMinutos;
    }

    /**
     * Devolve uma representação textual dos dados comuns da atividade, incluindo a categoria
     * e o custo base (obtidos polimorficamente a partir da subclasse).
     *
     * @return String com os dados comuns da atividade
     */
    @Override
    public String toString() {
        return String.format("[%-17s] Cód. %-2d | %s | Instrutor: %s | Início: %s | Duração: %d min | Custo base: %.2f€",
                getCategoria(), codigo, nome, instrutor.getNome(), DataHora.formatar(dataHoraInicio),
                duracaoMinutos, getCustoBase());
    }
}

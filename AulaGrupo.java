import java.time.LocalDateTime;

/**
 * Subclasse que representa uma aula de grupo do ginásio, com uma modalidade e uma
 * capacidade máxima de participantes.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class AulaGrupo extends Atividade {

    /**
     * Identificador deste tipo de atividade na primeira coluna do ficheiro atividades.txt.
     */
    public static final String CODIGO_FICHEIRO = "GRUPO";

    /**
     * Versão da classe para efeitos de serialização.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Modalidade da aula de grupo (Yoga, Spinning, Zumba ou CrossFit).
     */
    private final Modalidade modalidade;

    /**
     * Capacidade máxima de participantes na aula de grupo.
     */
    private final int capacidadeMaxima;

    /**
     * Construtor da classe AulaGrupo.
     *
     * @param codigo           Código único da atividade
     * @param nome             Nome da aula de grupo
     * @param instrutor        Instrutor responsável
     * @param dataHoraInicio   Data e hora de início
     * @param duracaoMinutos   Duração em minutos
     * @param modalidade       Modalidade da aula
     * @param capacidadeMaxima Lotação máxima de participantes (maior do que zero)
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    public AulaGrupo(int codigo, String nome, Instrutor instrutor, LocalDateTime dataHoraInicio,
                     int duracaoMinutos, Modalidade modalidade, int capacidadeMaxima) {
        super(codigo, nome, instrutor, dataHoraInicio, duracaoMinutos);
        Validacao.naoNulo(modalidade, "modalidade");
        this.modalidade = modalidade;
        this.capacidadeMaxima = Validacao.positivo(capacidadeMaxima, "capacidade máxima");
    }

    /**
     * Devolve a modalidade da aula de grupo.
     *
     * @return Modalidade da aula
     */
    public Modalidade getModalidade() {
        return modalidade;
    }

    /**
     * Devolve a capacidade máxima de participantes da aula de grupo.
     *
     * @return Capacidade máxima
     */
    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    /**
     * Devolve o custo base da aula, que depende da modalidade.
     *
     * @return Custo base em euros
     */
    @Override
    public double getCustoBase() {
        return modalidade.getCustoBase();
    }

    /**
     * Devolve a categoria desta atividade.
     *
     * @return "Aula de grupo"
     */
    @Override
    public String getCategoria() {
        return "Aula de grupo";
    }

    /**
     * Uma aula de grupo só aceita marcações enquanto não atingir a capacidade máxima.
     *
     * @param marcacoesAtuais Número de marcações já existentes para esta aula
     * @return {@code true} se ainda houver lugares
     */
    @Override
    public boolean aceitaMaisMarcacoes(int marcacoesAtuais) {
        return marcacoesAtuais < capacidadeMaxima;
    }

    /**
     * Descreve a ocupação da aula, indicando os inscritos face à capacidade máxima.
     *
     * @param marcacoesAtuais Número de marcações já existentes para esta aula
     * @return Texto com a ocupação (ex.: "Inscritos: 3/12")
     */
    @Override
    public String descreverOcupacao(int marcacoesAtuais) {
        return "Inscritos: " + marcacoesAtuais + "/" + capacidadeMaxima;
    }

    /**
     * Devolve a linha que representa esta aula no ficheiro atividades.txt:
     * GRUPO;codigo;nome;codigoInstrutor;dataHora;duracao;MODALIDADE;capacidade
     *
     * @return Linha de texto da aula de grupo
     */
    @Override
    public String paraLinhaTexto() {
        return CODIGO_FICHEIRO + SEPARADOR + camposComunsTexto() + SEPARADOR + modalidade.name()
                + SEPARADOR + capacidadeMaxima;
    }

    /**
     * Devolve uma representação textual completa da aula de grupo.
     *
     * @return String com os dados da aula de grupo
     */
    @Override
    public String toString() {
        return super.toString() + " | Modalidade: " + modalidade + " | Capacidade: " + capacidadeMaxima;
    }
}

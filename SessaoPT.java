import java.time.LocalDateTime;

/**
 * Subclasse que representa uma sessão de Personal Training (PT) do ginásio, caracterizada
 * pelo nível do treino.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class SessaoPT extends Atividade {

    /**
     * Identificador deste tipo de atividade na primeira coluna do ficheiro atividades.txt.
     */
    public static final String CODIGO_FICHEIRO = "PT";

    /**
     * Versão da classe para efeitos de serialização.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Nível do treino (Iniciação, Intermédio ou Avançado).
     */
    private final NivelPT nivel;

    /**
     * Construtor da classe SessaoPT.
     *
     * @param codigo         Código único da atividade
     * @param nome           Nome da sessão de PT
     * @param instrutor      Personal trainer responsável
     * @param dataHoraInicio Data e hora de início
     * @param duracaoMinutos Duração em minutos
     * @param nivel          Nível da sessão de treino
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    public SessaoPT(int codigo, String nome, Instrutor instrutor, LocalDateTime dataHoraInicio,
                    int duracaoMinutos, NivelPT nivel) {
        super(codigo, nome, instrutor, dataHoraInicio, duracaoMinutos);
        Validacao.naoNulo(nivel, "nível");
        this.nivel = nivel;
    }

    /**
     * Devolve o nível da sessão de Personal Training.
     *
     * @return Nível do treino
     */
    public NivelPT getNivel() {
        return nivel;
    }

    /**
     * Devolve o custo base da sessão, que depende do nível.
     *
     * @return Custo base em euros
     */
    @Override
    public double getCustoBase() {
        return nivel.getCustoBase();
    }

    /**
     * Devolve a categoria desta atividade.
     *
     * @return "Personal training"
     */
    @Override
    public String getCategoria() {
        return "Personal training";
    }

    /**
     * Devolve a linha que representa esta sessão no ficheiro atividades.txt:
     * PT;codigo;nome;codigoInstrutor;dataHora;duracao;NIVEL
     *
     * @return Linha de texto da sessão de PT
     */
    @Override
    public String paraLinhaTexto() {
        return CODIGO_FICHEIRO + SEPARADOR + camposComunsTexto() + SEPARADOR + nivel.name();
    }

    /**
     * Devolve uma representação textual completa da sessão de Personal Training.
     *
     * @return String com os dados da sessão de PT
     */
    @Override
    public String toString() {
        return super.toString() + " | Nível: " + nivel;
    }
}

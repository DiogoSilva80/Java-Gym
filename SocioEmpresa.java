/**
 * Subclasse que representa um sócio inscrito ao abrigo de um protocolo empresarial.
 * Beneficia de um desconto fixo de 20% em todas as marcações.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class SocioEmpresa extends Socio {

    /**
     * Identificador deste tipo de sócio na primeira coluna do ficheiro socios.txt.
     */
    public static final String CODIGO_FICHEIRO = "EMPRESA";

    /**
     * Versão da classe para efeitos de serialização.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Taxa de desconto fixa atribuída aos sócios empresa (20%).
     */
    private static final double DESCONTO_FIXO = 0.20;

    /**
     * Nome da empresa parceira.
     */
    private final String nomeEmpresa;

    /**
     * Número de Identificação Fiscal (NIF) da empresa parceira.
     */
    private final String nifEmpresa;

    /**
     * Construtor da classe SocioEmpresa.
     *
     * @param numeroSocio Número único do sócio
     * @param nome        Nome do sócio
     * @param email       E-mail do sócio
     * @param nomeEmpresa Nome da empresa parceira
     * @param nifEmpresa  NIF da empresa parceira (9 dígitos)
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    public SocioEmpresa(int numeroSocio, String nome, String email, String nomeEmpresa, String nifEmpresa) {
        super(numeroSocio, nome, email);
        this.nomeEmpresa = Validacao.textoObrigatorio(nomeEmpresa, "nome da empresa");
        this.nifEmpresa = Validacao.nif(nifEmpresa);
    }

    /**
     * Devolve o nome da empresa parceira.
     *
     * @return Nome da empresa
     */
    public String getNomeEmpresa() {
        return nomeEmpresa;
    }

    /**
     * Devolve o NIF da empresa parceira.
     *
     * @return NIF da empresa
     */
    public String getNifEmpresa() {
        return nifEmpresa;
    }

    /**
     * Devolve a taxa de desconto fixa aplicável ao sócio empresa.
     *
     * @return Taxa de desconto (0.20)
     */
    @Override
    public double getTaxaDesconto() {
        return DESCONTO_FIXO;
    }

    /**
     * Devolve o tipo deste sócio.
     *
     * @return "Empresa"
     */
    @Override
    public String getTipo() {
        return "Empresa";
    }

    /**
     * Devolve a linha que representa este sócio no ficheiro socios.txt:
     * EMPRESA;numero;nome;email;nomeEmpresa;nifEmpresa
     *
     * @return Linha de texto do sócio empresa
     */
    @Override
    public String paraLinhaTexto() {
        return CODIGO_FICHEIRO + SEPARADOR + camposComunsTexto() + SEPARADOR + nomeEmpresa + SEPARADOR + nifEmpresa;
    }

    /**
     * Devolve uma representação textual completa do sócio empresa.
     *
     * @return String com os dados do sócio empresa
     */
    @Override
    public String toString() {
        return super.toString() + " | Empresa: " + nomeEmpresa + " (NIF: " + nifEmpresa + ")";
    }
}

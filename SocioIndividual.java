import java.time.LocalDate;

/**
 * Subclasse que representa um sócio individual do ginásio.
 * Beneficia de um desconto que depende da idade: 10% se tiver menos de 18 anos e 15% se
 * tiver 65 anos ou mais; nos restantes casos não tem desconto.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class SocioIndividual extends Socio {

    /**
     * Identificador deste tipo de sócio na primeira coluna do ficheiro socios.txt.
     */
    public static final String CODIGO_FICHEIRO = "INDIVIDUAL";

    /**
     * Ano de nascimento mais antigo aceite.
     */
    public static final int ANO_MINIMO = 1900;

    /**
     * Versão da classe para efeitos de serialização.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Idade a partir da qual o sócio deixa de ter desconto jovem.
     */
    private static final int IDADE_JOVEM = 18;

    /**
     * Idade a partir da qual o sócio tem desconto sénior.
     */
    private static final int IDADE_SENIOR = 65;

    /**
     * Taxa de desconto para sócios com menos de 18 anos (10%).
     */
    private static final double DESCONTO_JOVEM = 0.10;

    /**
     * Taxa de desconto para sócios com 65 anos ou mais (15%).
     */
    private static final double DESCONTO_SENIOR = 0.15;

    /**
     * Ano de nascimento do sócio individual.
     */
    private final int anoNascimento;

    /**
     * Construtor da classe SocioIndividual.
     *
     * @param numeroSocio   Número único do sócio
     * @param nome          Nome do sócio
     * @param email         E-mail do sócio
     * @param anoNascimento Ano de nascimento (entre {@value #ANO_MINIMO} e o ano atual)
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    public SocioIndividual(int numeroSocio, String nome, String email, int anoNascimento) {
        super(numeroSocio, nome, email);
        int anoAtual = LocalDate.now().getYear();
        if (anoNascimento < ANO_MINIMO || anoNascimento > anoAtual) {
            throw new IllegalArgumentException("Ano de nascimento inválido: " + anoNascimento
                    + " (deve estar entre " + ANO_MINIMO + " e " + anoAtual + ").");
        }
        this.anoNascimento = anoNascimento;
    }

    /**
     * Devolve o ano de nascimento do sócio.
     *
     * @return Ano de nascimento
     */
    public int getAnoNascimento() {
        return anoNascimento;
    }

    /**
     * Calcula a idade do sócio com base no ano atual (obtido do relógio do sistema).
     *
     * @return Idade do sócio em anos
     */
    public int calcularIdade() {
        return LocalDate.now().getYear() - anoNascimento;
    }

    /**
     * Calcula a taxa de desconto do sócio individual com base na idade:
     * menos de 18 anos: 10%; 65 anos ou mais: 15%; restantes: 0%.
     *
     * @return Taxa de desconto (0.0, 0.10 ou 0.15)
     */
    @Override
    public double getTaxaDesconto() {
        int idade = calcularIdade();
        if (idade < IDADE_JOVEM) {
            return DESCONTO_JOVEM;
        }
        if (idade >= IDADE_SENIOR) {
            return DESCONTO_SENIOR;
        }
        return 0.0;
    }

    /**
     * Devolve o tipo deste sócio.
     *
     * @return "Individual"
     */
    @Override
    public String getTipo() {
        return "Individual";
    }

    /**
     * Devolve a linha que representa este sócio no ficheiro socios.txt:
     * INDIVIDUAL;numero;nome;email;anoNascimento
     *
     * @return Linha de texto do sócio individual
     */
    @Override
    public String paraLinhaTexto() {
        return CODIGO_FICHEIRO + SEPARADOR + camposComunsTexto() + SEPARADOR + anoNascimento;
    }

    /**
     * Devolve uma representação textual completa do sócio individual.
     *
     * @return String com os dados do sócio individual
     */
    @Override
    public String toString() {
        return super.toString() + " | Ano nasc.: " + anoNascimento + " (" + calcularIdade() + " anos)";
    }
}

import java.io.Serializable;

/**
 * Classe abstrata que representa um sócio genérico do ginásio POOGym.
 * <p>
 * Não faz sentido existir um "sócio" que não seja individual nem empresa, por isso a classe
 * é abstrata. Cada subclasse define a sua taxa de desconto ({@link #getTaxaDesconto()}) e o
 * seu tipo ({@link #getTipo()}); o resto da aplicação trabalha apenas com referências do tipo
 * {@code Socio} e o método correto é escolhido em tempo de execução (polimorfismo).
 * <p>
 * Implementa {@link Serializable} porque as marcações, que referenciam sócios, são guardadas
 * num ficheiro de objetos, e {@link RegistoTexto} porque os sócios são guardados em texto.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public abstract class Socio implements Serializable, RegistoTexto {

    /**
     * Versão da classe para efeitos de serialização.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Número único identificativo do sócio.
     */
    private final int numeroSocio;

    /**
     * Nome completo do sócio.
     */
    private final String nome;

    /**
     * Endereço de e-mail do sócio.
     */
    private final String email;

    /**
     * Construtor usado pelas subclasses para inicializar os dados comuns a todos os sócios.
     *
     * @param numeroSocio Número único do sócio (maior do que zero)
     * @param nome        Nome do sócio
     * @param email       E-mail do sócio
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    protected Socio(int numeroSocio, String nome, String email) {
        this.numeroSocio = Validacao.positivo(numeroSocio, "número de sócio");
        this.nome = Validacao.textoObrigatorio(nome, "nome");
        this.email = Validacao.email(email);
    }

    /**
     * Devolve o número único do sócio.
     *
     * @return Número de sócio
     */
    public int getNumeroSocio() {
        return numeroSocio;
    }

    /**
     * Devolve o nome do sócio.
     *
     * @return Nome do sócio
     */
    public String getNome() {
        return nome;
    }

    /**
     * Devolve o endereço de e-mail do sócio.
     *
     * @return E-mail do sócio
     */
    public String getEmail() {
        return email;
    }

    /**
     * Devolve a taxa de desconto que se aplica a todas as marcações deste sócio.
     *
     * @return Taxa de desconto entre 0.0 e 1.0 (ex.: 0.20 para 20%)
     */
    public abstract double getTaxaDesconto();

    /**
     * Devolve a designação do tipo de sócio (ex.: "Individual" ou "Empresa"), usada nas
     * listagens e no resumo de registos.
     *
     * @return Tipo de sócio
     */
    public abstract String getTipo();

    /**
     * Devolve os campos comuns a todos os sócios no formato dos ficheiros de texto
     * (numero;nome;email). As subclasses acrescentam o tipo e os seus próprios campos.
     *
     * @return Campos comuns separados por {@link RegistoTexto#SEPARADOR}
     */
    protected String camposComunsTexto() {
        return numeroSocio + SEPARADOR + nome + SEPARADOR + email;
    }

    /**
     * Devolve uma representação textual dos dados comuns do sócio, incluindo o tipo e a
     * taxa de desconto (obtidos polimorficamente a partir da subclasse).
     *
     * @return String com tipo, número, nome, e-mail e desconto do sócio
     */
    @Override
    public String toString() {
        return String.format("[%-10s] Sócio nº %-3d | Nome: %s | E-mail: %s | Desconto: %d%%",
                getTipo(), numeroSocio, nome, email, Math.round(getTaxaDesconto() * 100));
    }
}

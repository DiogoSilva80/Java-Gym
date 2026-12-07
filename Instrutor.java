import java.io.Serializable;

/**
 * Classe que representa um instrutor ou personal trainer do ginásio.
 * <p>
 * Cada instrutor tem um código único, usado no ficheiro atividades.txt para indicar o
 * instrutor responsável por cada atividade.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class Instrutor implements Serializable, RegistoTexto {

    /**
     * Versão da classe para efeitos de serialização.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Código único do instrutor.
     */
    private final int codigo;

    /**
     * Nome do instrutor.
     */
    private final String nome;

    /**
     * Género do instrutor.
     */
    private final String genero;

    /**
     * Texto descritivo com a lista de cursos e formações do instrutor.
     */
    private final String formacao;

    /**
     * Construtor da classe Instrutor.
     *
     * @param codigo   Código único do instrutor (maior do que zero)
     * @param nome     Nome do instrutor
     * @param genero   Género do instrutor
     * @param formacao Lista de cursos e formações do instrutor
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    public Instrutor(int codigo, String nome, String genero, String formacao) {
        this.codigo = Validacao.positivo(codigo, "código do instrutor");
        this.nome = Validacao.textoObrigatorio(nome, "nome do instrutor");
        this.genero = Validacao.textoObrigatorio(genero, "género");
        this.formacao = Validacao.textoObrigatorio(formacao, "formação");
    }

    /**
     * Devolve o código único do instrutor.
     *
     * @return Código do instrutor
     */
    public int getCodigo() {
        return codigo;
    }

    /**
     * Devolve o nome do instrutor.
     *
     * @return Nome do instrutor
     */
    public String getNome() {
        return nome;
    }

    /**
     * Devolve o género do instrutor.
     *
     * @return Género do instrutor
     */
    public String getGenero() {
        return genero;
    }

    /**
     * Devolve a formação do instrutor.
     *
     * @return Cursos e formações do instrutor
     */
    public String getFormacao() {
        return formacao;
    }

    /**
     * Devolve a linha que representa este instrutor no ficheiro instrutores.txt:
     * codigo;nome;genero;formacao
     *
     * @return Linha de texto do instrutor
     */
    @Override
    public String paraLinhaTexto() {
        return codigo + SEPARADOR + nome + SEPARADOR + genero + SEPARADOR + formacao;
    }

    /**
     * Devolve uma representação textual dos dados do instrutor.
     *
     * @return String com o código, nome, género e formação do instrutor
     */
    @Override
    public String toString() {
        return String.format("Cód. %-2d | Instrutor: %s | Género: %s | Formação: %s", codigo, nome, genero, formacao);
    }
}

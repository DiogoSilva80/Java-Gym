/**
 * Classe utilitária com as regras de validação partilhadas pelas classes do modelo.
 * <p>
 * Os métodos lançam {@link IllegalArgumentException} quando o valor recebido é inválido,
 * o que impede a criação de objetos com dados incoerentes, venham eles do teclado ou dos
 * ficheiros de texto. Os métodos são estáticos porque não dependem do estado de nenhum
 * objeto; por esse motivo, a classe não pode ser instanciada.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public final class Validacao {

    /**
     * Número de dígitos de um NIF português.
     */
    private static final int DIGITOS_NIF = 9;

    /**
     * Construtor privado: a classe só tem métodos estáticos e não deve ser instanciada.
     */
    private Validacao() {
    }

    /**
     * Verifica que um texto obrigatório está preenchido e não contém o separador dos
     * ficheiros de texto (que corromperia o ficheiro ao ser guardado).
     *
     * @param valor Texto a validar
     * @param campo Nome do campo, usado na mensagem de erro
     * @return O texto sem espaços nas extremidades
     * @throws IllegalArgumentException se o texto for nulo, vazio ou contiver o separador
     */
    public static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("O campo '" + campo + "' é obrigatório.");
        }
        if (valor.contains(RegistoTexto.SEPARADOR)) {
            throw new IllegalArgumentException("O campo '" + campo + "' não pode conter o carácter '"
                    + RegistoTexto.SEPARADOR + "'.");
        }
        return valor.trim();
    }

    /**
     * Verifica que um número inteiro é estritamente positivo.
     *
     * @param valor Valor a validar
     * @param campo Nome do campo, usado na mensagem de erro
     * @return O próprio valor, se for válido
     * @throws IllegalArgumentException se o valor for menor ou igual a zero
     */
    public static int positivo(int valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O campo '" + campo + "' tem de ser maior do que zero.");
        }
        return valor;
    }

    /**
     * Verifica que uma referência obrigatória não é nula.
     *
     * @param objeto Objeto a validar
     * @param campo  Nome do campo, usado na mensagem de erro
     * @throws IllegalArgumentException se o objeto for nulo
     */
    public static void naoNulo(Object objeto, String campo) {
        if (objeto == null) {
            throw new IllegalArgumentException("O campo '" + campo + "' é obrigatório.");
        }
    }

    /**
     * Verifica que um e-mail tem um formato válido (texto@dominio.ext, sem espaços).
     *
     * @param valor E-mail a validar
     * @return O e-mail sem espaços nas extremidades
     * @throws IllegalArgumentException se o e-mail estiver vazio ou mal formado
     */
    public static String email(String valor) {
        String email = textoObrigatorio(valor, "e-mail");
        // Exige exatamente um '@', sem espaços, e pelo menos um '.' no domínio
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("E-mail inválido: '" + email + "' (ex.: nome@dominio.pt).");
        }
        return email;
    }

    /**
     * Verifica que um NIF é composto exatamente por nove dígitos.
     *
     * @param valor NIF a validar
     * @return O NIF sem espaços nas extremidades
     * @throws IllegalArgumentException se o NIF não tiver nove dígitos
     */
    public static String nif(String valor) {
        String nif = textoObrigatorio(valor, "NIF");
        if (!nif.matches("\\d{" + DIGITOS_NIF + "}")) {
            throw new IllegalArgumentException("NIF inválido: '" + nif + "' (deve ter " + DIGITOS_NIF + " dígitos).");
        }
        return nif;
    }
}

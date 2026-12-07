import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Classe utilitária que centraliza a conversão entre texto e datas/horas
 * ({@link LocalDateTime}) no formato usado em toda a aplicação: {@value #PADRAO}.
 * <p>
 * Usar um único formato evita repetir o mesmo código na interface, nas classes do modelo
 * e na leitura dos ficheiros. A classe não guarda estado, por isso os métodos são estáticos.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public final class DataHora {

    /**
     * Padrão de data e hora apresentado ao utilizador.
     */
    public static final String PADRAO = "dd/mm/aaaa hh:mm";

    /**
     * Formatador estrito: rejeita datas inexistentes como 31/02/2026 ou 25:00.
     * ("uuuu" é o ano no modo estrito do {@link DateTimeFormatter}.)
     */
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    /**
     * Construtor privado: a classe só tem métodos estáticos e não deve ser instanciada.
     */
    private DataHora() {
    }

    /**
     * Converte um texto no formato {@value #PADRAO} numa data/hora.
     *
     * @param texto Texto a converter (ex.: "28/10/2026 18:00")
     * @return Data e hora correspondentes
     * @throws DateTimeParseException se o texto não respeitar o formato ou a data não existir
     */
    public static LocalDateTime converter(String texto) {
        return LocalDateTime.parse(texto.trim(), FORMATO);
    }

    /**
     * Converte uma data/hora em texto no formato {@value #PADRAO}.
     *
     * @param dataHora Data e hora a formatar
     * @return Texto formatado (ex.: "28/10/2026 18:00")
     */
    public static String formatar(LocalDateTime dataHora) {
        return dataHora.format(FORMATO);
    }
}

/**
 * Classe principal da aplicação POOGym.
 * <p>
 * No arranque carrega os dados dos ficheiros (funcionalidades 11 a 14), apresenta o menu
 * e, antes de terminar, guarda os dados (funcionalidade 15).
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class Main {

    /**
     * Construtor privado: a classe só serve de ponto de entrada e não deve ser instanciada.
     */
    private Main() {
    }

    /**
     * Ponto de entrada da aplicação.
     *
     * @param args Opcionalmente, o caminho da pasta com os ficheiros de dados
     *             (por omissão, a pasta onde a aplicação é executada)
     */
    public static void main(String[] args) {
        String pasta = args.length > 0 ? args[0] : ".";
        POOGym ginasio = new POOGym(new GestorFicheiros(pasta));
        ginasio.carregarDados();

        Menu menu = new Menu(ginasio);
        menu.executar();

        ginasio.guardarDados();
    }
}

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Interface de consola (menu) da aplicação POOGym. Lê e valida os dados introduzidos pelo
 * utilizador e pede ao {@link POOGym} que execute cada funcionalidade.
 * <p>
 * Na Fase 1 a interface era feita com métodos estáticos na classe Main, que recebiam o
 * ginásio e o Scanner como parâmetros; agora é um objeto que guarda essas referências como
 * atributos, evitando métodos estáticos desnecessários.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class Menu {

    /**
     * Duração máxima aceite para uma atividade, em minutos.
     */
    private static final int DURACAO_MAXIMA = 300;

    /**
     * Capacidade máxima aceite para uma aula de grupo.
     */
    private static final int CAPACIDADE_MAXIMA = 100;

    /**
     * Ginásio sobre o qual o menu atua.
     */
    private final POOGym ginasio;

    /**
     * Leitor da entrada padrão (teclado).
     */
    private final Scanner stdin;

    /**
     * Cria o menu para um ginásio, lendo os dados do teclado.
     *
     * @param ginasio Ginásio sobre o qual o menu atua
     */
    public Menu(POOGym ginasio) {
        this.ginasio = ginasio;
        this.stdin = new Scanner(System.in);
    }

    /**
     * Apresenta o menu e executa as opções escolhidas até o utilizador escolher sair.
     * Se a entrada de dados terminar inesperadamente (ex.: Ctrl+D/Ctrl+Z), o menu termina de
     * forma controlada para que os dados possam ser guardados.
     */
    public void executar() {
        int escolha = -1;
        try {
            while (escolha != 0) {
                mostrarOpcoes();
                escolha = lerInteiro("Escolha uma opção: ");
                executarOpcao(escolha);
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nA entrada de dados terminou. A sair da aplicação...");
        }
    }

    /**
     * Apresenta as opções do menu principal.
     */
    private void mostrarOpcoes() {
        System.out.println("\n================== MENU POOGym ==================");
        System.out.println(" 1 - Registar sócio");
        System.out.println(" 2 - Registar instrutor");
        System.out.println(" 3 - Registar atividade");
        System.out.println(" 4 - Listar sócios");
        System.out.println(" 5 - Listar atividades");
        System.out.println(" 6 - Criar marcação");
        System.out.println(" 7 - Listar marcações");
        System.out.println(" 8 - Resumo de registos");
        System.out.println(" 9 - Atividade mais popular");
        System.out.println("10 - Valores de um sócio (gasto e poupado)");
        System.out.println("11 - Marcações ordenadas por custo");
        System.out.println("12 - Valores de todos os sócios");
        System.out.println("13 - Faturação por categoria de atividade");
        System.out.println("14 - Sócio que mais poupou");
        System.out.println("15 - Listar instrutores");
        System.out.println(" 0 - Guardar e sair");
        System.out.println("=================================================");
    }

    /**
     * Executa a opção escolhida pelo utilizador.
     *
     * @param opcao Número da opção
     */
    private void executarOpcao(int opcao) {
        switch (opcao) {
            case 1 -> registarSocio();
            case 2 -> registarInstrutor();
            case 3 -> registarAtividade();
            case 4 -> ginasio.listarSocios();
            case 5 -> ginasio.listarAtividades();
            case 6 -> criarMarcacao();
            case 7 -> ginasio.listarMarcacoes();
            case 8 -> ginasio.apresentarResumo();
            case 9 -> ginasio.apresentarAtividadeMaisPopular();
            case 10 -> ginasio.apresentarValoresSocio(lerInteiro("Número do sócio a consultar: "));
            case 11 -> ginasio.listarMarcacoesPorCusto();
            case 12 -> ginasio.apresentarValoresTodosSocios();
            case 13 -> ginasio.apresentarFaturacaoPorCategoria();
            case 14 -> ginasio.apresentarSocioMaisPoupado();
            case 15 -> ginasio.listarInstrutores();
            case 0 -> System.out.println("A terminar a aplicação POOGym...");
            default -> System.out.println("Opção inválida! Escolha um número entre 0 e 15.");
        }
    }

    // ------------------------------------------------------------------------------------
    // Submenus
    // ------------------------------------------------------------------------------------

    /**
     * Funcionalidade 1: pede os dados e regista um sócio individual ou um sócio empresa.
     */
    private void registarSocio() {
        System.out.println("\n--- REGISTAR SÓCIO ---");
        System.out.println("1 - Sócio individual");
        System.out.println("2 - Sócio empresa");
        int tipo = lerInteiro("Tipo de sócio: ", 1, 2);
        String nome = lerTexto("Nome do sócio: ");
        String email = lerEmail("E-mail do sócio: ");
        try {
            Socio criado;
            if (tipo == 1) {
                int ano = lerInteiro("Ano de nascimento: ", SocioIndividual.ANO_MINIMO, LocalDate.now().getYear());
                criado = ginasio.registarSocioIndividual(nome, email, ano);
            } else {
                String nomeEmpresa = lerTexto("Nome da empresa parceira: ");
                String nif = lerNif("NIF da empresa (9 dígitos): ");
                criado = ginasio.registarSocioEmpresa(nome, email, nomeEmpresa, nif);
            }
            System.out.println("Sócio registado com sucesso:\n" + criado);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    /**
     * Funcionalidade 2: pede os dados e regista um instrutor.
     */
    private void registarInstrutor() {
        System.out.println("\n--- REGISTAR INSTRUTOR ---");
        String nome = lerTexto("Nome do instrutor: ");
        String genero = lerTexto("Género: ");
        String formacao = lerTexto("Formação (cursos e certificações): ");
        try {
            Instrutor criado = ginasio.registarInstrutor(nome, genero, formacao);
            System.out.println("Instrutor registado com sucesso:\n" + criado);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    /**
     * Funcionalidade 3: pede os dados e regista uma aula de grupo ou uma sessão de PT.
     */
    private void registarAtividade() {
        if (!ginasio.existemInstrutores()) {
            System.out.println("Erro: registe primeiro pelo menos um instrutor.");
            return;
        }
        System.out.println("\n--- REGISTAR ATIVIDADE ---");
        System.out.println("1 - Aula de grupo");
        System.out.println("2 - Sessão de Personal Training");
        int tipo = lerInteiro("Tipo de atividade: ", 1, 2);
        String nome = lerTexto("Nome da atividade: ");
        Instrutor instrutor = escolherInstrutor();
        if (instrutor == null) {
            System.out.println("Operação cancelada.");
            return;
        }
        LocalDateTime inicio = lerDataHora("Data e hora de início (" + DataHora.PADRAO + "): ", null);
        int duracao = lerInteiro("Duração em minutos: ", 1, DURACAO_MAXIMA);
        try {
            Atividade criada;
            if (tipo == 1) {
                Modalidade modalidade = escolherOpcao("Modalidades disponíveis:", Modalidade.values());
                int capacidade = lerInteiro("Capacidade máxima de participantes: ", 1, CAPACIDADE_MAXIMA);
                criada = ginasio.registarAulaGrupo(nome, instrutor, inicio, duracao, modalidade, capacidade);
            } else {
                NivelPT nivel = escolherOpcao("Níveis disponíveis:", NivelPT.values());
                criada = ginasio.registarSessaoPT(nome, instrutor, inicio, duracao, nivel);
            }
            System.out.println("Atividade registada com sucesso:\n" + criada);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    /**
     * Funcionalidade 6: associa um sócio a uma atividade numa data/hora e apresenta o custo
     * final da marcação.
     */
    private void criarMarcacao() {
        if (!ginasio.existemSocios() || !ginasio.existemAtividades()) {
            System.out.println("Erro: é preciso existir pelo menos um sócio e uma atividade.");
            return;
        }
        System.out.println("\n--- CRIAR MARCAÇÃO ---");
        Socio socio = escolherSocio();
        if (socio == null) {
            System.out.println("Operação cancelada.");
            return;
        }
        Atividade atividade = escolherAtividade();
        if (atividade == null) {
            System.out.println("Operação cancelada.");
            return;
        }
        String omissao = DataHora.formatar(atividade.getDataHoraInicio());
        LocalDateTime dataHora = lerDataHora("Data e hora da marcação (" + DataHora.PADRAO + ") [Enter = "
                + omissao + "]: ", atividade.getDataHoraInicio());
        try {
            Marcacao criada = ginasio.criarMarcacao(socio, atividade, dataHora);
            System.out.println("\nMarcação registada com sucesso:");
            System.out.println(criada);
        } catch (MarcacaoInvalidaException e) {
            System.out.println("Não foi possível criar a marcação: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------------------------
    // Escolha de sócios, instrutores e atividades
    // ------------------------------------------------------------------------------------

    /**
     * Lista os sócios e pede o número de um deles, até ser válido ou o utilizador cancelar.
     *
     * @return Sócio escolhido, ou {@code null} se o utilizador cancelar (0)
     */
    private Socio escolherSocio() {
        ginasio.listarSocios();
        while (true) {
            int numero = lerInteiro("Número do sócio (0 para cancelar): ");
            if (numero == 0) {
                return null;
            }
            Socio socio = ginasio.procurarSocio(numero);
            if (socio != null) {
                return socio;
            }
            System.out.println("Não existe nenhum sócio com o número " + numero + ".");
        }
    }

    /**
     * Lista os instrutores e pede o código de um deles, até ser válido ou o utilizador cancelar.
     *
     * @return Instrutor escolhido, ou {@code null} se o utilizador cancelar (0)
     */
    private Instrutor escolherInstrutor() {
        ginasio.listarInstrutores();
        while (true) {
            int codigo = lerInteiro("Código do instrutor (0 para cancelar): ");
            if (codigo == 0) {
                return null;
            }
            Instrutor instrutor = ginasio.procurarInstrutor(codigo);
            if (instrutor != null) {
                return instrutor;
            }
            System.out.println("Não existe nenhum instrutor com o código " + codigo + ".");
        }
    }

    /**
     * Lista as atividades e pede o código de uma delas, até ser válido ou o utilizador cancelar.
     *
     * @return Atividade escolhida, ou {@code null} se o utilizador cancelar (0)
     */
    private Atividade escolherAtividade() {
        ginasio.listarAtividades();
        while (true) {
            int codigo = lerInteiro("Código da atividade (0 para cancelar): ");
            if (codigo == 0) {
                return null;
            }
            Atividade atividade = ginasio.procurarAtividade(codigo);
            if (atividade != null) {
                return atividade;
            }
            System.out.println("Não existe nenhuma atividade com o código " + codigo + ".");
        }
    }

    /**
     * Apresenta uma lista numerada de opções e devolve a escolhida. É genérico ({@code <T>})
     * para servir tanto para modalidades como para níveis de PT.
     *
     * @param <T>    Tipo das opções
     * @param titulo Título a apresentar antes das opções
     * @param opcoes Opções disponíveis
     * @return Opção escolhida
     */
    private <T> T escolherOpcao(String titulo, T[] opcoes) {
        System.out.println(titulo);
        for (int i = 0; i < opcoes.length; i++) {
            System.out.println("  " + (i + 1) + " - " + opcoes[i]);
        }
        return opcoes[lerInteiro("Opção: ", 1, opcoes.length) - 1];
    }

    // ------------------------------------------------------------------------------------
    // Leitura e validação de dados do teclado
    // ------------------------------------------------------------------------------------

    /**
     * Lê um número inteiro, repetindo o pedido enquanto o valor não for um inteiro.
     *
     * @param mensagem Mensagem a apresentar ao utilizador
     * @return Número inteiro lido
     * @throws NoSuchElementException se a entrada de dados terminar
     */
    private int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = stdin.nextLine().trim();
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido: introduza um número inteiro.");
            }
        }
    }

    /**
     * Lê um número inteiro dentro de um intervalo, repetindo o pedido enquanto for inválido.
     *
     * @param mensagem Mensagem a apresentar ao utilizador
     * @param minimo   Valor mínimo aceite
     * @param maximo   Valor máximo aceite
     * @return Número inteiro lido, entre o mínimo e o máximo
     */
    private int lerInteiro(String mensagem, int minimo, int maximo) {
        while (true) {
            int valor = lerInteiro(mensagem);
            if (valor >= minimo && valor <= maximo) {
                return valor;
            }
            System.out.println("O valor deve estar entre " + minimo + " e " + maximo + ".");
        }
    }

    /**
     * Lê um texto não vazio e sem o separador dos ficheiros, repetindo o pedido se necessário.
     *
     * @param mensagem Mensagem a apresentar ao utilizador
     * @return Texto lido, sem espaços nas extremidades
     */
    private String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = stdin.nextLine().trim();
            if (texto.isEmpty()) {
                System.out.println("Este campo é obrigatório.");
            } else if (texto.contains(RegistoTexto.SEPARADOR)) {
                System.out.println("O texto não pode conter o carácter '" + RegistoTexto.SEPARADOR + "'.");
            } else {
                return texto;
            }
        }
    }

    /**
     * Lê um e-mail, repetindo o pedido enquanto não tiver um formato válido.
     *
     * @param mensagem Mensagem a apresentar ao utilizador
     * @return E-mail válido
     */
    private String lerEmail(String mensagem) {
        while (true) {
            try {
                return Validacao.email(lerTexto(mensagem));
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Lê um NIF, repetindo o pedido enquanto não tiver nove dígitos.
     *
     * @param mensagem Mensagem a apresentar ao utilizador
     * @return NIF válido
     */
    private String lerNif(String mensagem) {
        while (true) {
            try {
                return Validacao.nif(lerTexto(mensagem));
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Lê uma data e hora no formato {@value DataHora#PADRAO}, repetindo o pedido enquanto
     * for inválida. Se for indicado um valor por omissão, uma resposta vazia devolve-o.
     *
     * @param mensagem Mensagem a apresentar ao utilizador
     * @param omissao  Valor devolvido se o utilizador carregar só em Enter ({@code null} se
     *                 o campo for obrigatório)
     * @return Data e hora lidas
     */
    private LocalDateTime lerDataHora(String mensagem, LocalDateTime omissao) {
        while (true) {
            System.out.print(mensagem);
            String texto = stdin.nextLine().trim();
            if (texto.isEmpty() && omissao != null) {
                return omissao;
            }
            try {
                return DataHora.converter(texto);
            } catch (DateTimeParseException e) {
                System.out.println("Data/hora inválida. Use o formato " + DataHora.PADRAO + " (ex.: 28/10/2026 18:00).");
            }
        }
    }
}

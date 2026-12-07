import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Classe gestora da aplicação POOGym: guarda as coleções de sócios, instrutores, atividades
 * e marcações e implementa as funcionalidades do ginásio.
 * <p>
 * Na Fase 2, sócios e atividades passaram a estar numa única coleção cada, com referências do
 * tipo da superclasse abstrata ({@link Socio} e {@link Atividade}); o comportamento
 * específico de cada subclasse é obtido por polimorfismo, sem testes ao tipo dos objetos.
 * As coleções são mapas ordenados pela chave (número de sócio ou código), o que garante
 * chaves únicas, pesquisas eficientes e listagens ordenadas.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class POOGym {

    /**
     * Tolerância usada para comparar valores monetários (do tipo double).
     */
    private static final double TOLERANCIA = 0.005;

    /**
     * Sócios registados, indexados pelo número de sócio.
     */
    private final SortedMap<Integer, Socio> socios;

    /**
     * Instrutores registados, indexados pelo código.
     */
    private final SortedMap<Integer, Instrutor> instrutores;

    /**
     * Atividades registadas, indexadas pelo código.
     */
    private final SortedMap<Integer, Atividade> atividades;

    /**
     * Marcações efetuadas, pela ordem em que foram criadas.
     */
    private final List<Marcacao> marcacoes;

    /**
     * Objeto responsável pela leitura e escrita dos ficheiros de dados.
     */
    private final GestorFicheiros ficheiros;

    /**
     * Cria o ginásio com todas as coleções vazias.
     *
     * @param ficheiros Gestor de ficheiros a usar para carregar e guardar os dados
     * @throws IllegalArgumentException se o gestor de ficheiros for nulo
     */
    public POOGym(GestorFicheiros ficheiros) {
        Validacao.naoNulo(ficheiros, "gestor de ficheiros");
        this.ficheiros = ficheiros;
        this.socios = new TreeMap<>();
        this.instrutores = new TreeMap<>();
        this.atividades = new TreeMap<>();
        this.marcacoes = new ArrayList<>();
    }

    // ====================================================================================
    // Ficheiros (funcionalidades 11 a 15)
    // ====================================================================================

    /**
     * Funcionalidades 11 a 14: carrega, pela ordem necessária, os sócios, os instrutores e as
     * atividades dos ficheiros de texto e as marcações do ficheiro de objetos.
     * <p>
     * Registos com número/código repetido são ignorados. As marcações lidas são novamente
     * associadas aos sócios e atividades carregados dos ficheiros de texto, para que cada
     * sócio e cada atividade existam uma única vez em memória.
     */
    public void carregarDados() {
        System.out.println("A carregar dados...");

        for (Socio socio : ficheiros.lerSocios()) {
            if (socios.putIfAbsent(socio.getNumeroSocio(), socio) != null) {
                avisarRepetido("sócio", socio.getNumeroSocio());
            }
        }
        for (Instrutor instrutor : ficheiros.lerInstrutores()) {
            if (instrutores.putIfAbsent(instrutor.getCodigo(), instrutor) != null) {
                avisarRepetido("instrutor", instrutor.getCodigo());
            }
        }
        // As atividades só podem ser lidas depois dos instrutores, de que dependem
        for (Atividade atividade : ficheiros.lerAtividades(Collections.unmodifiableMap(instrutores))) {
            if (atividades.putIfAbsent(atividade.getCodigo(), atividade) != null) {
                avisarRepetido("atividade", atividade.getCodigo());
            }
        }
        for (Marcacao lida : ficheiros.lerMarcacoes()) {
            // A leitura do ficheiro de objetos cria cópias do sócio e da atividade: procuram-se os
            // objetos equivalentes já carregados (pelo número/código) e liga-se a marcação a eles.
            Socio socio = socios.get(lida.getSocio().getNumeroSocio());
            Atividade atividade = atividades.get(lida.getAtividade().getCodigo());
            if (socio == null || atividade == null) {
                System.out.println("  Aviso: marcação ignorada (sócio ou atividade inexistente): " + lida);
            } else {
                marcacoes.add(lida.reassociar(socio, atividade));
            }
        }

        System.out.printf("Dados carregados: %d sócio(s), %d instrutor(es), %d atividade(s), %d marcação(ões).%n",
                socios.size(), instrutores.size(), atividades.size(), marcacoes.size());
    }

    /**
     * Funcionalidade 15: guarda as marcações no ficheiro de objetos. Guarda também sócios,
     * instrutores e atividades nos ficheiros de texto, para que os registos criados durante a
     * execução continuem a existir no próximo arranque (e as marcações que os referem
     * continuem válidas).
     */
    public void guardarDados() {
        System.out.println("A guardar dados...");
        // Cada método é chamado à esquerda do "&&" para que todos os ficheiros sejam escritos,
        // mesmo que a escrita de um deles falhe.
        boolean sucesso = ficheiros.guardarSocios(socios.values());
        sucesso = ficheiros.guardarInstrutores(instrutores.values()) && sucesso;
        sucesso = ficheiros.guardarAtividades(atividades.values()) && sucesso;
        sucesso = ficheiros.guardarMarcacoes(marcacoes) && sucesso;
        System.out.println(sucesso ? "Dados guardados com sucesso." : "Atenção: alguns dados não foram guardados.");
    }

    // ====================================================================================
    // Registos (funcionalidades 1, 2 e 3)
    // ====================================================================================

    /**
     * Funcionalidade 1 (sócio individual): regista um novo sócio individual, atribuindo-lhe
     * automaticamente o próximo número de sócio livre.
     *
     * @param nome          Nome do sócio
     * @param email         E-mail do sócio
     * @param anoNascimento Ano de nascimento do sócio
     * @return Sócio individual criado
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    public SocioIndividual registarSocioIndividual(String nome, String email, int anoNascimento) {
        SocioIndividual novo = new SocioIndividual(proximaChave(socios), nome, email, anoNascimento);
        socios.put(novo.getNumeroSocio(), novo);
        return novo;
    }

    /**
     * Funcionalidade 1 (sócio empresa): regista um novo sócio empresa, atribuindo-lhe
     * automaticamente o próximo número de sócio livre.
     *
     * @param nome        Nome do sócio
     * @param email       E-mail do sócio
     * @param nomeEmpresa Nome da empresa parceira
     * @param nifEmpresa  NIF da empresa parceira
     * @return Sócio empresa criado
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    public SocioEmpresa registarSocioEmpresa(String nome, String email, String nomeEmpresa, String nifEmpresa) {
        SocioEmpresa novo = new SocioEmpresa(proximaChave(socios), nome, email, nomeEmpresa, nifEmpresa);
        socios.put(novo.getNumeroSocio(), novo);
        return novo;
    }

    /**
     * Funcionalidade 2: regista um novo instrutor com o próximo código livre.
     *
     * @param nome     Nome do instrutor
     * @param genero   Género do instrutor
     * @param formacao Formação do instrutor
     * @return Instrutor criado
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    public Instrutor registarInstrutor(String nome, String genero, String formacao) {
        Instrutor novo = new Instrutor(proximaChave(instrutores), nome, genero, formacao);
        instrutores.put(novo.getCodigo(), novo);
        return novo;
    }

    /**
     * Funcionalidade 3 (aula de grupo): regista uma nova aula de grupo com o próximo código livre.
     *
     * @param nome             Nome da aula
     * @param instrutor        Instrutor responsável
     * @param dataHoraInicio   Data e hora de início
     * @param duracaoMinutos   Duração em minutos
     * @param modalidade       Modalidade da aula
     * @param capacidadeMaxima Capacidade máxima de participantes
     * @return Aula de grupo criada
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    public AulaGrupo registarAulaGrupo(String nome, Instrutor instrutor, LocalDateTime dataHoraInicio,
                                       int duracaoMinutos, Modalidade modalidade, int capacidadeMaxima) {
        AulaGrupo nova = new AulaGrupo(proximaChave(atividades), nome, instrutor, dataHoraInicio,
                duracaoMinutos, modalidade, capacidadeMaxima);
        atividades.put(nova.getCodigo(), nova);
        return nova;
    }

    /**
     * Funcionalidade 3 (sessão de PT): regista uma nova sessão de Personal Training com o
     * próximo código livre.
     *
     * @param nome           Nome da sessão
     * @param instrutor      Personal trainer responsável
     * @param dataHoraInicio Data e hora de início
     * @param duracaoMinutos Duração em minutos
     * @param nivel          Nível da sessão
     * @return Sessão de PT criada
     * @throws IllegalArgumentException se algum dos dados for inválido
     */
    public SessaoPT registarSessaoPT(String nome, Instrutor instrutor, LocalDateTime dataHoraInicio,
                                     int duracaoMinutos, NivelPT nivel) {
        SessaoPT nova = new SessaoPT(proximaChave(atividades), nome, instrutor, dataHoraInicio, duracaoMinutos, nivel);
        atividades.put(nova.getCodigo(), nova);
        return nova;
    }

    // ====================================================================================
    // Pesquisas
    // ====================================================================================

    /**
     * Procura um sócio (de qualquer tipo) pelo número de sócio.
     *
     * @param numeroSocio Número do sócio
     * @return Sócio encontrado, ou {@code null} se não existir
     */
    public Socio procurarSocio(int numeroSocio) {
        return socios.get(numeroSocio);
    }

    /**
     * Procura um instrutor pelo código.
     *
     * @param codigo Código do instrutor
     * @return Instrutor encontrado, ou {@code null} se não existir
     */
    public Instrutor procurarInstrutor(int codigo) {
        return instrutores.get(codigo);
    }

    /**
     * Procura uma atividade (de qualquer tipo) pelo código.
     *
     * @param codigo Código da atividade
     * @return Atividade encontrada, ou {@code null} se não existir
     */
    public Atividade procurarAtividade(int codigo) {
        return atividades.get(codigo);
    }

    /**
     * Indica se existe pelo menos um sócio registado.
     *
     * @return {@code true} se existirem sócios
     */
    public boolean existemSocios() {
        return !socios.isEmpty();
    }

    /**
     * Indica se existe pelo menos um instrutor registado.
     *
     * @return {@code true} se existirem instrutores
     */
    public boolean existemInstrutores() {
        return !instrutores.isEmpty();
    }

    /**
     * Indica se existe pelo menos uma atividade registada.
     *
     * @return {@code true} se existirem atividades
     */
    public boolean existemAtividades() {
        return !atividades.isEmpty();
    }

    // ====================================================================================
    // Listagens (funcionalidades 4 e 5)
    // ====================================================================================

    /**
     * Funcionalidade 4: lista todos os sócios, ordenados pelo número de sócio.
     */
    public void listarSocios() {
        if (socios.isEmpty()) {
            System.out.println("Não existem sócios registados.");
            return;
        }
        System.out.println("\n--- SÓCIOS ---");
        for (Socio socio : socios.values()) {
            System.out.println(socio);
        }
    }

    /**
     * Lista todos os instrutores, ordenados pelo código.
     */
    public void listarInstrutores() {
        if (instrutores.isEmpty()) {
            System.out.println("Não existem instrutores registados.");
            return;
        }
        System.out.println("\n--- INSTRUTORES ---");
        for (Instrutor instrutor : instrutores.values()) {
            System.out.println(instrutor);
        }
    }

    /**
     * Funcionalidade 5: lista todas as atividades, ordenadas pelo código, com a respetiva
     * ocupação (cada tipo de atividade descreve a sua ocupação à sua maneira).
     */
    public void listarAtividades() {
        if (atividades.isEmpty()) {
            System.out.println("Não existem atividades registadas.");
            return;
        }
        Map<Integer, Integer> contagem = contarMarcacoesPorAtividade();
        System.out.println("\n--- ATIVIDADES ---");
        for (Atividade atividade : atividades.values()) {
            int numero = contagem.getOrDefault(atividade.getCodigo(), 0);
            System.out.println(atividade + " | " + atividade.descreverOcupacao(numero));
        }
    }

    // ====================================================================================
    // Marcações (funcionalidades 6, 7 e 16)
    // ====================================================================================

    /**
     * Funcionalidade 6: cria uma nova marcação. O custo final (com o desconto do sócio) é
     * calculado pela própria marcação.
     *
     * @param socio     Sócio que faz a marcação (tem de estar registado)
     * @param atividade Atividade escolhida (tem de estar registada)
     * @param dataHora  Data e hora da marcação
     * @return Marcação criada
     * @throws MarcacaoInvalidaException se o sócio ou a atividade não estiverem registados, se a
     *                                   atividade estiver lotada ou se a marcação já existir
     */
    public Marcacao criarMarcacao(Socio socio, Atividade atividade, LocalDateTime dataHora)
            throws MarcacaoInvalidaException {
        if (socio == null || socios.get(socio.getNumeroSocio()) != socio) {
            throw new MarcacaoInvalidaException("o sócio indicado não está registado no ginásio.");
        }
        if (atividade == null || atividades.get(atividade.getCodigo()) != atividade) {
            throw new MarcacaoInvalidaException("a atividade indicada não está registada no ginásio.");
        }
        int inscritos = contarMarcacoes(atividade);
        if (!atividade.aceitaMaisMarcacoes(inscritos)) {
            throw new MarcacaoInvalidaException("a atividade \"" + atividade.getNome() + "\" está lotada ("
                    + atividade.descreverOcupacao(inscritos) + ").");
        }
        for (Marcacao existente : marcacoes) {
            if (existente.getSocio() == socio && existente.getAtividade() == atividade
                    && existente.getDataHora().equals(dataHora)) {
                throw new MarcacaoInvalidaException("o sócio nº " + socio.getNumeroSocio()
                        + " já tem esta atividade marcada para " + DataHora.formatar(dataHora) + ".");
            }
        }
        Marcacao nova = new Marcacao(socio, atividade, dataHora);
        marcacoes.add(nova);
        return nova;
    }

    /**
     * Funcionalidade 7: apresenta todas as marcações, os respetivos custos e o total faturado.
     */
    public void listarMarcacoes() {
        if (marcacoes.isEmpty()) {
            System.out.println("Não existem marcações registadas.");
            return;
        }
        System.out.println("\n--- MARCAÇÕES ---");
        imprimirMarcacoes(marcacoes);
    }

    /**
     * Funcionalidade 16: lista as marcações ordenadas por custo final, do maior para o menor.
     * A ordenação é feita sobre uma cópia, para não alterar a ordem original das marcações.
     */
    public void listarMarcacoesPorCusto() {
        if (marcacoes.isEmpty()) {
            System.out.println("Não existem marcações registadas.");
            return;
        }
        List<Marcacao> ordenadas = new ArrayList<>(marcacoes);
        // Marcacao implementa Comparable (custo crescente); reverseOrder inverte essa ordem
        Collections.sort(ordenadas, Collections.reverseOrder());
        System.out.println("\n--- MARCAÇÕES POR CUSTO FINAL (DO MAIOR PARA O MENOR) ---");
        imprimirMarcacoes(ordenadas);
    }

    // ====================================================================================
    // Estatísticas (funcionalidades 8, 9, 10, 17, 18 e 19)
    // ====================================================================================

    /**
     * Funcionalidade 8: apresenta o número de registos de cada tipo de sócio e de cada
     * categoria de atividade. Os tipos são obtidos polimorficamente ({@link Socio#getTipo()}
     * e {@link Atividade#getCategoria()}), sem testar a classe dos objetos.
     */
    public void apresentarResumo() {
        System.out.println("\n--- RESUMO DE REGISTOS ---");
        List<String> tiposSocio = new ArrayList<>();
        for (Socio socio : socios.values()) {
            tiposSocio.add(socio.getTipo());
        }
        apresentarContagem("Sócios", tiposSocio);

        List<String> categorias = new ArrayList<>();
        for (Atividade atividade : atividades.values()) {
            categorias.add(atividade.getCategoria());
        }
        apresentarContagem("Atividades", categorias);

        System.out.println("Instrutores: " + instrutores.size() + " | Marcações: " + marcacoes.size());
    }

    /**
     * Funcionalidade 9: apresenta a atividade (ou atividades, em caso de empate) com mais
     * marcações associadas.
     */
    public void apresentarAtividadeMaisPopular() {
        if (marcacoes.isEmpty()) {
            System.out.println("Ainda não existem marcações para determinar a atividade mais popular.");
            return;
        }
        Map<Integer, Integer> contagem = contarMarcacoesPorAtividade();
        int maximo = Collections.max(contagem.values());
        System.out.println("\n--- ATIVIDADE(S) MAIS POPULAR(ES): " + maximo + " marcação(ões) ---");
        for (Atividade atividade : atividades.values()) {
            if (contagem.getOrDefault(atividade.getCodigo(), 0) == maximo) {
                System.out.println(atividade);
            }
        }
    }

    /**
     * Funcionalidade 10: apresenta, para um sócio, as suas marcações, o valor total gasto e o
     * valor total poupado. Percorre todas as marcações à procura das do sócio (O(M)).
     *
     * @param numeroSocio Número do sócio a consultar
     */
    public void apresentarValoresSocio(int numeroSocio) {
        Socio socio = socios.get(numeroSocio);
        if (socio == null) {
            System.out.println("Erro: não existe nenhum sócio com o número " + numeroSocio + ".");
            return;
        }
        ValoresSocio valores = new ValoresSocio(socio);
        System.out.println("\n--- VALORES DO SÓCIO Nº " + numeroSocio + " ---");
        System.out.println(socio);
        for (Marcacao marcacao : marcacoes) {
            if (marcacao.getSocio() == socio) {
                valores.adicionar(marcacao);
                System.out.println("   " + marcacao);
            }
        }
        System.out.printf("Marcações: %d | Total gasto: %.2f€ | Total poupado: %.2f€%n",
                valores.getNumeroMarcacoes(), valores.getTotalGasto(), valores.getTotalPoupado());
    }

    /**
     * Funcionalidade 17: apresenta, para cada sócio, o valor total gasto e o valor total
     * poupado em descontos. Os valores de todos os sócios são calculados numa única passagem
     * pelas marcações (ver {@link #calcularValoresPorSocio()}).
     */
    public void apresentarValoresTodosSocios() {
        if (socios.isEmpty()) {
            System.out.println("Não existem sócios registados.");
            return;
        }
        double totalGasto = 0.0;
        double totalPoupado = 0.0;
        System.out.println("\n--- VALORES DE TODOS OS SÓCIOS ---");
        for (ValoresSocio valores : calcularValoresPorSocio().values()) {
            System.out.println(valores);
            totalGasto += valores.getTotalGasto();
            totalPoupado += valores.getTotalPoupado();
        }
        System.out.printf("TOTAL: gasto %.2f€ | poupado %.2f€%n", totalGasto, totalPoupado);
    }

    /**
     * Funcionalidade 18: apresenta o valor faturado pelo ginásio agrupado por categoria de
     * atividade (a categoria é dada polimorficamente por {@link Atividade#getCategoria()}).
     * As categorias das atividades registadas aparecem mesmo que ainda não tenham marcações.
     */
    public void apresentarFaturacaoPorCategoria() {
        Map<String, Double> faturado = new TreeMap<>();
        Map<String, Integer> quantidade = new TreeMap<>();
        for (Atividade atividade : atividades.values()) {
            faturado.putIfAbsent(atividade.getCategoria(), 0.0);
            quantidade.putIfAbsent(atividade.getCategoria(), 0);
        }
        double total = 0.0;
        for (Marcacao marcacao : marcacoes) {
            String categoria = marcacao.getAtividade().getCategoria();
            faturado.put(categoria, faturado.getOrDefault(categoria, 0.0) + marcacao.calcularCustoFinal());
            quantidade.put(categoria, quantidade.getOrDefault(categoria, 0) + 1);
            total += marcacao.calcularCustoFinal();
        }

        System.out.println("\n--- FATURAÇÃO POR CATEGORIA DE ATIVIDADE ---");
        for (Map.Entry<String, Double> linha : faturado.entrySet()) {
            double percentagem = total > 0 ? linha.getValue() / total * 100 : 0.0;
            System.out.printf("%-19s %8.2f€  (%d marcação(ões), %.1f%% do total)%n", linha.getKey() + ":",
                    linha.getValue(), quantidade.get(linha.getKey()), percentagem);
        }
        System.out.printf("%-19s %8.2f€%n", "Total faturado:", total);
    }

    /**
     * Funcionalidade 19: apresenta o sócio (ou sócios, em caso de empate) que mais poupou,
     * em valor absoluto, graças aos descontos.
     */
    public void apresentarSocioMaisPoupado() {
        if (marcacoes.isEmpty()) {
            System.out.println("Ainda não existem marcações.");
            return;
        }
        Collection<ValoresSocio> todos = calcularValoresPorSocio().values();
        double maximo = 0.0;
        for (ValoresSocio valores : todos) {
            maximo = Math.max(maximo, valores.getTotalPoupado());
        }
        if (maximo < TOLERANCIA) {
            System.out.println("Nenhum sócio poupou dinheiro até agora (nenhuma marcação teve desconto).");
            return;
        }
        System.out.println("\n--- SÓCIO(S) QUE MAIS POUPOU(ARAM) ---");
        for (ValoresSocio valores : todos) {
            // Os valores são double: compara-se com uma tolerância em vez de usar ==
            if (Math.abs(valores.getTotalPoupado() - maximo) < TOLERANCIA) {
                System.out.println(valores.getSocio());
                System.out.printf("   Poupou %.2f€ em %d marcação(ões) (total gasto: %.2f€)%n",
                        valores.getTotalPoupado(), valores.getNumeroMarcacoes(), valores.getTotalGasto());
            }
        }
    }

    // ====================================================================================
    // Métodos auxiliares privados
    // ====================================================================================

    /**
     * Calcula os valores (gasto e poupado) de todos os sócios. Cria primeiro um acumulador
     * por sócio (O(S)) e depois percorre as marcações uma única vez (O(M)), somando cada
     * marcação ao acumulador do seu sócio, que é encontrado no mapa em tempo constante.
     *
     * @return Mapa número de sócio para valores, pela ordem do número de sócio
     */
    private Map<Integer, ValoresSocio> calcularValoresPorSocio() {
        Map<Integer, ValoresSocio> valores = new LinkedHashMap<>();
        for (Socio socio : socios.values()) {
            valores.put(socio.getNumeroSocio(), new ValoresSocio(socio));
        }
        for (Marcacao marcacao : marcacoes) {
            ValoresSocio acumulador = valores.get(marcacao.getSocio().getNumeroSocio());
            if (acumulador != null) {
                acumulador.adicionar(marcacao);
            }
        }
        return valores;
    }

    /**
     * Conta, numa única passagem, quantas marcações tem cada atividade.
     *
     * @return Mapa código da atividade para número de marcações (só inclui atividades com marcações)
     */
    private Map<Integer, Integer> contarMarcacoesPorAtividade() {
        Map<Integer, Integer> contagem = new TreeMap<>();
        for (Marcacao marcacao : marcacoes) {
            int codigo = marcacao.getAtividade().getCodigo();
            contagem.put(codigo, contagem.getOrDefault(codigo, 0) + 1);
        }
        return contagem;
    }

    /**
     * Conta quantas marcações existem para uma atividade.
     *
     * @param atividade Atividade a verificar
     * @return Número de marcações dessa atividade
     */
    private int contarMarcacoes(Atividade atividade) {
        int conta = 0;
        for (Marcacao marcacao : marcacoes) {
            if (marcacao.getAtividade() == atividade) {
                conta++;
            }
        }
        return conta;
    }

    /**
     * Imprime uma lista de marcações numeradas, seguida do total faturado.
     *
     * @param lista Marcações a imprimir
     */
    private void imprimirMarcacoes(List<Marcacao> lista) {
        double total = 0.0;
        for (int i = 0; i < lista.size(); i++) {
            System.out.printf("%2d. %s%n", i + 1, lista.get(i));
            total += lista.get(i).calcularCustoFinal();
        }
        System.out.printf("Total faturado pelo ginásio: %.2f€%n", total);
    }

    /**
     * Conta quantas vezes aparece cada tipo numa lista e apresenta o resultado.
     *
     * @param titulo Título a apresentar (ex.: "Sócios")
     * @param tipos  Lista com o tipo de cada registo
     */
    private void apresentarContagem(String titulo, List<String> tipos) {
        Map<String, Integer> contagem = new TreeMap<>();
        for (String tipo : tipos) {
            contagem.put(tipo, contagem.getOrDefault(tipo, 0) + 1);
        }
        System.out.println(titulo + " (total: " + tipos.size() + ")");
        for (Map.Entry<String, Integer> linha : contagem.entrySet()) {
            System.out.println("   " + linha.getKey() + ": " + linha.getValue());
        }
    }

    /**
     * Calcula a próxima chave livre de um mapa ordenado (a maior chave existente + 1).
     *
     * @param mapa Mapa ordenado com chaves inteiras (sócios, instrutores ou atividades)
     * @return Próxima chave livre (1 se o mapa estiver vazio)
     */
    private int proximaChave(SortedMap<Integer, ?> mapa) {
        return mapa.isEmpty() ? 1 : mapa.lastKey() + 1;
    }

    /**
     * Apresenta um aviso sobre um registo ignorado por ter número/código repetido.
     *
     * @param tipo   Tipo de registo (ex.: "sócio")
     * @param numero Número ou código repetido
     */
    private void avisarRepetido(String tipo, int numero) {
        System.out.println("  Aviso: " + tipo + " com número/código " + numero + " repetido; registo ignorado.");
    }
}

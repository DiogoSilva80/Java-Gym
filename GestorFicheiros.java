import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Classe responsável por toda a leitura e escrita de ficheiros da aplicação:
 * <ul>
 *   <li>ficheiros de texto socios.txt, instrutores.txt e atividades.txt;</li>
 *   <li>ficheiro de objetos marcacoes.obj.</li>
 * </ul>
 * Nos ficheiros de texto, cada linha é um registo com os campos separados por
 * {@link RegistoTexto#SEPARADOR}; as linhas vazias e as começadas por '#' (comentários) são
 * ignoradas. Uma linha com erros é ignorada com um aviso, sem impedir a leitura das restantes.
 * <p>
 * Se um ficheiro tiver erros na leitura, antes de ser reescrito é guardada uma cópia do
 * original com a extensão {@value #EXTENSAO_COPIA}, para que os dados ignorados não se percam.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public class GestorFicheiros {

    /**
     * Nome do ficheiro de texto dos sócios.
     */
    private static final String FICHEIRO_SOCIOS = "socios.txt";

    /**
     * Nome do ficheiro de texto dos instrutores.
     */
    private static final String FICHEIRO_INSTRUTORES = "instrutores.txt";

    /**
     * Nome do ficheiro de texto das atividades.
     */
    private static final String FICHEIRO_ATIVIDADES = "atividades.txt";

    /**
     * Nome do ficheiro de objetos das marcações.
     */
    private static final String FICHEIRO_MARCACOES = "marcacoes.obj";

    /**
     * Prefixo das linhas de comentário nos ficheiros de texto.
     */
    private static final String COMENTARIO = "#";

    /**
     * Marca de ordem de bytes (BOM) que alguns editores do Windows colocam no início dos
     * ficheiros UTF-8 e que tem de ser removida antes de interpretar a linha.
     */
    private static final String BOM = "\uFEFF";

    /**
     * Extensão acrescentada à cópia de segurança de um ficheiro que tinha erros.
     */
    private static final String EXTENSAO_COPIA = ".bak";

    /**
     * Comentários escritos no início do ficheiro socios.txt, a explicar o formato.
     */
    private static final String[] CABECALHO_SOCIOS = {
        "# POOGym - Sócios. Linhas começadas por '#' são comentários.",
        "# INDIVIDUAL;numero;nome;email;anoNascimento",
        "# EMPRESA;numero;nome;email;nomeEmpresa;nifEmpresa"
    };

    /**
     * Comentários escritos no início do ficheiro instrutores.txt, a explicar o formato.
     */
    private static final String[] CABECALHO_INSTRUTORES = {
        "# POOGym - Instrutores. Linhas começadas por '#' são comentários.",
        "# codigo;nome;genero;formacao"
    };

    /**
     * Comentários escritos no início do ficheiro atividades.txt, a explicar o formato.
     */
    private static final String[] CABECALHO_ATIVIDADES = {
        "# POOGym - Atividades. Linhas começadas por '#' são comentários. Data/hora: dd/mm/aaaa hh:mm",
        "# GRUPO;codigo;nome;codigoInstrutor;dataHoraInicio;duracaoMinutos;modalidade;capacidadeMaxima",
        "#   modalidade: YOGA, SPINNING, ZUMBA ou CROSSFIT",
        "# PT;codigo;nome;codigoInstrutor;dataHoraInicio;duracaoMinutos;nivel",
        "#   nivel: INICIACAO, INTERMEDIO ou AVANCADO"
    };

    /**
     * Pasta onde se encontram os ficheiros de dados.
     */
    private final File pasta;

    /**
     * Nomes dos ficheiros em que foram encontrados erros durante a leitura.
     */
    private final Set<String> ficheirosComErros;

    /**
     * Cria um gestor de ficheiros que lê e escreve os ficheiros de dados numa pasta.
     *
     * @param pasta Caminho da pasta dos ficheiros ("." para a pasta de execução)
     */
    public GestorFicheiros(String pasta) {
        // Guarda o caminho absoluto e simplificado (sem "." ou ".."), para que as mensagens
        // de aviso mostrem ao utilizador exatamente onde os ficheiros são procurados
        this.pasta = new File(pasta).toPath().toAbsolutePath().normalize().toFile();
        this.ficheirosComErros = new HashSet<>();
    }

    // ------------------------------------------------------------------------------------
    // Leitura dos ficheiros de texto (funcionalidades 11, 12 e 13)
    // ------------------------------------------------------------------------------------

    /**
     * Funcionalidade 11: lê os sócios do ficheiro socios.txt, caso exista.
     *
     * @return Lista dos sócios lidos (vazia se o ficheiro não existir)
     */
    public List<Socio> lerSocios() {
        List<Socio> socios = new ArrayList<>();
        for (String linha : lerLinhas(FICHEIRO_SOCIOS)) {
            try {
                socios.add(criarSocio(dividir(linha)));
            } catch (LinhaInvalidaException e) {
                avisarLinhaIgnorada(FICHEIRO_SOCIOS, linha, e.getMessage());
            }
        }
        return socios;
    }

    /**
     * Funcionalidade 12: lê os instrutores do ficheiro instrutores.txt, caso exista.
     *
     * @return Lista dos instrutores lidos (vazia se o ficheiro não existir)
     */
    public List<Instrutor> lerInstrutores() {
        List<Instrutor> instrutores = new ArrayList<>();
        for (String linha : lerLinhas(FICHEIRO_INSTRUTORES)) {
            try {
                instrutores.add(criarInstrutor(dividir(linha)));
            } catch (LinhaInvalidaException e) {
                avisarLinhaIgnorada(FICHEIRO_INSTRUTORES, linha, e.getMessage());
            }
        }
        return instrutores;
    }

    /**
     * Funcionalidade 13: lê as atividades do ficheiro atividades.txt, caso exista.
     * Os instrutores têm de ser lidos antes, porque cada atividade indica o código do seu
     * instrutor.
     *
     * @param instrutores Instrutores já carregados, indexados pelo código
     * @return Lista das atividades lidas (vazia se o ficheiro não existir)
     */
    public List<Atividade> lerAtividades(Map<Integer, Instrutor> instrutores) {
        List<Atividade> atividades = new ArrayList<>();
        for (String linha : lerLinhas(FICHEIRO_ATIVIDADES)) {
            try {
                atividades.add(criarAtividade(dividir(linha), instrutores));
            } catch (LinhaInvalidaException e) {
                avisarLinhaIgnorada(FICHEIRO_ATIVIDADES, linha, e.getMessage());
            }
        }
        return atividades;
    }

    // ------------------------------------------------------------------------------------
    // Ficheiro de objetos das marcações (funcionalidades 14 e 15)
    // ------------------------------------------------------------------------------------

    /**
     * Funcionalidade 14: lê as marcações do ficheiro de objetos marcacoes.obj, caso exista.
     * O ficheiro contém o número de marcações seguido de cada um dos objetos.
     * <p>
     * Atenção: os sócios e atividades referenciados pelas marcações lidas são cópias novas,
     * criadas pela desserialização; cabe a quem chama voltar a associá-las aos objetos já
     * carregados (ver {@link Marcacao#reassociar(Socio, Atividade)}).
     *
     * @return Lista das marcações lidas (vazia se o ficheiro não existir ou estiver danificado)
     */
    public List<Marcacao> lerMarcacoes() {
        List<Marcacao> marcacoes = new ArrayList<>();
        File ficheiro = new File(pasta, FICHEIRO_MARCACOES);
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(ficheiro))) {
            int total = entrada.readInt();
            for (int i = 0; i < total; i++) {
                marcacoes.add((Marcacao) entrada.readObject());
            }
        } catch (FileNotFoundException e) {
            System.out.println("  Aviso: " + FICHEIRO_MARCACOES + " não encontrado ("
                    + ficheiro.getAbsolutePath() + "); não foram carregadas marcações.");
        } catch (EOFException e) {
            ficheirosComErros.add(FICHEIRO_MARCACOES);
            System.out.println("  Aviso: " + FICHEIRO_MARCACOES + " está incompleto; foram lidas apenas "
                    + marcacoes.size() + " marcações.");
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            ficheirosComErros.add(FICHEIRO_MARCACOES);
            System.out.println("  Erro: não foi possível ler " + FICHEIRO_MARCACOES + " (" + e.getMessage() + ").");
        }
        return marcacoes;
    }

    /**
     * Funcionalidade 15: guarda todas as marcações no ficheiro de objetos marcacoes.obj,
     * substituindo o conteúdo anterior (o ficheiro é criado se não existir).
     *
     * @param marcacoes Marcações a guardar
     * @return {@code true} se o ficheiro foi escrito com sucesso
     */
    public boolean guardarMarcacoes(List<Marcacao> marcacoes) {
        File ficheiro = new File(pasta, FICHEIRO_MARCACOES);
        copiarSeTiverErros(ficheiro);
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(ficheiro))) {
            saida.writeInt(marcacoes.size());
            for (Marcacao marcacao : marcacoes) {
                saida.writeObject(marcacao);
            }
            System.out.println("  " + FICHEIRO_MARCACOES + ": " + marcacoes.size() + " marcação(ões) guardada(s).");
            return true;
        } catch (IOException e) {
            System.out.println("  Erro ao guardar " + FICHEIRO_MARCACOES + ": " + e.getMessage());
            return false;
        }
    }

    // ------------------------------------------------------------------------------------
    // Escrita dos ficheiros de texto (para que os registos novos não se percam)
    // ------------------------------------------------------------------------------------

    /**
     * Guarda os sócios no ficheiro socios.txt, substituindo o conteúdo anterior.
     *
     * @param socios Sócios a guardar
     * @return {@code true} se o ficheiro foi escrito com sucesso
     */
    public boolean guardarSocios(Collection<Socio> socios) {
        return escreverTexto(FICHEIRO_SOCIOS, CABECALHO_SOCIOS, socios);
    }

    /**
     * Guarda os instrutores no ficheiro instrutores.txt, substituindo o conteúdo anterior.
     *
     * @param instrutores Instrutores a guardar
     * @return {@code true} se o ficheiro foi escrito com sucesso
     */
    public boolean guardarInstrutores(Collection<Instrutor> instrutores) {
        return escreverTexto(FICHEIRO_INSTRUTORES, CABECALHO_INSTRUTORES, instrutores);
    }

    /**
     * Guarda as atividades no ficheiro atividades.txt, substituindo o conteúdo anterior.
     *
     * @param atividades Atividades a guardar
     * @return {@code true} se o ficheiro foi escrito com sucesso
     */
    public boolean guardarAtividades(Collection<Atividade> atividades) {
        return escreverTexto(FICHEIRO_ATIVIDADES, CABECALHO_ATIVIDADES, atividades);
    }

    // ------------------------------------------------------------------------------------
    // Métodos auxiliares privados
    // ------------------------------------------------------------------------------------

    /**
     * Escreve um ficheiro de texto com um cabeçalho de comentários e uma linha por registo.
     * Recebe uma coleção de qualquer tipo que implemente {@link RegistoTexto}
     * ({@code ? extends RegistoTexto}), pelo que serve para sócios, instrutores e atividades:
     * cada objeto produz a sua própria linha através de {@link RegistoTexto#paraLinhaTexto()}.
     *
     * @param nomeFicheiro Nome do ficheiro a escrever
     * @param cabecalho    Linhas de comentário a escrever no início
     * @param registos     Objetos a guardar
     * @return {@code true} se o ficheiro foi escrito com sucesso
     */
    private boolean escreverTexto(String nomeFicheiro, String[] cabecalho,
                                  Collection<? extends RegistoTexto> registos) {
        File ficheiro = new File(pasta, nomeFicheiro);
        copiarSeTiverErros(ficheiro);
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(ficheiro, StandardCharsets.UTF_8))) {
            for (String comentario : cabecalho) {
                escritor.write(comentario);
                escritor.newLine();
            }
            for (RegistoTexto registo : registos) {
                escritor.write(registo.paraLinhaTexto());
                escritor.newLine();
            }
            System.out.println("  " + nomeFicheiro + ": " + registos.size() + " registo(s) guardado(s).");
            return true;
        } catch (IOException e) {
            System.out.println("  Erro ao guardar " + nomeFicheiro + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Lê as linhas úteis de um ficheiro de texto (em UTF-8), ignorando linhas vazias e
     * comentários. Se o ficheiro não existir, apresenta um aviso e devolve uma lista vazia.
     *
     * @param nomeFicheiro Nome do ficheiro a ler
     * @return Linhas úteis do ficheiro, sem espaços nas extremidades
     */
    private List<String> lerLinhas(String nomeFicheiro) {
        List<String> linhas = new ArrayList<>();
        File ficheiro = new File(pasta, nomeFicheiro);
        try (BufferedReader leitor = new BufferedReader(new FileReader(ficheiro, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                linha = linha.replace(BOM, "").trim();
                if (!linha.isEmpty() && !linha.startsWith(COMENTARIO)) {
                    linhas.add(linha);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("  Aviso: " + nomeFicheiro + " não encontrado (" + ficheiro.getAbsolutePath()
                    + "); não foram carregados registos.");
        } catch (IOException e) {
            ficheirosComErros.add(nomeFicheiro);
            System.out.println("  Erro ao ler " + nomeFicheiro + ": " + e.getMessage());
        }
        return linhas;
    }

    /**
     * Divide uma linha nos seus campos, retirando os espaços nas extremidades de cada um.
     *
     * @param linha Linha a dividir
     * @return Campos da linha
     */
    private String[] dividir(String linha) {
        // O limite -1 mantém os campos vazios no fim da linha, para que sejam detetados
        String[] campos = linha.split(RegistoTexto.SEPARADOR, -1);
        for (int i = 0; i < campos.length; i++) {
            campos[i] = campos[i].trim();
        }
        return campos;
    }

    /**
     * Cria um sócio a partir dos campos de uma linha de socios.txt. O primeiro campo indica
     * o tipo de sócio e, por isso, qual a subclasse a instanciar.
     *
     * @param campos Campos da linha
     * @return Sócio criado
     * @throws LinhaInvalidaException se a linha não respeitar o formato ou tiver dados inválidos
     */
    private Socio criarSocio(String[] campos) throws LinhaInvalidaException {
        String tipo = campos[0].toUpperCase();
        try {
            switch (tipo) {
                case SocioIndividual.CODIGO_FICHEIRO -> {
                    exigirCampos(campos, 5);
                    return new SocioIndividual(converterInteiro(campos[1], "número de sócio"), campos[2], campos[3],
                            converterInteiro(campos[4], "ano de nascimento"));
                }
                case SocioEmpresa.CODIGO_FICHEIRO -> {
                    exigirCampos(campos, 6);
                    return new SocioEmpresa(converterInteiro(campos[1], "número de sócio"), campos[2], campos[3],
                            campos[4], campos[5]);
                }
                default -> throw new LinhaInvalidaException("tipo de sócio desconhecido '" + campos[0]
                        + "' (use " + SocioIndividual.CODIGO_FICHEIRO + " ou " + SocioEmpresa.CODIGO_FICHEIRO + ")");
            }
        } catch (IllegalArgumentException e) {
            // Dados rejeitados pelas validações do construtor (e-mail, NIF, ano, ...)
            throw new LinhaInvalidaException(e.getMessage());
        }
    }

    /**
     * Cria um instrutor a partir dos campos de uma linha de instrutores.txt.
     *
     * @param campos Campos da linha
     * @return Instrutor criado
     * @throws LinhaInvalidaException se a linha não respeitar o formato ou tiver dados inválidos
     */
    private Instrutor criarInstrutor(String[] campos) throws LinhaInvalidaException {
        exigirCampos(campos, 4);
        try {
            return new Instrutor(converterInteiro(campos[0], "código"), campos[1], campos[2], campos[3]);
        } catch (IllegalArgumentException e) {
            throw new LinhaInvalidaException(e.getMessage());
        }
    }

    /**
     * Cria uma atividade a partir dos campos de uma linha de atividades.txt. O primeiro campo
     * indica o tipo de atividade e, por isso, qual a subclasse a instanciar.
     *
     * @param campos      Campos da linha
     * @param instrutores Instrutores já carregados, indexados pelo código
     * @return Atividade criada
     * @throws LinhaInvalidaException se a linha não respeitar o formato ou tiver dados inválidos
     */
    private Atividade criarAtividade(String[] campos, Map<Integer, Instrutor> instrutores)
            throws LinhaInvalidaException {
        String tipo = campos[0].toUpperCase();
        boolean aulaGrupo = tipo.equals(AulaGrupo.CODIGO_FICHEIRO);
        if (!aulaGrupo && !tipo.equals(SessaoPT.CODIGO_FICHEIRO)) {
            throw new LinhaInvalidaException("tipo de atividade desconhecido '" + campos[0]
                    + "' (use " + AulaGrupo.CODIGO_FICHEIRO + " ou " + SessaoPT.CODIGO_FICHEIRO + ")");
        }
        exigirCampos(campos, aulaGrupo ? 8 : 7);

        // Campos comuns às duas subclasses
        int codigo = converterInteiro(campos[1], "código");
        String nome = campos[2];
        int codigoInstrutor = converterInteiro(campos[3], "código do instrutor");
        Instrutor instrutor = instrutores.get(codigoInstrutor);
        if (instrutor == null) {
            throw new LinhaInvalidaException("não existe nenhum instrutor com o código " + codigoInstrutor);
        }
        LocalDateTime inicio = converterDataHora(campos[4]);
        int duracao = converterInteiro(campos[5], "duração");

        try {
            if (aulaGrupo) {
                return new AulaGrupo(codigo, nome, instrutor, inicio, duracao, converterModalidade(campos[6]),
                        converterInteiro(campos[7], "capacidade máxima"));
            }
            return new SessaoPT(codigo, nome, instrutor, inicio, duracao, converterNivel(campos[6]));
        } catch (IllegalArgumentException e) {
            throw new LinhaInvalidaException(e.getMessage());
        }
    }

    /**
     * Verifica que uma linha tem o número de campos esperado.
     *
     * @param campos    Campos da linha
     * @param esperados Número de campos esperado
     * @throws LinhaInvalidaException se o número de campos for diferente
     */
    private void exigirCampos(String[] campos, int esperados) throws LinhaInvalidaException {
        if (campos.length != esperados) {
            throw new LinhaInvalidaException("esperados " + esperados + " campos mas foram encontrados " + campos.length);
        }
    }

    /**
     * Converte um campo de texto num número inteiro.
     *
     * @param texto Texto do campo
     * @param campo Nome do campo, usado na mensagem de erro
     * @return Valor inteiro
     * @throws LinhaInvalidaException se o texto não for um número inteiro
     */
    private int converterInteiro(String texto, String campo) throws LinhaInvalidaException {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new LinhaInvalidaException("o campo '" + campo + "' não é um número inteiro: '" + texto + "'");
        }
    }

    /**
     * Converte um campo de texto numa data/hora no formato {@value DataHora#PADRAO}.
     *
     * @param texto Texto do campo
     * @return Data e hora
     * @throws LinhaInvalidaException se a data/hora for inválida
     */
    private LocalDateTime converterDataHora(String texto) throws LinhaInvalidaException {
        try {
            return DataHora.converter(texto);
        } catch (DateTimeParseException e) {
            throw new LinhaInvalidaException("data/hora inválida '" + texto + "' (formato " + DataHora.PADRAO + ")");
        }
    }

    /**
     * Converte um campo de texto numa modalidade (ex.: "YOGA").
     *
     * @param texto Texto do campo
     * @return Modalidade correspondente
     * @throws LinhaInvalidaException se a modalidade não existir
     */
    private Modalidade converterModalidade(String texto) throws LinhaInvalidaException {
        try {
            return Modalidade.valueOf(texto.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new LinhaInvalidaException("modalidade desconhecida '" + texto + "'");
        }
    }

    /**
     * Converte um campo de texto num nível de PT (ex.: "INTERMEDIO").
     *
     * @param texto Texto do campo
     * @return Nível correspondente
     * @throws LinhaInvalidaException se o nível não existir
     */
    private NivelPT converterNivel(String texto) throws LinhaInvalidaException {
        try {
            return NivelPT.valueOf(texto.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new LinhaInvalidaException("nível de PT desconhecido '" + texto + "'");
        }
    }

    /**
     * Apresenta um aviso sobre uma linha ignorada por conter erros.
     *
     * @param nomeFicheiro Ficheiro onde está a linha
     * @param linha        Conteúdo da linha
     * @param motivo       Motivo pelo qual foi ignorada
     */
    private void avisarLinhaIgnorada(String nomeFicheiro, String linha, String motivo) {
        ficheirosComErros.add(nomeFicheiro);
        System.out.println("  Aviso: linha ignorada em " + nomeFicheiro + ": \"" + linha + "\" -> " + motivo);
    }

    /**
     * Se o ficheiro tiver tido erros na leitura, guarda uma cópia do original (com a extensão
     * {@value #EXTENSAO_COPIA}) antes de ele ser substituído, para que as linhas ignoradas
     * possam ser corrigidas e recuperadas. Uma falha nesta cópia não impede a gravação.
     *
     * @param ficheiro Ficheiro que vai ser reescrito
     */
    private void copiarSeTiverErros(File ficheiro) {
        if (!ficheirosComErros.contains(ficheiro.getName()) || !ficheiro.exists()) {
            return;
        }
        File copia = new File(pasta, ficheiro.getName() + EXTENSAO_COPIA);
        try {
            Files.copy(ficheiro.toPath(), copia.toPath(), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("  " + ficheiro.getName() + " tinha erros: o original foi copiado para " + copia.getName() + ".");
        } catch (IOException e) {
            System.out.println("  Aviso: não foi possível criar a cópia " + copia.getName() + ": " + e.getMessage());
        }
    }
}

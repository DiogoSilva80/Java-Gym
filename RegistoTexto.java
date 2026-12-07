/**
 * Interface implementada pelas classes cujos objetos podem ser guardados numa linha de um
 * ficheiro de texto (sócios, instrutores e atividades).
 * <p>
 * Permite que o {@link GestorFicheiros} escreva qualquer um destes objetos com um único
 * método genérico: cada classe sabe converter-se a si própria para texto (polimorfismo),
 * pelo que o gestor de ficheiros não precisa de conhecer o tipo concreto de cada objeto.
 *
 * @author Diogo Silva (2024199827)
 * @author Marta Carvalho (2022284145)
 * @version 2.0
 */
public interface RegistoTexto {

    /**
     * Separador utilizado entre os campos de cada linha dos ficheiros de texto.
     */
    String SEPARADOR = ";";

    /**
     * Devolve a representação do objeto numa única linha de texto, com os campos separados
     * por {@link #SEPARADOR}, pronta a ser escrita no ficheiro correspondente.
     *
     * @return Linha de texto que representa o objeto
     */
    String paraLinhaTexto();
}

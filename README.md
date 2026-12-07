# POOGym

Aplicação de consola em Java para gerir as inscrições dos sócios de um ginásio em aulas de grupo e sessões de personal training.

Projeto da unidade curricular de **Programação Orientada aos Objetos** (2026/2027), Universidade de Coimbra.

## Funcionalidades

- Registo de sócios (individuais e empresa), instrutores e atividades (aulas de grupo e sessões de PT)
- Criação de marcações com cálculo automático do custo final e do desconto do sócio
  - Sócio individual: 10% abaixo dos 18 anos, 15% a partir dos 65
  - Sócio empresa: 20% fixo
- Controlo da lotação das aulas de grupo e de marcações repetidas
- Listagens de sócios, instrutores, atividades e marcações (também ordenadas por custo)
- Estatísticas: resumo de registos, atividade mais popular, valores gastos e poupados por sócio, faturação por categoria e sócio que mais poupou
- Persistência dos dados em ficheiros de texto e num ficheiro de objetos

## Requisitos

- Java 14 ou superior

## Compilar e executar

Na pasta do projeto:

```bash
javac -encoding UTF-8 *.java
java Main
```

Os ficheiros de dados são procurados na pasta onde a aplicação é executada. Para usar outra pasta, indique-a como argumento:

```bash
java Main caminho/para/os/dados
```

Os dados são carregados ao arrancar e guardados ao sair com a opção **0 - Guardar e sair**.

## Ficheiros de dados

| Ficheiro | Conteúdo | Formato |
| --- | --- | --- |
| `socios.txt` | Sócios | `INDIVIDUAL;numero;nome;email;anoNascimento` ou `EMPRESA;numero;nome;email;nomeEmpresa;nif` |
| `instrutores.txt` | Instrutores | `codigo;nome;genero;formacao` |
| `atividades.txt` | Atividades | `GRUPO;codigo;nome;codigoInstrutor;dd/mm/aaaa hh:mm;duracao;MODALIDADE;capacidade` ou `PT;codigo;nome;codigoInstrutor;dd/mm/aaaa hh:mm;duracao;NIVEL` |
| `marcacoes.obj` | Marcações | Ficheiro de objetos serializados |

Nos ficheiros de texto, as linhas vazias e as que começam por `#` são ignoradas. Uma linha com erros é ignorada com um aviso e, ao guardar, o ficheiro original é copiado para `<nome>.bak`.

Modalidades: `YOGA`, `SPINNING`, `ZUMBA`, `CROSSFIT`. Níveis de PT: `INICIACAO`, `INTERMEDIO`, `AVANCADO`.

O repositório inclui dados de demonstração: 6 sócios, 3 instrutores, 8 atividades e 8 marcações.

## Estrutura

| Classe | Responsabilidade |
| --- | --- |
| `Main` | Ponto de entrada: carrega os dados, abre o menu e guarda ao sair |
| `Menu` | Interface de consola e validação do que o utilizador escreve |
| `POOGym` | Gestão das coleções e implementação das funcionalidades |
| `GestorFicheiros` | Leitura e escrita dos ficheiros de texto e de objetos |
| `Socio` (abstrata), `SocioIndividual`, `SocioEmpresa` | Sócios e respetivos descontos |
| `Atividade` (abstrata), `AulaGrupo`, `SessaoPT` | Atividades, custos e lotação |
| `Modalidade`, `NivelPT` | Enumerações com o custo base de cada modalidade e nível |
| `Instrutor`, `Marcacao`, `ValoresSocio` | Instrutores, marcações e totais por sócio |
| `RegistoTexto` | Interface dos objetos guardados em texto |
| `LinhaInvalidaException`, `MarcacaoInvalidaException` | Exceções da aplicação |
| `Validacao`, `DataHora` | Utilitários de validação e de datas |

O diagrama de classes está em `UML_POOGym_Fase2.pdf` e a documentação Javadoc em `Javadoc_POOGym_Fase2.zip`.

## Autores

- Diogo Silva (2024199827)
- Marta Carvalho (2022284145)

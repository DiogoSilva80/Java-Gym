# POOGym

A Java console application for managing gym members' bookings for group classes and personal training sessions.

Project for the **Object-Oriented Programming** course (Programação Orientada aos Objetos, 2026/2027), University of Coimbra.

## Features

- Register members (individual and corporate), instructors and activities (group classes and personal training sessions)
- Create bookings, with the final cost and the member's discount calculated automatically
  - Individual member: 10% under 18, 15% from 65
  - Corporate member: fixed 20%
- Group class capacity limits and duplicate booking checks
- Lists of members, instructors, activities and bookings (bookings can also be sorted by cost)
- Statistics: record summary, most popular activity, amount spent and saved per member, revenue by category and the member who saved the most
- Data persistence in text files and an object file

## Requirements

- Java 14 or later

## Build and run

From the project folder:

```bash
javac -encoding UTF-8 *.java
java Main
```

The data files are read from the folder the application runs in. To use a different folder, pass it as an argument:

```bash
java Main path/to/data
```

Data is loaded at startup and saved on exit with option **0 - Guardar e sair** (save and exit).

> The application's interface and messages are in Portuguese.

## Data files

| File | Contents | Format |
| --- | --- | --- |
| `socios.txt` | Members | `INDIVIDUAL;numero;nome;email;anoNascimento` or `EMPRESA;numero;nome;email;nomeEmpresa;nif` |
| `instrutores.txt` | Instructors | `codigo;nome;genero;formacao` |
| `atividades.txt` | Activities | `GRUPO;codigo;nome;codigoInstrutor;dd/mm/yyyy hh:mm;duracao;MODALIDADE;capacidade` or `PT;codigo;nome;codigoInstrutor;dd/mm/yyyy hh:mm;duracao;NIVEL` |
| `marcacoes.obj` | Bookings | Serialized Java objects |

In the text files, blank lines and lines starting with `#` are ignored. A line with errors is skipped with a warning, and on save the original file is copied to `<name>.bak`.

Class types (`MODALIDADE`): `YOGA`, `SPINNING`, `ZUMBA`, `CROSSFIT`. Training levels (`NIVEL`): `INICIACAO`, `INTERMEDIO`, `AVANCADO`.

The repository includes demo data: 6 members, 3 instructors, 8 activities and 8 bookings.

## Structure

| Class | Responsibility |
| --- | --- |
| `Main` | Entry point: loads the data, opens the menu and saves on exit |
| `Menu` | Console interface and validation of user input |
| `POOGym` | Manages the collections and implements the features |
| `GestorFicheiros` | Reads and writes the text files and the object file |
| `Socio` (abstract), `SocioIndividual`, `SocioEmpresa` | Members and their discounts |
| `Atividade` (abstract), `AulaGrupo`, `SessaoPT` | Activities, costs and capacity |
| `Modalidade`, `NivelPT` | Enums holding the base cost of each class type and level |
| `Instrutor`, `Marcacao`, `ValoresSocio` | Instructors, bookings and per-member totals |
| `RegistoTexto` | Interface for objects saved as text |
| `LinhaInvalidaException`, `MarcacaoInvalidaException` | Application exceptions |
| `Validacao`, `DataHora` | Validation and date utilities |

The class diagram is in `UML_POOGym_Fase2.pdf` and the Javadoc documentation in `Javadoc_POOGym_Fase2.zip`.

## Authors

- Diogo Silva (2024199827)
- Marta Carvalho (2022284145)

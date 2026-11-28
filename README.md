Sistema de Acervo de Biblioteca  Arquivos, Objetos e Concorrencia (Java)

Trabalho da disciplina de Programacao Orientada a Objetos / Concorrencia.
**Grupo:** Gabriel Ferreira, Guilherme Meato, Luis Alfredo Alves **Professor:** Igor Machado

Sistema orientado a objetos em Java com 3 etapas, cada uma com versao sequencial e concorrente:
1. **Geracao de dados** (4 arquivos: pequeno, medio, grande, gigante) : GeradorDados
2. **Leitura e construcao dos objetos** (List<Item> com Livro, Revista, Dvd) : LeitorArquivo
3. **Operacoes concorrentes** (adicionar, remover, buscar, salvar; simulacao com N clientes) : Repositorio com locks e com atores (Apache Pekko)

| Etapa | Responsavel |
|---|---|
| 1 Geracao | Luis Alfredo |
| 2 Leitura | Guilherme Meato |
| 3 Operacoes concorrentes (locks + atores) | Gabriel Ferreira |

Estrutura:

src/biblioteca/          codigo (Item, Livro, Revista, Dvd, Formatador*, Repositorio*, Gerador, Leitor, Simulacao, Main)
src/biblioteca/atores/   versao com atores (Comando, RepositorioActor, RepositorioAtores)
resources/               application.conf do Pekko
resultados/              medicoes (tabelas) do grupo
docs/                    diagrama de classes e graficos
pom.xml                  build Maven (dependencia: pekko-actor-typed)


Como executar
Requisitos: JDK 17+ (testado com Oracle JDK 26.0.2). Maven so e necessario para a versao com atores.

Com Maven (inclui atores recomendado):

mvn -q compile
mvn -q exec:java "-Dexec.args=etapa1"      # gera dados/ e mede a etapa 1
mvn -q exec:java "-Dexec.args=etapa2"      # leitura
mvn -q exec:java "-Dexec.args=etapa3" "-Dops=1000000"   # simulacao: sequencial x locks x atores
mvn -q exec:java "-Dexec.args=menu"        # menu interativo (opcao 3 = Atores)

No PowerShell, mantenha as aspas nos argumentos com =. Para mais memoria: `$env:MAVEN_OPTS="-Xmx4g"`.

Sem Maven (somente JDK; sem a versao de atores):

mkdir out
javac -d out src/biblioteca/*.java
java -Xmx4g -cp out biblioteca.Main etapa1

Opcoes: -Dpequeno= -Dmedio= -Dgrande= -Dgigante= (num de registros), -Daquec= (aquecimentos), -Drep= (repeticoes) -Dops= (operacoes da simulacao).
Avisos WARNING: sun.misc.Unsafe vindos do Pekko no Java 26 podem ser ignorados.

## Requisitos de POO
- **Encapsulamento:** atributos private em Item; protected em getValorBase()/ajustarCopias(); public na API; validcao nos construtores.
- **Heranca:** Livro, Revista, Dvd - Item (abstrata); FormatadorCsv, FormatadorPipe - FormatadorDelimitado (abstrata).
- **Interfaces:** Formatador (2 implementacoes), Repositorio (3: sequencial, locks, atores), Comando (6 mensagens do ator).
- **Polimorfismo:** calcularMulta() e emprestar() sobrescritos; List<Item>; menu e simulacao usam apenas Repositorio e Formatador.

![Diagrama de classes](docs/diagrama_classes.png)

Resultados resumidos (i5-9600KF, 6 nucleos, 16 GB)
- Etapa 1: ate 3,50x (gigante, 8 threads) e 4,16x (grande, 4 threads).
- Etapa 2: ate 3,96x (medio) e 2,65x (gigante), com 8 threads.
- Etapa 3: consistencia preservada em todas as execucoes (locks e atores). Operacoes curtas demais para ganhar com concorrencia: locks entre 0,18x e 0,70x do sequencial; atores mais lentos, sem nenhum lock no codigo.

Tabelas completas em [resultados/resultados.md](resultados/resultados.md).

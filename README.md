# SIGA-atividade-Estruturais

## 1. O que é isto

Importa os alunos de um sistema antigo da secretaria, mostra a situação de cada um(ativo ou inativo) e faz a matrícula do aluno em uma turma, conferindo o CPF, as vagas e o desconto de bolsista. Eu refatorei o código que veio na atividade para que a leitura do sistema antigo ficasse em um lugar só e para que a tela de matrícula não precisasse conhecer todas as etapas do processo.

## 2. Como eu executo?

Requer **JDK 17 ou superior**. Nada além disso: sem Maven, sem internet.

```bash
javac -encoding UTF-8 -d bin src/siga/*.java
java -cp bin siga.Main
```

Saída esperada:

```
=== SIGA — Aula 10: Adapter e Facade (código inicial) ===

1) Importação a partir do sistema legado
   Alunos importados: 4
   Situação segundo o importador:
     2024001 - Maria Silva (ativo)
     2024002 - Joao Souza (inativo)
     2024003 - Ana Pereira (ativo)
     2024004 - Carlos Almeida (ativo)

2) O mesmo dado, convertido por outro trecho do sistema
   Situação segundo o relatório:
     2024001 - Maria Silva (ativo)
     2024002 - Joao Souza (inativo)
     2024003 - Ana Pereira (ativo)
     2024004 - Carlos Almeida (ativo)
   >> DESLIZE 1: a aluna 2024003 aparece INATIVA acima e ATIVA aqui.
      A conversão existe em dois lugares, e as versões divergiram.
   >> DESLIZE 2: o importador depende da classe concreta do legado.

3) Matrícula pela tela
   [e-mail] Confirmação enviada a Maria Silva: Maria Silva em DSM-2A (desconto de 50%)
   [tela] Matrícula realizada: Maria Silva em DSM-2A (desconto de 50%)
   [tela] Erro: CPF inválido.
   [tela] Erro: Aluno não encontrado: 2024009
   [tela] Erro: Turma sem vagas: DSM-2B
   >> DESLIZE 3: a tela precisou receber SEIS colaboradores
      e conhecer a ordem das chamadas, que é regra de negócio.

Sua tarefa: ver o README.md e a ficha de atividade prática.
```

Para gerar a documentação navegável:

```bash
javadoc -d docs/api -sourcepath src -encoding UTF-8 siga
```

## 3. Como está organizado?

```
SIGA-atividade-Estruturais/
├── README.md                          este documento(explica o projeto, como rodar e tem as respostas das etapas)
├── atividade.md                       as etapas da tarefa que eu segui
├── .gitignore                         deixa de fora o bin/ e o docs/api/, que são gerados
├── docs/adr/                          registros das duas decisões principais da refatoração
└── src/siga/
    ├── Aluno.java                     entidade com os dados do aluno(veio pronta)
    ├── Matricula.java                 entidade com aluno, turma e desconto(veio pronta)
    ├── AlunoDAO.java                  interface de gravação e busca dos alunos
    ├── AlunoDAOMemoria.java           guarda os alunos em memória e recusa matrícula repetida
    ├── MatriculaDAO.java              interface de gravação das matrículas
    ├── MatriculaDAOMemoria.java       guarda as matrículas em memória
    ├── SecretariaLegadoWS.java        sistema antigo da secretaria(componente externo, não pode ser alterado)
    ├── FonteDeAlunos.java             interface de onde vêm os alunos, logo ninguém fica preso ao legado
    ├── AdaptadorSecretariaLegado.java converte a tabela do legado em Aluno(único lugar com a regra da minúscula)
    ├── ImportadorAlunos.java          copia os alunos da fonte para o AlunoDAO
    ├── RelatorioSituacao.java         imprime a situação de cada aluno lendo a mesma fonte
    ├── ValidadorCpf.java              confere se o CPF tem 11 dígitos
    ├── ControleVagas.java             vagas por turma(fixas no código) e reserva
    ├── CalculadoraDesconto.java       50% para bolsista e zero para o resto
    ├── NotificadorEmail.java          confirmação por e-mail(só simulada com mensagem na tela)
    ├── FachadaMatricula.java          faz todo o processo de matrícula na ordem certa
    ├── TelaMatricula.java             recebe só a fachada, chama a matrícula e mostra o erro
    └── Main.java                      demonstração que roda tudo em sequência
```

A pergunta que eu quis responder com esse diagrama é: depois da refatoração, do que o importador, o relatório e a tela dependem, e onde ficaram escondidos o sistema legado e as peças da matrícula?

```mermaid
classDiagram
    class FonteDeAlunos {
        <<interface>>
        +listar() List~Aluno~
    }
    class AdaptadorSecretariaLegado {
        -SecretariaLegadoWS servico
        +listar() List~Aluno~
    }
    class FachadaMatricula {
        +matricular(String, String, String) Matricula
    }
    ImportadorAlunos ..> FonteDeAlunos : recebe pelo construtor
    RelatorioSituacao ..> FonteDeAlunos : recebe pelo construtor
    FonteDeAlunos <|.. AdaptadorSecretariaLegado
    AdaptadorSecretariaLegado --> SecretariaLegadoWS : composição
    TelaMatricula --> FachadaMatricula : único colaborador
    FachadaMatricula --> ValidadorCpf
    FachadaMatricula --> AlunoDAO
    FachadaMatricula --> ControleVagas
    FachadaMatricula --> CalculadoraDesconto
    FachadaMatricula --> MatriculaDAO
    FachadaMatricula --> NotificadorEmail
```

Em resumo, o importador e o relatório só conhecem a `FonteDeAlunos`, então o `SecretariaLegadoWS` aparece só atrás do adaptador; e a tela só conhece a `FachadaMatricula`, que é quem fala com as seis peças da matrícula.

## 4. Quais decisões de projeto foram tomadas?

| Decisão | Por quê | Registro |
|---|---|---|
| Leitura do legado pela interface `FonteDeAlunos` com o `AdaptadorSecretariaLegado` | a conversão estava duplicada e divergente(a aluna `2024003` saía com situações diferentes) e o importador ficava preso à classe do legado | [ADR 001](docs/adr/0001-fonte-de-alunos-com-adapter.md) |
| Processo de matrícula na `FachadaMatricula` | a tela recebia seis colaboradores e guardava a ordem das chamadas, que é regra de negócio | [ADR 002](docs/adr/0002-matricula-pela-fachada.md) |
| `SecretariaLegadoWS` mantida sem alteração e usada por composição dentro do adaptador | é um componente de outra equipe que eu não controlo, logo a tarefa era adaptar e não modificar | `atividade.md`, etapa 2 |
| `ImportadorAlunos` e `RelatorioSituacao` recebendo a mesma fonte no `Main` | com a mesma conversão nos dois a situação de cada aluno passou a bater | resposta da etapa 1, no fim deste README |
| Padrões escolhidos a partir do problema(Adapter para o formato legado e Facade para a tela) | a justificativa tinha que partir do problema do SIGA e não só do nome do padrão | resposta da etapa 5, no fim deste README |

## 5. O que ainda não está pronto?

- Não tem persistência real. Os dois DAOs guardam tudo em memória(some quando o programa termina) e o `NotificadorEmail` só imprime na tela.
- O `ValidadorCpf` só confere se o CPF tem 11 dígitos, ou seja, não calcula os dígitos verificadores.
- As turmas e as vagas estão fixas no construtor do `ControleVagas`(`DSM-2A` com 2 e `DSM-2B` com nenhuma) e uma turma desconhecida é tratada como turma sem vagas.
- O desconto é um `double` em fração e o único tipo é bolsista com 50% fixo no `CalculadoraDesconto`.
- A `FachadaMatricula` ainda depende das classes concretas `ValidadorCpf`, `ControleVagas`, `CalculadoraDesconto` e `NotificadorEmail`(está registrado no ADR 002).
- Não existe controle de matrícula duplicada; matricular o mesmo aluno duas vezes grava duas matrículas e gasta duas vagas.
- O `AdaptadorSecretariaLegado` não confere o tamanho das linhas do legado, sempre devolve bolsista como `false` e cria alunos novos a cada `listar()`, logo o relatório não enxerga alterações feitas depois da importação(está registrado no ADR 001).

## 6. Sobre os 13 avisos do Javadoc

Quando eu rodo o `javadoc` aparecem treze avisos de `no comment`:

- construtor do `Aluno` (só copia os parâmetros para os atributos)
- `getMatricula`, `getNome`, `isAtivo`, `setAtivo`, `isBolsista` e `setBolsista` do `Aluno` (só devolvem ou guardam o valor)
- construtor da `Matricula` (só copia os parâmetros para os atributos)
- `getAluno`, `getCodigoTurma` e `getDesconto` da `Matricula` (só devolvem o valor)
- `consultarTabelaAlunos` do `SecretariaLegadoWS` (é o componente externo que não pode ser alterado, e o formato já está explicado no comentário da classe)
- `main` do `Main` (é a demonstração que roda tudo em sequência)
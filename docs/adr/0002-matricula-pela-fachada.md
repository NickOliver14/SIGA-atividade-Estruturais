# ADR 002 — Processo de matrícula concentrado na `FachadaMatricula`

## Contexto

Na versão inicial a `TelaMatricula` recebia seis colaboradores(`ValidadorCpf`, `AlunoDAO`, `ControleVagas`, `CalculadoraDesconto`, `MatriculaDAO` e `NotificadorEmail`) e era ela que chamava cada um na ordem certa: validar o CPF, buscar o aluno, conferir a vaga, calcular o desconto, gravar a matrícula, reservar a vaga e enviar a confirmação. Essa ordem é regra de negócio(reservar a vaga só depois de gravar a matrícula) e estava morando na camada de apresentação, logo qualquer outra tela ou entrada que precisasse matricular teria que repetir a mesma sequência.

## Decisão

Eu criei a classe `FachadaMatricula`, que recebe os seis colaboradores pelo construtor e oferece uma operação só: `matricular(String matricula, String cpf, String codigoTurma)`. Toda a orquestração foi movida para esse método, que lança `IllegalArgumentException` para CPF inválido e `IllegalStateException` para aluno não encontrado ou turma sem vaga. A `TelaMatricula` passou a receber só a fachada e ficou apenas com a chamada e o tratamento de erro(mostrar a mensagem na tela). Quem monta a fachada com as peças é o `Main`.

## Consequências

Primeiro, a tela ficou com um colaborador só e não conhece mais a ordem das etapas; ou seja, mudar o processo de matrícula não mexe na tela. Segundo, outra forma de entrada(uma API ou um teste) pode matricular chamando o mesmo método, sem repetir a sequência. Por fim, o custo é uma classe a mais e o construtor dela continua com seis parâmetros, pois a complexidade não sumiu, só mudou de lugar.

Fora isso, a fachada depende das classes concretas `ValidadorCpf`, `ControleVagas`, `CalculadoraDesconto` e `NotificadorEmail`(só os dois DAOs são interfaces), então trocar uma dessas peças ainda exige alterar a fachada. Também não existe controle de duplicidade, logo matricular o mesmo aluno duas vezes grava duas matrículas e gasta duas vagas.

## Alternativa descartada

Eu considerei deixar a orquestração na `TelaMatricula` e só agrupar as chamadas em um método privado dela. Em tese isso deixaria o método do clique mais curto, mas não resolveria o problema principal visto que a regra de negócio continuaria dentro da tela, com os seis colaboradores no construtor, e qualquer outra entrada do sistema teria que copiar a mesma ordem de chamadas.

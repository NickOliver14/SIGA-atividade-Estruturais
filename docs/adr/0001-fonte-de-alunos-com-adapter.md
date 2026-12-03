# ADR 001 — Leitura do sistema legado atrás da interface `FonteDeAlunos`

## Contexto

Os alunos vêm do `SecretariaLegadoWS`, que é um componente externo que eu não posso alterar e que devolve uma tabela de `String` em que a coluna 0 é a matrícula, a 1 é o nome e a 2 é a situação("A" ou "I", às vezes em minúscula). Na versão inicial a conversão dessa tabela para `Aluno` estava escrita duas vezes, uma no `ImportadorAlunos` e outra no `RelatorioSituacao`, e só uma delas tratava a letra minúscula; com isso a aluna `2024003` aparecia inativa no importador e ativa no relatório. Fora que o `ImportadorAlunos` recebia o `SecretariaLegadoWS` no construtor, logo trocar a origem dos alunos ou testar o importador sem o serviço externo me obrigaria a mexer nele.

## Decisão

Eu criei a interface `FonteDeAlunos` com um único método(`List<Aluno> listar()`) e a classe `AdaptadorSecretariaLegado`, que implementa essa interface e recebe o `SecretariaLegadoWS` por composição no construtor. A conversão das colunas e a regra da letra minúscula(`"A".equalsIgnoreCase(...)`) passaram a existir só dentro do adaptador. Depois fiz o `ImportadorAlunos` e o `RelatorioSituacao` dependerem só da `FonteDeAlunos`, e quem monta o adaptador e passa ele para os dois é o `Main`.

## Consequências

Primeiro, a situação de cada aluno passou a ser a mesma no importador e no relatório, pois os dois usam a mesma conversão. Segundo, o nome `SecretariaLegadoWS` não aparece mais no importador nem no relatório, então trocar a origem dos alunos é criar outra implementação de `FonteDeAlunos` e passar ela no `Main`; inclusive dá para testar o importador com uma fonte falsa. Por fim, o custo é uma interface e uma classe a mais.

Tem limitações que continuam. Cada chamada de `listar()` consulta o legado de novo e cria objetos `Aluno` novos, ou seja, o relatório não enxerga o que foi alterado depois da importação(por exemplo o `setBolsista` que o `Main` faz). O adaptador também não confere o tamanho das linhas, logo uma linha com menos de três colunas derruba a listagem com `ArrayIndexOutOfBoundsException`, e o campo bolsista sempre sai `false` pois o legado não informa isso.

## Alternativa descartada

Eu pensei em só corrigir o trecho do `RelatorioSituacao` para tratar a letra minúscula igual ao importador, ou então criar um método estático utilitário de conversão que os dois chamassem. Em tese isso acabaria com a divergência, mas não resolveria a dependência pois o `ImportadorAlunos` continuaria recebendo a classe concreta do legado; logo trocar a origem ou testar sem o serviço externo ainda exigiria alterar o importador.

 Relatório Técnico – Editor de Texto com Pilhas

**Disciplina: Estruturas de Dados I – IFTO Araguaína
Trabalho 2 – 2026/2: Editor de Texto Simples com Desfazer/Refazer

 1. Objetivo
Desenvolver um editor de texto com interface gráfica (Java Swing) cujo histórico de alterações é gerenciado por pilhas. Desfazer e refazer seguem o princípio LIFO (Last-In, First-Out): a última ação executada é a primeira a ser revertida.

 2. Estrutura do projeto
| Arquivo | Função |
|---|---|
| `Pilha.java` | TAD Pilha (implementação própria): `push`, `pop`, `peek`/`top`, `isEmpty`, `clear`, além de `tamanho` e `listarDoTopoParaBase` (diagnóstico). |
| `NoTexto.java` | Nó da lista encadeada; guarda um estado do texto e a referência ao nó de baixo. |
| `EditorTextoPilhaFrame.java` | Interface gráfica e lógica do editor (usa duas pilhas: `pilhaDesfazer` e `pilhaRefazer`). |

Para executar: `javac *.java` e depois `java EditorTextoPilhaFrame`.

 3. Funcionamento
- O usuário digita direto no documento. Cada alteração empilha o estado anterior em `pilhaDesfazer` e esvazia `pilhaRefazer` (uma ação nova invalida o que havia para refazer).
- Desfazer: o estado atual vai para `pilhaRefazer` e o topo de `pilhaDesfazer` vira o texto atual.
- Refazer: o estado atual volta para `pilhaDesfazer` e o topo de `pilhaRefazer` vira o texto atual.
- Se a pilha correspondente estiver vazia, o programa mostra uma mensagem informativa, sem encerrar.
- Exibir Texto mostra o conteúdo do documento; Exportar para TXT grava o texto em arquivo `.txt` (UTF-8).
- Modo Diagnóstico: painel que lista as duas pilhas do topo para a base, atualizado em tempo real.

 4. Escolha da abordagem: alocação dinâmica vs. estática
Há duas formas clássicas de implementar uma pilha:

- Estática (vetor): capacidade fixa definida de antemão. É simples e tem boa localidade de memória, mas exige escolher um limite. No editor, o histórico depende de quanto o usuário digita, então é impossível prever o tamanho: um limite pequeno perderia histórico ou geraria estouro (*overflow*); um grande desperdiçaria memória. Redimensionar o vetor exigiria copiar todos os elementos.
- Dinâmica (lista encadeada): cada elemento é um nó alocado sob demanda.

Foi escolhida a alocação dinâmica (lista simplesmente encadeada, com o topo na cabeça da lista), pelos motivos:
1. Tamanho imprevisível: a pilha cresce conforme o uso, sem limite artificial e sem overflow (só o limite da memória do computador).
2. Sem realocação: `push` não precisa copiar elementos para um vetor maior.
3. Uso proporcional de memória: só ocupa o que está em uso; `clear()` descarta todos os nós de uma vez, o que combina com o esvaziamento frequente da `pilhaRefazer`.
4. Encaixe natural no LIFO: inserir e remover sempre na cabeça da lista é exatamente o comportamento da pilha.

A desvantagem é o gasto extra de memória com a referência de cada nó, aceitável neste contexto.

Estratégia de histórico: cada entrada das pilhas guarda um *snapshot* completo do texto, em vez de apenas a diferença. É mais simples e menos sujeito a erros, ao custo de mais memória, o que não é problema para um protótipo.

 5. Complexidade de tempo
| Operação | Complexidade | Justificativa |
|---|---|---|
| `push` | O(1) | cria um nó e o liga ao topo |
| `pop` | O(1) | move o topo para o próximo nó |
| `peek` / `top` | O(1) | lê o topo |
| `isEmpty` | O(1) | compara o topo com `null` |
| `clear` | O(1) | descarta a referência ao topo (o coletor de lixo libera os nós) |
| `tamanho` | O(1) | contador mantido a cada `push`/`pop` |
| `listarDoTopoParaBase` | O(n) | percorre os n nós (somente no diagnóstico) |

Operações do editor:
- Desfazer / Refazer: um `pop` e um `push` na pilha, O(1), mais a troca do texto na tela, proporcional ao tamanho L do texto: O(L).
- Alteração do usuário: um `push` e um `clear`, O(1), mais a cópia do texto, O(L).

Complexidade de espaço: O(n · L), com n estados guardados e L o tamanho médio do texto, por causa dos *snapshots*.

 6. Conclusão
A pilha com alocação dinâmica atende bem ao problema: as operações principais custam O(1), não há limite fixo de histórico e a estrutura reproduz diretamente o comportamento LIFO de desfazer e refazer.

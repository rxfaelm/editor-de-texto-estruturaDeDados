# Relatório Técnico – Editor de Texto Simples com Desfazer/Refazer

**Curso:** Tecnologia em Análise e Desenvolvimento de Sistemas – IFTO Araguaína
**Disciplina:** Estruturas de Dados I
**Professor:** Walisson Pereira de Sousa
**Trabalho 2 – 2026/2**

**Integrantes:**
- Rafael Nascimento Melo
- Ramon Bezerra Lima
- Thiago Berson de Sousa
- Gustavo Huan Torres Morais

## 1. Objetivo

Desenvolver um editor de texto simples que controla o histórico de alterações com a estrutura de dados **Pilha**. Desfazer e refazer seguem o princípio **LIFO** (Last-In, First-Out): a última ação feita é a primeira a ser revertida.

## 2. Arquivos

| Arquivo | Função |
|---|---|
| `Pilha.java` | Pilha implementada pelo grupo (nós encadeados), com `push`, `pop`, `peek`, `isEmpty`, `clear`, `tamanho` e `listar`. |
| `EditorTexto.java` | Interface gráfica (Swing) com botões e as operações do editor. Usa duas pilhas: `pilhaDesfazer` e `pilhaRefazer`. |

Para executar, na pasta dos arquivos:

    javac *.java
    java EditorTexto

## 3. Funcionamento

O programa abre uma janela com botões para: inserir palavra, inserir linha, remover N caracteres, remover última linha, desfazer, refazer, exibir texto atual e exportar para TXT. O documento aparece no centro da janela (somente leitura, as alterações são feitas pelos botões) e o modo diagnóstico fica no painel da direita.

- **Inserir/Remover:** o texto anterior é empilhado em `pilhaDesfazer` e a `pilhaRefazer` é esvaziada (uma ação nova invalida o que havia para refazer).
- **Desfazer:** o texto atual vai para `pilhaRefazer` e o topo de `pilhaDesfazer` passa a ser o texto atual. Se a pilha estiver vazia, o programa só mostra uma mensagem.
- **Refazer:** o texto atual volta para `pilhaDesfazer` e o topo de `pilhaRefazer` passa a ser o texto atual. Se a pilha estiver vazia, o programa só mostra uma mensagem.
- **Modo diagnóstico:** painel que mostra as duas pilhas, do topo para a base, com o tamanho de cada uma, atualizado depois de cada ação.
- **Exportar:** grava o texto atual no arquivo `documento.txt`, na pasta do programa.

Cada elemento das pilhas guarda uma cópia completa do texto naquele momento. É uma solução simples e com poucas chances de erro.

## 4. Escolha da abordagem: alocação dinâmica

A pilha foi feita com **alocação dinâmica** (lista encadeada, com o topo no primeiro nó).

- Na alocação **estática** (vetor) seria preciso definir um tamanho máximo. Como não dá para prever quantas alterações o usuário fará, o vetor poderia encher (overflow) e o histórico seria perdido, ou sobraria espaço desperdiçado.
- Na alocação **dinâmica**, cada `push` cria um nó novo, sem limite fixo (apenas a memória do computador) e sem precisar copiar elementos.
- Inserir e remover sempre no primeiro nó da lista é exatamente o comportamento de uma pilha.

A desvantagem é a memória extra que cada nó gasta com a referência para o nó de baixo.

## 5. Complexidade de tempo

| Operação | Complexidade | Motivo |
|---|---|---|
| `push` | O(1) | cria um nó e o liga ao topo |
| `pop` | O(1) | o topo passa a ser o nó de baixo |
| `peek` | O(1) | só lê o topo |
| `isEmpty` | O(1) | compara o topo com `null` |
| `clear` | O(1) | solta a referência do topo |
| `tamanho` | O(1) | contador atualizado a cada `push` e `pop` |
| `exibir` (diagnóstico) | O(n) | percorre os n nós da pilha |

Nas operações do editor, desfazer e refazer fazem um `pop` e um `push` (O(1)). Inserir e remover texto fazem um `push` e um `clear` (O(1)), mais a criação da nova String, que depende do tamanho do texto (O(L)).

Em espaço, o histórico ocupa O(n · L), com n estados guardados e L o tamanho do texto, porque cada estado é uma cópia completa.

## 6. Conclusão

A pilha com alocação dinâmica resolve bem o problema: as operações principais custam O(1), o histórico não tem limite fixo e o comportamento LIFO reproduz diretamente o desfazer e o refazer.

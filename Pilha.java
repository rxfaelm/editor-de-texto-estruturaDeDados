import java.util.ArrayList;
import java.util.List;

/**
 * TAD Pilha (LIFO - Last-In, First-Out) implementado do zero, sem usar
 * 
 *
 * Usa alocação dinâmica: uma lista simplesmente encadeada de NoTexto em que
 * o topo da pilha é a cabeça da lista. Assim, push, pop e peek só mexem no
 * primeiro nó e custam O(1).
 *
 * Neste projeto ela guarda estados do texto (String) e é usada duas vezes:
 * uma instância para Desfazer e outra para Refazer.
 */
public class Pilha {

    /** Nó do topo (último elemento empilhado); null quando a pilha está vazia. */
    private NoTexto topo;

    /** Quantidade de elementos atualmente na pilha. */
    private int tamanho;

    /** Cria uma pilha vazia. */
    public Pilha() {
        this.topo = null;
        this.tamanho = 0;
    }

    /**
     * Empilha (push): coloca um novo estado no topo da pilha. O(1).
     * O novo nó passa a apontar para o antigo topo e vira o novo topo.
     *
     * @param estadoTexto texto a ser guardado
     * @throws IllegalArgumentException se o estado for nulo
     */
    public void push(String estadoTexto) {
        if (estadoTexto == null) {
            throw new IllegalArgumentException("Não é possível empilhar um estado nulo.");
        }
        NoTexto novoNo = new NoTexto(estadoTexto);
        novoNo.proximo = topo;
        topo = novoNo;
        tamanho++;
    }

    /**
     * Desempilha (pop): remove o elemento do topo e o devolve. O(1).
     * O topo passa a ser o nó que estava logo abaixo.
     *
     * @return o texto que estava no topo
     * @throws IllegalStateException se a pilha estiver vazia
     */
    public String pop() {
        if (isEmpty()) {
            throw new IllegalStateException("A pilha está vazia.");
        }
        String removido = topo.estadoTexto;
        topo = topo.proximo;
        tamanho--;
        return removido;
    }

    /**
     * Consulta o topo (peek) sem removê-lo. O(1).
     *
     * @return o texto que está no topo
     * @throws IllegalStateException se a pilha estiver vazia
     */
    public String peek() {
        if (isEmpty()) {
            throw new IllegalStateException("A pilha está vazia.");
        }
        return topo.estadoTexto;
    }

    /** Sinônimo de {@link #peek()}: consulta o topo sem remover. */
    public String top() {
        return peek();
    }

    /**
     * Verifica se a pilha não tem elementos. O(1).
     *
     * @return true se estiver vazia
     */
    public boolean isEmpty() {
        return topo == null;
    }

    /**
     * Esvazia a pilha por completo. O(1).
     * Basta soltar a referência do topo; o coletor de lixo do Java libera os nós.
     */
    public void clear() {
        topo = null;
        tamanho = 0;
    }

    /**
     * Informa quantos elementos a pilha possui. O(1).
     *
     * @return número de elementos
     */
    public int tamanho() {
        return tamanho;
    }

    /**
     * Usado pelo Modo Diagnóstico: devolve uma cópia dos elementos do topo
     * para a base, SEM alterar a pilha. O(n).
     *
     * @return lista com o topo na posição 0 (vazia se a pilha estiver vazia)
     */
    public List<String> listarDoTopoParaBase() {
        List<String> elementos = new ArrayList<>();
        NoTexto atual = topo;
        while (atual != null) {
            elementos.add(atual.estadoTexto);
            atual = atual.proximo;
        }
        return elementos;
    }
}

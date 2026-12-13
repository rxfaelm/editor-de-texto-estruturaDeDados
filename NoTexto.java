/**
 * Nó da lista encadeada usada internamente pela Pilha (alocação dinâmica).
 *
 * Cada nó guarda UM estado completo do texto (um "snapshot" do documento)
 * e uma referência para o nó que está logo abaixo dele na pilha.
 *
 *   topo -> [estado C] -> [estado B] -> [estado A] -> null
 */
class NoTexto {

    /** Conteúdo completo do documento naquele momento. */
    String estadoTexto;

    /** Nó imediatamente abaixo na pilha; é null quando este nó é a base. */
    NoTexto proximo;

    /**
     * Cria um nó isolado (ainda não ligado a nenhum outro).
     *
     * @param estadoTexto texto do documento que este nó vai guardar
     */
    public NoTexto(String estadoTexto) {
        this.estadoTexto = estadoTexto;
        this.proximo = null;
    }
}

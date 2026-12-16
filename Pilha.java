public class Pilha {

    private class No {
        public String texto;
        public No proximo;

        public No(String texto){
            this.texto = texto;
            this.proximo = null;
        }
    }

    private No topo;
    private int tamanho;

    public Pilha(){
        this.topo = null;
        this.tamanho = 0;
    }

    // coloca um texto no topo da pilha
    public void push(String texto){
        No novoNo = new No(texto);
        novoNo.proximo = topo;
        topo = novoNo;
        tamanho++;
    }

    // tira o texto do topo e devolve ele
    public String pop(){
        if(isEmpty()){
            return null;
        }
        String removido = topo.texto;
        topo = topo.proximo;
        tamanho--;
        return removido;
    }

    // olha o topo sem tirar
    public String peek(){
        if(isEmpty()){
            return null;
        }
        return topo.texto;
    }

    public boolean isEmpty(){
        return topo == null;
    }

    // esvazia a pilha
    public void clear(){
        topo = null;
        tamanho = 0;
    }

    public int tamanho(){
        return tamanho;
    }

    // devolve as linhas da pilha, do topo para a base
    public String listar(){
        if(isEmpty()){
            return "  (vazia)\n";
        }
        String resultado = "";
        No atual = topo;
        while(atual != null){
            resultado += "  [" + atual.texto.replace("\n","\\n") + "]\n";
            atual = atual.proximo;
        }
        return resultado;
    }
}

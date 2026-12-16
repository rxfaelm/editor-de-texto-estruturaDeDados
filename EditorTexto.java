import javax.swing.JFrame;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.JOptionPane;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.io.FileWriter;
import java.io.IOException;

public class EditorTexto extends JFrame implements ActionListener {

    String texto = "";
    Pilha pilhaDesfazer = new Pilha();
    Pilha pilhaRefazer = new Pilha();

    JTextArea areaTexto = new JTextArea();
    JTextArea areaDiagnostico = new JTextArea();

    JButton btnPalavra = new JButton("Inserir palavra");
    JButton btnLinha = new JButton("Inserir linha");
    JButton btnRemoverN = new JButton("Remover N caracteres");
    JButton btnRemoverLinha = new JButton("Remover ultima linha");
    JButton btnDesfazer = new JButton("Desfazer");
    JButton btnRefazer = new JButton("Refazer");
    JButton btnExibir = new JButton("Exibir texto atual");
    JButton btnExportar = new JButton("Exportar para TXT");

    public EditorTexto(){
        super("Editor de Texto - Estruturas de Dados I");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // botoes no topo da janela
        JPanel painelBotoes = new JPanel(new GridLayout(2, 4, 6, 6));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        JButton[] botoes = {btnPalavra, btnLinha, btnRemoverN, btnRemoverLinha,
                            btnDesfazer, btnRefazer, btnExibir, btnExportar};
        for(int i = 0; i < botoes.length; i++){
            botoes[i].addActionListener(this);
            painelBotoes.add(botoes[i]);
        }
        add(painelBotoes, BorderLayout.NORTH);

        // texto do documento (so leitura, a edicao e pelos botoes)
        areaTexto.setEditable(false);
        areaTexto.setFont(new Font("Monospaced", Font.PLAIN, 15));
        JScrollPane scrollTexto = new JScrollPane(areaTexto);
        scrollTexto.setBorder(BorderFactory.createTitledBorder("Documento"));
        add(scrollTexto, BorderLayout.CENTER);

        // modo diagnostico, atualiza a cada acao
        areaDiagnostico.setEditable(false);
        areaDiagnostico.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollDiag = new JScrollPane(areaDiagnostico);
        scrollDiag.setBorder(BorderFactory.createTitledBorder("Modo diagnostico (topo para base)"));
        scrollDiag.setPreferredSize(new java.awt.Dimension(250, 0));
        add(scrollDiag, BorderLayout.EAST);

        atualizarTela();
        setSize(900, 480);
        setLocationRelativeTo(null);
    }

    public void actionPerformed(ActionEvent e){
        Object origem = e.getSource();

        if(origem == btnPalavra){
            inserir(" ");
        }else if(origem == btnLinha){
            inserir("\n");
        }else if(origem == btnRemoverN){
            removerCaracteres();
        }else if(origem == btnRemoverLinha){
            removerLinha();
        }else if(origem == btnDesfazer){
            desfazer();
        }else if(origem == btnRefazer){
            refazer();
        }else if(origem == btnExibir){
            exibir();
        }else if(origem == btnExportar){
            exportar();
        }
        atualizarTela();
    }

    // atualiza o texto e as pilhas na janela
    void atualizarTela(){
        areaTexto.setText(texto);
        areaDiagnostico.setText("PILHA DESFAZER (tamanho: " + pilhaDesfazer.tamanho() + ")\n"
                + pilhaDesfazer.listar()
                + "\nPILHA REFAZER (tamanho: " + pilhaRefazer.tamanho() + ")\n"
                + pilhaRefazer.listar());
    }

    // toda alteracao passa por aqui: guarda o texto antigo e limpa o refazer
    void alterar(String novoTexto){
        pilhaDesfazer.push(texto);
        pilhaRefazer.clear();
        texto = novoTexto;
    }

    // separador " " insere palavra e "\n" insere linha
    void inserir(String separador){
        String novo = JOptionPane.showInputDialog(this, "Digite o texto:");
        if(novo == null){
            return;
        }
        if(novo.isEmpty()){
            JOptionPane.showMessageDialog(this, "Nada foi digitado.");
        }else if(texto.isEmpty()){
            alterar(novo);
        }else{
            alterar(texto + separador + novo);
        }
    }

    // apaga os ultimos N caracteres
    void removerCaracteres(){
        if(texto.isEmpty()){
            JOptionPane.showMessageDialog(this, "Nao ha texto para remover.");
            return;
        }
        String entrada = JOptionPane.showInputDialog(this, "Quantos caracteres deseja remover?");
        if(entrada == null){
            return;
        }
        try{
            int n = Integer.parseInt(entrada.trim());
            if(n >= 1 && n <= texto.length()){
                alterar(texto.substring(0, texto.length() - n));
            }else{
                JOptionPane.showMessageDialog(this, "Digite um numero de 1 ate " + texto.length() + ".");
            }
        }catch(NumberFormatException ex){
            JOptionPane.showMessageDialog(this, "Digite apenas numeros.");
        }
    }

    // apaga a ultima linha
    void removerLinha(){
        if(texto.isEmpty()){
            JOptionPane.showMessageDialog(this, "Nao ha texto para remover.");
            return;
        }
        int posicao = texto.lastIndexOf("\n");
        if(posicao == -1){
            alterar("");
        }else{
            alterar(texto.substring(0, posicao));
        }
    }

    // o texto atual vai para o refazer e volta o topo do desfazer
    void desfazer(){
        if(pilhaDesfazer.isEmpty()){
            JOptionPane.showMessageDialog(this, "Nao ha nada para desfazer.");
        }else{
            pilhaRefazer.push(texto);
            texto = pilhaDesfazer.pop();
        }
    }

    // o texto atual vai para o desfazer e volta o topo do refazer
    void refazer(){
        if(pilhaRefazer.isEmpty()){
            JOptionPane.showMessageDialog(this, "Nao ha nada para refazer.");
        }else{
            pilhaDesfazer.push(texto);
            texto = pilhaRefazer.pop();
        }
    }

    void exibir(){
        if(texto.isEmpty()){
            JOptionPane.showMessageDialog(this, "(documento vazio)");
        }else{
            JOptionPane.showMessageDialog(this, texto, "Texto atual", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // salva o texto no arquivo documento.txt
    void exportar(){
        try{
            FileWriter arquivo = new FileWriter("documento.txt");
            arquivo.write(texto);
            arquivo.close();
            JOptionPane.showMessageDialog(this, "Texto salvo em documento.txt");
        }catch(IOException ex){
            JOptionPane.showMessageDialog(this, "Erro ao salvar o arquivo.");
        }
    }

    public static void main(String[] args){
        EditorTexto janela = new EditorTexto();
        janela.setVisible(true);
    }
}

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Janela principal: editor de texto simples com interface gráfica (Swing).
 *
 * O usuário digita direto na área do documento. O histórico de alterações é
 * gerenciado por duas pilhas (classe Pilha, implementação própria):
 *  - pilhaDesfazer: estados anteriores do texto (usada pelo botão Desfazer);
 *  - pilhaRefazer:  estados que foram desfeitos (usada pelo botão Refazer).
 */
public class EditorTextoPilhaFrame extends JFrame {

    // ---------------------------------------------------------------
    // Atributos
    // ---------------------------------------------------------------

    /** Estados anteriores do texto; o topo é o estado salvo mais recentemente. */
    private final Pilha pilhaDesfazer = new Pilha();

    /** Estados desfeitos, disponíveis para refazer; é esvaziada a cada nova alteração. */
    private final Pilha pilhaRefazer = new Pilha();

    /** Área onde o usuário digita o documento. */
    private final JTextArea areaDocumento = new JTextArea();

    /** Área somente leitura do Modo Diagnóstico, que mostra o conteúdo das pilhas. */
    private final JTextArea areaDiagnostico = new JTextArea(8, 50);

    /**
     * Último estado conhecido do texto. É ele que vai para a pilhaDesfazer na
     * próxima alteração (o DocumentListener só é avisado depois que o texto
     * já mudou, então precisamos guardar o valor anterior por conta própria).
     */
    private String textoAtual = "";

    /**
     * true enquanto o PROGRAMA (Desfazer/Refazer) altera o texto. Evita que
     * essa troca seja confundida com uma digitação do usuário e empilhada.
     */
    private boolean aplicandoMudanca = false;

    // ---------------------------------------------------------------
    // Construção da interface
    // ---------------------------------------------------------------

    /** Monta a janela, configura as áreas de texto e registra o ouvinte de alterações. */
    public EditorTextoPilhaFrame() {
        super("Editor de Texto com Pilhas (LIFO) - ED1");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        areaDocumento.setLineWrap(true);
        areaDocumento.setWrapStyleWord(true);
        areaDocumento.setFont(new Font("Monospaced", Font.PLAIN, 14));

        areaDiagnostico.setEditable(false);
        areaDiagnostico.setFont(new Font("Monospaced", Font.PLAIN, 12));

        // Toda digitação/remoção feita pelo usuário vira uma entrada no histórico
        areaDocumento.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aoUsuarioAlterarTexto();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aoUsuarioAlterarTexto();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // atributos de estilo: não alteram o conteúdo, nada a fazer
            }
        });

        add(montarPainelTopo(), BorderLayout.NORTH);
        add(montarPainelCentro(), BorderLayout.CENTER);
        add(montarPainelRodape(), BorderLayout.SOUTH);

        atualizarDiagnostico();
    }

    /** Cria a barra superior com os botões Desfazer, Refazer, Exibir Texto e Exportar. */
    private JPanel montarPainelTopo() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));

        JButton btnDesfazer = new JButton("Desfazer");
        JButton btnRefazer = new JButton("Refazer");
        JButton btnExibir = new JButton("Exibir Texto");
        JButton btnExportar = new JButton("Exportar para TXT");

        painel.add(btnDesfazer);
        painel.add(btnRefazer);
        painel.add(btnExibir);
        painel.add(btnExportar);

        // Liga cada botão ao método correspondente
        btnDesfazer.addActionListener(e -> desfazer());
        btnRefazer.addActionListener(e -> refazer());
        btnExibir.addActionListener(e -> exibirTextoAtual());
        btnExportar.addActionListener(e -> exportarTxt());

        return painel;
    }

    /** Cria a parte central: o documento em cima e o Modo Diagnóstico embaixo. */
    private JSplitPane montarPainelCentro() {
        JPanel painelDoc = new JPanel(new BorderLayout());
        painelDoc.setBorder(BorderFactory.createTitledBorder("Documento Atual"));
        painelDoc.add(new JScrollPane(areaDocumento), BorderLayout.CENTER);

        JPanel painelDiag = new JPanel(new BorderLayout());
        painelDiag.setBorder(BorderFactory.createTitledBorder("Modo Diagnóstico (Topo -> Base)"));
        painelDiag.add(new JScrollPane(areaDiagnostico), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, painelDoc, painelDiag);
        split.setResizeWeight(0.65);
        return split;
    }

    /** Cria o rodapé com o botão que atualiza manualmente o Modo Diagnóstico. */
    private JPanel montarPainelRodape() {
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAtualizarDiag = new JButton("Atualizar Diagnóstico");
        btnAtualizarDiag.addActionListener(e -> atualizarDiagnostico());
        rodape.add(btnAtualizarDiag);
        return rodape;
    }

    // ---------------------------------------------------------------
    // Controle do histórico (uso das pilhas)
    // ---------------------------------------------------------------

    /**
     * Chamado a cada alteração feita pelo usuário no texto.
     * Regra do trabalho: o estado anterior é empilhado em pilhaDesfazer e a
     * pilhaRefazer é completamente esvaziada (uma nova ação invalida o "refazer").
     */
    private void aoUsuarioAlterarTexto() {
        if (aplicandoMudanca) {
            return; // a mudança veio de Desfazer/Refazer, não deve ser registrada
        }
        pilhaDesfazer.push(textoAtual);          // guarda o estado anterior
        pilhaRefazer.clear();                    // esvazia o histórico de refazer
        textoAtual = areaDocumento.getText();    // novo estado passa a ser o atual
        atualizarDiagnostico();
    }

    /**
     * Troca o texto exibido por código, sem disparar o registro automático
     * no histórico (usa a flag aplicandoMudanca).
     *
     * @param novoTexto texto que passará a ser exibido
     * @throws IllegalArgumentException se o texto for nulo
     */
    private void aplicarTexto(String novoTexto) {
        if (novoTexto == null) {
            throw new IllegalArgumentException("O texto a aplicar não pode ser nulo.");
        }
        aplicandoMudanca = true;
        try {
            areaDocumento.setText(novoTexto);
            textoAtual = novoTexto;
        } finally {
            aplicandoMudanca = false; // garante que a flag volte ao normal mesmo com erro
        }
    }

    /**
     * Desfazer (Undo): reverte a última alteração.
     * O estado atual vai para a pilhaRefazer e o topo da pilhaDesfazer
     * (removido por pop) passa a ser o texto atual.
     * Se não houver o que desfazer, apenas mostra uma mensagem informativa.
     */
    private void desfazer() {
        if (pilhaDesfazer.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Não há alterações na pilha Desfazer.",
                "Aviso",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        pilhaRefazer.push(textoAtual);
        aplicarTexto(pilhaDesfazer.pop());

        atualizarDiagnostico();
    }

    /**
     * Refazer (Redo): reaplica a última ação desfeita.
     * O estado atual volta para a pilhaDesfazer e o topo da pilhaRefazer
     * (removido por pop) passa a ser o texto atual.
     * Se não houver o que refazer, apenas mostra uma mensagem informativa.
     */
    private void refazer() {
        if (pilhaRefazer.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Não há alterações na pilha Refazer.",
                "Aviso",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        pilhaDesfazer.push(textoAtual);
        aplicarTexto(pilhaRefazer.pop());

        atualizarDiagnostico();
    }

    
    // Exibir, exportar e diagnóstico
    
    /** Exibir Texto Atual: mostra o conteúdo do documento em uma caixa de diálogo. */
    private void exibirTextoAtual() {
        String conteudo = areaDocumento.getText();
        JOptionPane.showMessageDialog(
            this,
            conteudo.isEmpty() ? "(Documento vazio)" : conteudo,
            "Texto Atual",
            JOptionPane.INFORMATION_MESSAGE
        );
        atualizarDiagnostico();
    }

    /**
     * Exportar Documento: pergunta onde salvar e grava o texto atual em um
     * arquivo .txt.
     * Erros de gravação são mostrados em uma mensagem, sem fechar.
     */
    private void exportarTxt() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("documento_exportado.txt"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File arquivo = chooser.getSelectedFile();
            if (!arquivo.getName().toLowerCase().endsWith(".txt")) {
                arquivo = new File(arquivo.getAbsolutePath() + ".txt");
            }

            // try-with-resources fecha o arquivo automaticamente
            try (BufferedWriter writer = new BufferedWriter(
                    new FileWriter(arquivo, StandardCharsets.UTF_8))) {
                writer.write(areaDocumento.getText());
                JOptionPane.showMessageDialog(this, "Arquivo salvo com sucesso!");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Erro ao exportar: " + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    /**
     * Modo Diagnóstico: reescreve a área inferior com o conteúdo atual das
     * pilhas Desfazer e Refazer, do topo para a base .
     */
    private void atualizarDiagnostico() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== PILHA DESFAZER (tamanho: ").append(pilhaDesfazer.tamanho()).append(") ===\n");
        formatarListaPilha(sb, pilhaDesfazer.listarDoTopoParaBase());

        sb.append("\n=== PILHA REFAZER (tamanho: ").append(pilhaRefazer.tamanho()).append(") ===\n");
        formatarListaPilha(sb, pilhaRefazer.listarDoTopoParaBase());

        areaDiagnostico.setText(sb.toString());
    }

    /**
     * Escreve os itens de uma pilha no StringBuilder, um por linha, marcando o
     * topo com "TOPO ->". Quebras de linha dos textos aparecem como "\n" para
     * cada estado ocupar uma única linha no diagnóstico.
     *
     * @param sb    onde o texto formatado é acrescentado
     * @param itens elementos da pilha, do topo para a base
     */
    private void formatarListaPilha(StringBuilder sb, List<String> itens) {
        if (itens.isEmpty()) {
            sb.append("  [vazia]\n");
            return;
        }
        for (int i = 0; i < itens.size(); i++) {
            String marcador = (i == 0) ? "TOPO -> " : "        ";
            String resumido = itens.get(i).replace("\n", "\\n");
            sb.append(marcador).append("\"").append(resumido).append("\"\n");
        }
    }

        
    // Ponto de entrada
    

    /** Inicia o programa abrindo a janela na thread de eventos do Swing. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EditorTextoPilhaFrame().setVisible(true));
    }
}

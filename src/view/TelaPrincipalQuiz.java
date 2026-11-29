package view;

import dao.JogadorDAO;
import dao.PartidaDAO;
import dao.QuestaoDAO;
import exception.RegraQuizException;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;

public class TelaPrincipalQuiz extends JFrame {

    private final JogadorDAO jogadorDAO = new JogadorDAO();
    private final QuestaoDAO questaoDAO = new QuestaoDAO();
    private final PartidaDAO partidaDAO = new PartidaDAO();

    // Componentes Aba Jogadores
    private JTextField txtJogId, txtJogNome, txtJogApelido;
    private DefaultTableModel modelJogadores;
    private JTable tblJogadores;

    // Componentes Aba Questões
    private JTextField txtQuestId, txtQuestEnunciado, txtQuestPontos;
    private JComboBox<String> cbTipoQuestao;
    private JTextField txtAltA, txtAltB, txtAltC, txtGabarito, txtDificuldade;
    private DefaultTableModel modelQuestoes;
    private JTable tblQuestoes;

    // Componentes Aba Ranking / Partidas
    private JTextField txtPartId, txtPartPontos;
    private JComboBox<Jogador> cbJogadoresPartida;
    private DefaultTableModel modelRanking;
    private JTable tblRanking;

    // Componentes Aba Jogar Quiz
    private JComboBox<Jogador> cbJogadorQuiz;
    private JTextArea txtAreaPergunta;
    private JTextField txtRespostaQuiz;
    private JLabel lblStatusQuiz;
    private JButton btnResponderQuiz;
    private Partida partidaAtual;
    private int indiceQuestaoAtual = 0;

    public TelaPrincipalQuiz() {
        setTitle("Sistema de Quiz com Ranking - POO 2026");
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("1. Jogadores", criarPainelJogadores());
        abas.addTab("2. Questões", criarPainelQuestoes());
        abas.addTab("3. Ranking e Partidas (JOIN / Transação)", criarPainelPartidas());
        abas.addTab("4. Jogar Quiz", criarPainelJogar());

        add(abas);
        atualizarTudo();
    }

    // ==================== ABA 1: JOGADORES ====================
    private JPanel criarPainelJogadores() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        txtJogId = new JTextField();
        txtJogId.setEditable(false);
        txtJogNome = new JTextField();
        txtJogApelido = new JTextField();

        form.add(new JLabel("ID (automático):"));
        form.add(txtJogId);
        form.add(new JLabel("Nome completo:"));
        form.add(txtJogNome);
        form.add(new JLabel("Apelido (Nickname):"));
        form.add(txtJogApelido);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSalvar = new JButton("Inserir");
        JButton btnAtualizar = new JButton("Alterar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");

        botoes.add(btnSalvar);
        botoes.add(btnAtualizar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        modelJogadores = new DefaultTableModel(new String[]{"ID", "Nome", "Apelido"}, 0);
        tblJogadores = new JTable(modelJogadores);

        tblJogadores.getSelectionModel().addListSelectionListener(e -> {
            int row = tblJogadores.getSelectedRow();
            if (row >= 0) {
                txtJogId.setText(modelJogadores.getValueAt(row, 0).toString());
                txtJogNome.setText(modelJogadores.getValueAt(row, 1).toString());
                txtJogApelido.setText(modelJogadores.getValueAt(row, 2).toString());
            }
        });

        btnSalvar.addActionListener(e -> {
            try {
                Jogador j = new Jogador(null, txtJogNome.getText(), txtJogApelido.getText());
                jogadorDAO.inserir(j);
                JOptionPane.showMessageDialog(this, "Jogador cadastrado com sucesso!");
                limparCamposJogador();
                atualizarTudo();
            } catch (RegraQuizException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnAtualizar.addActionListener(e -> {
            try {
                if (txtJogId.getText().isBlank()) throw new RegraQuizException("Selecione um jogador na tabela.");
                int id = Integer.parseInt(txtJogId.getText());
                Jogador j = new Jogador(id, txtJogNome.getText(), txtJogApelido.getText());
                jogadorDAO.atualizar(j);
                JOptionPane.showMessageDialog(this, "Jogador atualizado!");
                limparCamposJogador();
                atualizarTudo();
            } catch (RegraQuizException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnExcluir.addActionListener(e -> {
            try {
                if (txtJogId.getText().isBlank()) throw new RegraQuizException("Selecione um jogador na tabela.");
                int id = Integer.parseInt(txtJogId.getText());
                jogadorDAO.excluir(id);
                JOptionPane.showMessageDialog(this, "Jogador excluído!");
                limparCamposJogador();
                atualizarTudo();
            } catch (RegraQuizException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnLimpar.addActionListener(e -> limparCamposJogador());

        painel.add(topo, BorderLayout.NORTH);
        painel.add(new JScrollPane(tblJogadores), BorderLayout.CENTER);
        return painel;
    }

    private void limparCamposJogador() {
        txtJogId.setText("");
        txtJogNome.setText("");
        txtJogApelido.setText("");
    }

    // ==================== ABA 2: QUESTÕES ====================
    private JPanel criarPainelQuestoes() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(5, 4, 5, 5));
        txtQuestId = new JTextField();
        txtQuestId.setEditable(false);
        cbTipoQuestao = new JComboBox<>(new String[]{"ME (Múltipla Escolha)", "VF (Verdadeiro/Falso)"});
        txtQuestEnunciado = new JTextField();
        txtQuestPontos = new JTextField("10");
        txtAltA = new JTextField();
        txtAltB = new JTextField();
        txtAltC = new JTextField();
        txtGabarito = new JTextField("A");
        txtDificuldade = new JTextField("1");

        form.add(new JLabel("ID:"));
        form.add(txtQuestId);
        form.add(new JLabel("Tipo:"));
        form.add(cbTipoQuestao);

        form.add(new JLabel("Enunciado:"));
        form.add(txtQuestEnunciado);
        form.add(new JLabel("Pontos Base:"));
        form.add(txtQuestPontos);

        form.add(new JLabel("Alt A (só ME):"));
        form.add(txtAltA);
        form.add(new JLabel("Alt B (só ME):"));
        form.add(txtAltB);

        form.add(new JLabel("Alt C (só ME):"));
        form.add(txtAltC);
        form.add(new JLabel("Gabarito (A/B/C ou V/F):"));
        form.add(txtGabarito);

        form.add(new JLabel("Dificuldade 1-3 (só ME):"));
        form.add(txtDificuldade);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSalvar = new JButton("Inserir");
        JButton btnAtualizar = new JButton("Alterar");
        JButton btnExcluir = new JButton("Excluir");
        botoes.add(btnSalvar);
        botoes.add(btnAtualizar);
        botoes.add(btnExcluir);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        modelQuestoes = new DefaultTableModel(new String[]{"ID", "Tipo", "Enunciado", "Pontos Base", "Pontos Calculados (Polimorfismo)"}, 0);
        tblQuestoes = new JTable(modelQuestoes);

        tblQuestoes.getSelectionModel().addListSelectionListener(e -> {
            int row = tblQuestoes.getSelectedRow();
            if (row >= 0) {
                txtQuestId.setText(modelQuestoes.getValueAt(row, 0).toString());
                txtQuestEnunciado.setText(modelQuestoes.getValueAt(row, 2).toString());
                txtQuestPontos.setText(modelQuestoes.getValueAt(row, 3).toString());
            }
        });

        btnSalvar.addActionListener(e -> {
            try {
                Questao q = montarQuestaoDaTela(null);
                questaoDAO.inserir(q);
                JOptionPane.showMessageDialog(this, "Questão cadastrada!");
                atualizarTudo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnAtualizar.addActionListener(e -> {
            try {
                if (txtQuestId.getText().isBlank()) throw new RegraQuizException("Selecione uma questão.");
                int id = Integer.parseInt(txtQuestId.getText());
                Questao q = montarQuestaoDaTela(id);
                questaoDAO.atualizar(q);
                JOptionPane.showMessageDialog(this, "Questão atualizada!");
                atualizarTudo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnExcluir.addActionListener(e -> {
            try {
                if (txtQuestId.getText().isBlank()) throw new RegraQuizException("Selecione uma questão.");
                questaoDAO.excluir(Integer.parseInt(txtQuestId.getText()));
                JOptionPane.showMessageDialog(this, "Questão excluída!");
                atualizarTudo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        painel.add(topo, BorderLayout.NORTH);
        painel.add(new JScrollPane(tblQuestoes), BorderLayout.CENTER);
        return painel;
    }

    private Questao montarQuestaoDaTela(Integer id) {
        int pontos;
        try {
            pontos = Integer.parseInt(txtQuestPontos.getText().trim());
        } catch (NumberFormatException e) {
            throw new RegraQuizException("Pontos base deve ser um número inteiro.");
        }

        if (cbTipoQuestao.getSelectedIndex() == 0) {
            int dif;
            try {
                dif = Integer.parseInt(txtDificuldade.getText().trim());
            } catch (NumberFormatException e) {
                throw new RegraQuizException("Dificuldade deve ser um número entre 1 e 3.");
            }
            char gab = txtGabarito.getText().isBlank() ? 'X' : txtGabarito.getText().trim().charAt(0);
            return new QuestaoMultiplaEscolha(id, txtQuestEnunciado.getText(), pontos,
                    txtAltA.getText(), txtAltB.getText(), txtAltC.getText(), gab, dif);
        } else {
            boolean gabVF = txtGabarito.getText().trim().equalsIgnoreCase("V");
            return new QuestaoVerdadeiroFalso(id, txtQuestEnunciado.getText(), pontos, gabVF);
        }
    }

    // ==================== ABA 3: RANKING E PARTIDAS ====================
    private JPanel criarPainelPartidas() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        txtPartId = new JTextField();
        txtPartId.setEditable(false);
        cbJogadoresPartida = new JComboBox<>();
        txtPartPontos = new JTextField();

        form.add(new JLabel("ID Partida:"));
        form.add(txtPartId);
        form.add(new JLabel("Jogador:"));
        form.add(cbJogadoresPartida);
        form.add(new JLabel("Pontuação Obtida:"));
        form.add(txtPartPontos);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSalvar = new JButton("Registrar Partida");
        JButton btnAtualizar = new JButton("Alterar Partida");
        JButton btnExcluir = new JButton("Excluir Partida");
        JButton btnTransacao = new JButton("Novo Jogador + Partida (Transação)");

        botoes.add(btnSalvar);
        botoes.add(btnAtualizar);
        botoes.add(btnExcluir);
        botoes.add(btnTransacao);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        modelRanking = new DefaultTableModel(new String[]{"ID Partida", "Apelido (JOIN)", "Nome do Jogador (JOIN)", "Pontuação"}, 0);
        tblRanking = new JTable(modelRanking);

        tblRanking.getSelectionModel().addListSelectionListener(e -> {
            int row = tblRanking.getSelectedRow();
            if (row >= 0) {
                txtPartId.setText(modelRanking.getValueAt(row, 0).toString());
                txtPartPontos.setText(modelRanking.getValueAt(row, 3).toString());
            }
        });

        btnSalvar.addActionListener(e -> {
            try {
                Jogador jog = (Jogador) cbJogadoresPartida.getSelectedItem();
                int pts = Integer.parseInt(txtPartPontos.getText().trim());
                Partida p = new Partida(null, jog);
                p.registrarPontos(pts);
                partidaDAO.inserir(p);
                JOptionPane.showMessageDialog(this, "Partida registrada no Ranking!");
                atualizarTudo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnAtualizar.addActionListener(e -> {
            try {
                if (txtPartId.getText().isBlank()) throw new RegraQuizException("Selecione uma partida.");
                Jogador jog = (Jogador) cbJogadoresPartida.getSelectedItem();
                int id = Integer.parseInt(txtPartId.getText());
                int pts = Integer.parseInt(txtPartPontos.getText().trim());
                Partida p = new Partida(id, jog);
                p.registrarPontos(pts);
                partidaDAO.atualizar(p);
                JOptionPane.showMessageDialog(this, "Partida atualizada!");
                atualizarTudo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnExcluir.addActionListener(e -> {
            try {
                if (txtPartId.getText().isBlank()) throw new RegraQuizException("Selecione uma partida.");
                partidaDAO.excluir(Integer.parseInt(txtPartId.getText()));
                JOptionPane.showMessageDialog(this, "Partida excluída!");
                atualizarTudo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        // PONTO EXTRA E5: Testa Commit e Rollback
        btnTransacao.addActionListener(e -> {
            String nome = JOptionPane.showInputDialog(this, "Nome do novo jogador:");
            if (nome == null) return;
            String apelido = JOptionPane.showInputDialog(this, "Apelido do novo jogador:");
            if (apelido == null) return;
            String ptsStr = JOptionPane.showInputDialog(this, "Pontuação inicial (digite -10 para testar ROLLBACK):");
            if (ptsStr == null) return;

            try {
                Jogador novo = new Jogador(null, nome, apelido);
                int pts = Integer.parseInt(ptsStr.trim());
                partidaDAO.cadastrarJogadorComPartidaTransacional(novo, pts);
                JOptionPane.showMessageDialog(this, "COMMIT realizado! Jogador e Partida gravados juntos.");
                atualizarTudo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Rollback / Erro", JOptionPane.WARNING_MESSAGE);
            }
        });

        painel.add(topo, BorderLayout.NORTH);
        painel.add(new JScrollPane(tblRanking), BorderLayout.CENTER);
        return painel;
    }

    // ==================== ATUALIZAÇÃO DAS TABELAS ====================
    private void atualizarTudo() {
        try {
            // 1. Atualiza Jogadores e ComboBox
            modelJogadores.setRowCount(0);
            cbJogadoresPartida.removeAllItems();
            cbJogadorQuiz.removeAllItems();
            List<Jogador> jogadores = jogadorDAO.listarTodos();
            for (Jogador j : jogadores) {
                modelJogadores.addRow(new Object[]{j.getId(), j.getNome(), j.getApelido()});
                cbJogadoresPartida.addItem(j);
                cbJogadorQuiz.addItem(j);
            }

            // 2. Atualiza Questões (mostrando Polimorfismo no calcularPontuacao!)
            modelQuestoes.setRowCount(0);
            List<Questao> questoes = questaoDAO.listarTodos();
            for (Questao q : questoes) {
                String tipo = (q instanceof QuestaoMultiplaEscolha) ? "Múltipla Escolha" : "V / F";
                modelQuestoes.addRow(new Object[]{
                    q.getId(), tipo, q.getEnunciado(), q.getPontosBase(), q.calcularPontuacao()
                });
            }

            // 3. Atualiza Ranking com JOIN
            modelRanking.setRowCount(0);
            List<Partida> ranking = partidaDAO.listarTodos();
            for (Partida p : ranking) {
                modelRanking.addRow(new Object[]{
                    p.getId(), p.getJogador().getApelido(), p.getJogador().getNome(), p.obterPontos()
                });
            }
        } catch (RegraQuizException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso de Conexão", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    // ==================== ABA 4: JOGAR QUIZ ====================
    private JPanel criarPainelJogar() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cbJogadorQuiz = new JComboBox<>();
        JButton btnIniciar = new JButton("Iniciar Nova Partida");
        lblStatusQuiz = new JLabel("Selecione um jogador e clique em Iniciar.");

        topo.add(new JLabel("Jogador:"));
        topo.add(cbJogadorQuiz);
        topo.add(btnIniciar);
        topo.add(lblStatusQuiz);

        txtAreaPergunta = new JTextArea(10, 50);
        txtAreaPergunta.setEditable(false);
        txtAreaPergunta.setLineWrap(true);
        txtAreaPergunta.setWrapStyleWord(true);
        txtAreaPergunta.setFont(new Font("SansSerif", Font.PLAIN, 16));

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtRespostaQuiz = new JTextField(15);
        btnResponderQuiz = new JButton("Responder");
        btnResponderQuiz.setEnabled(false);

        rodape.add(new JLabel("Sua resposta (A, B, C ou V, F):"));
        rodape.add(txtRespostaQuiz);
        rodape.add(btnResponderQuiz);

        btnIniciar.addActionListener(e -> {
            Jogador jog = (Jogador) cbJogadorQuiz.getSelectedItem();
            List<Questao> questoes = questaoDAO.listarTodos();

            if (jog == null) {
                JOptionPane.showMessageDialog(this, "Cadastre um jogador primeiro!");
                return;
            }
            if (questoes.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Cadastre pelo menos uma questão na Aba 2!");
                return;
            }

            partidaAtual = new Partida(null, jog);
            for (Questao q : questoes) {
                partidaAtual.adicionarQuestao(q);
            }
            indiceQuestaoAtual = 0;
            btnResponderQuiz.setEnabled(true);
            exibirQuestaoAtual();
        });

        btnResponderQuiz.addActionListener(e -> {
            if (partidaAtual == null) return;

            Questao q = partidaAtual.getQuestoes().get(indiceQuestaoAtual);
            String resp = txtRespostaQuiz.getText();

            if (q.verificarResposta(resp)) {
                int pts = q.calcularPontuacao(); // Polimorfismo!
                partidaAtual.registrarPontos(pts);
                JOptionPane.showMessageDialog(this, "Acertou! +" + pts + " pontos.");
            } else {
                JOptionPane.showMessageDialog(this, "Errou!");
            }

            txtRespostaQuiz.setText("");
            indiceQuestaoAtual++;

            if (indiceQuestaoAtual < partidaAtual.getQuestoes().size()) {
                exibirQuestaoAtual();
            } else {
                btnResponderQuiz.setEnabled(false);
                partidaDAO.inserir(partidaAtual);
                JOptionPane.showMessageDialog(this, "Fim de jogo!\n" + partidaAtual.gerarResumoAvaliacao() + "\nSalvo no Ranking!");
                txtAreaPergunta.setText("Partida finalizada! Confira o Ranking na Aba 3.");
                lblStatusQuiz.setText("Partida encerrada.");
                atualizarTudo();
            }
        });

        painel.add(topo, BorderLayout.NORTH);
        painel.add(new JScrollPane(txtAreaPergunta), BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private void exibirQuestaoAtual() {
        Questao q = partidaAtual.getQuestoes().get(indiceQuestaoAtual);
        lblStatusQuiz.setText("Questão " + (indiceQuestaoAtual + 1) + " de " + partidaAtual.getQuestoes().size()
                + " | Pontos atuais: " + partidaAtual.obterPontos());

        StringBuilder sb = new StringBuilder();
        sb.append(q.getEnunciado()).append("\n");
        sb.append("(Vale ").append(q.calcularPontuacao()).append(" pontos)\n\n");

        if (q instanceof QuestaoMultiplaEscolha me) {
            sb.append("A) ").append(me.getAlternativaA()).append("\n");
            sb.append("B) ").append(me.getAlternativaB()).append("\n");
            sb.append("C) ").append(me.getAlternativaC()).append("\n");
        } else {
            sb.append("Digite V (Verdadeiro) ou F (Falso)");
        }
        txtAreaPergunta.setText(sb.toString());
    }
}

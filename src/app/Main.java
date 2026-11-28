package app;

import javax.swing.SwingUtilities;
import view.TelaPrincipalQuiz;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TelaPrincipalQuiz tela = new TelaPrincipalQuiz();
            tela.setVisible(true);
        });
    }
}

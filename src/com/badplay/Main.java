package com.badplay;

import com.badplay.repository.BancoDeDados;
import com.badplay.ui.TelaLogin;
import com.badplay.ui.TemaUI;

import javax.swing.*;

/**
 * Ponto de entrada da aplicação desktop BadPlay (Java Swing + POO, sem API REST).
 */
public class Main {
    public static void main(String[] args) {
        // Garante inicialização da base local (e carga dos dados de demonstração na 1ª execução)
        BancoDeDados.getInstance();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            TemaUI.aplicarTemaGlobal();
            new TelaLogin().setVisible(true);
        });
    }
}

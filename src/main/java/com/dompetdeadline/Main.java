package com.dompetdeadline;

import com.dompetdeadline.repository.DatabaseHelper;
import com.dompetdeadline.view.MainFrame;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.util.prefs.Preferences;

public class Main {
    public static void main(String[] args) {
        DatabaseHelper.initDatabase();

        boolean darkTheme = Preferences.userNodeForPackage(MainFrame.class).getBoolean("darkTheme", false);
        if (darkTheme) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
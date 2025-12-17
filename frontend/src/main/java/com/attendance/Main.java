package com.attendance;

import com.attendance.ui.MainFrame;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import org.opencv.core.Core;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Setup FlatLaf Theme
        try {
            FlatMacLightLaf.setup();
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf");
        }

        // Load OpenCV Native Library
        try {
            nu.pattern.OpenCV.loadLocally(); // Using OpenPnP loader
        } catch (UnsatisfiedLinkError | Exception e) {
            System.err.println("Failed to load OpenCV native library. Trying standard load.");
            try {
                System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
            } catch (UnsatisfiedLinkError ex) {
                System.err.println("CRITICAL: Could not load OpenCV. Camera features will fail.");
                ex.printStackTrace();
            }
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new MainFrame().setVisible(true);
        });
    }
}

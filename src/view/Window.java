package view;

import javax.swing.*;
import java.awt.*;

public class Window extends JFrame {

    private final Canvas canvas;
    private final Toolbar toolbar;

    public Window(int width, int heigth) {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("PGRF1 2024/2025");
        setLayout(new BorderLayout()); // Použijeme BorderLayout pro přidání nástrojové lišty

        canvas = new Canvas(width, heigth);
        toolbar = new Toolbar();
        
        // Přidání komponent do okna
        add(toolbar.getPanel(), BorderLayout.NORTH); // Toolbar nahoru
        add(canvas, BorderLayout.CENTER);            // Plátno doprostřed
        
        pack();
        setVisible(true);

        canvas.setFocusable(true);
        canvas.grabFocus();
    }

    public Canvas getPanel() {
        return canvas;
    }
    
    public Toolbar getToolbar() {
        return toolbar;
    }
}

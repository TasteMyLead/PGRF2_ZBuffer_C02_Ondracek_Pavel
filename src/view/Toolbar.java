package view;

import javax.swing.*;
import java.awt.*;

public class Toolbar {
    private final JPanel panel;
    private final JButton btnReset;
    private final JComboBox<String> projectionCombo;
    private final JComboBox<String> viewCombo;
    private final JComboBox<String> editingCombo;
    private final JComboBox<String> renderModeCombo;
    private final JComboBox<String> objectCombo;
    private final JComboBox<String> lightColorCombo;


    public Toolbar() {
        panel = new JPanel();
        // Zmenšení mezer mezi komponentami v toolbaru, aby se tam vše vešlo
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        
        // Zmenšení fontu pro všechny komponenty v toolbaru, aby nezabíraly tolik místa
        Font smallFont = new Font("SansSerif", Font.PLAIN, 11);

        btnReset = new JButton("Reset");
        btnReset.setFont(smallFont);
        panel.add(btnReset);

        String[] views = {"3rd P", "1st P"};
        viewCombo = new JComboBox<>(views);
        viewCombo.setFont(smallFont);
        JLabel viewLabel = new JLabel("View:");
        viewLabel.setFont(smallFont);
        panel.add(viewLabel);
        panel.add(viewCombo);

        String[] projections = {"Persp.", "Ortho."};
        projectionCombo = new JComboBox<>(projections);
        projectionCombo.setFont(smallFont);
        JLabel projLabel = new JLabel("Proj.:");
        projLabel.setFont(smallFont);
        panel.add(projLabel);
        panel.add(projectionCombo);

        String[] renderModes = {"Wireframe", "Solid", "Interpolated"};
        renderModeCombo = new JComboBox<>(renderModes);
        renderModeCombo.setFont(smallFont);
        JLabel renderLabel = new JLabel("Render:");
        renderLabel.setFont(smallFont);
        panel.add(renderLabel);
        panel.add(renderModeCombo);
        
        String[] objects = {"Cube", "Pyramid", "Sphere", "Cone", "Light"};
        objectCombo = new JComboBox<>(objects);
        objectCombo.setFont(smallFont);
        JLabel objLabel = new JLabel("Obj:");
        objLabel.setFont(smallFont);
        panel.add(objLabel);
        panel.add(objectCombo);

        String[] editingMods = {"Transl.", "Rot.", "Scale"};
        editingCombo = new JComboBox<>(editingMods);
        editingCombo.setFont(smallFont);
        JLabel editLabel = new JLabel("Edit:");
        editLabel.setFont(smallFont);
        panel.add(editLabel);
        panel.add(editingCombo);
        
        String[] lightColors = {"Yellow", "White", "Red", "Blue", "Green"};
        lightColorCombo = new JComboBox<>(lightColors);
        lightColorCombo.setFont(smallFont);
        JLabel colorLabel = new JLabel("L.Color:");
        colorLabel.setFont(smallFont);
        panel.add(colorLabel);
        panel.add(lightColorCombo);
    }

    public JPanel getPanel() {
        return panel;
    }

    public JButton getBtnReset() {
        return btnReset;
    }

    public JComboBox<String> getProjectionCombo() {
        return projectionCombo;
    }

    public JComboBox<String> getViewCombo() {
        return viewCombo;
    }

    public JComboBox<String> getEditingCombo() {
        return editingCombo;
    }

    public JComboBox<String> getRenderModeCombo() {
        return renderModeCombo;
    }
    
    public JComboBox<String> getObjectCombo() {
        return objectCombo;
    }

    public JComboBox<String> getLightColorCombo() {
        return lightColorCombo;
    }
}

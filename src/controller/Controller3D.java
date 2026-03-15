package controller;

import raster.ZBuffer;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerDDA;
import rasterize.TriangleRasterizer;
import renderer.RendererSolid;
import solid.Cube;
import solid.Pyramid;
import solid.Sphere;
import solid.Cone;
import solid.Light;
import solid.Solid;
import transforms.*;
import view.Canvas;
import view.Toolbar;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Controller3D {

    private final Canvas canvas;
    private final Toolbar toolbar;
    private final ZBuffer zBuffer;

    //Rendering and rasterizing
    private final RendererSolid renderer;
    private final TriangleRasterizer triangleRasterizer;

    //Solids
    private final List<Solid> solids = new ArrayList<>();
    // Ukládáme si, jaká tělesa kromě světla lze vybírat (tzv. geometrii)
    private final List<Solid> selectableSolids = new ArrayList<>();

    //Editing
    private Solid selectedSolid;
    private Solid lightSolid; // Odstraněn modifikátor final kvůli přepisování barvy
    private Col currentLightColor = new Col(1.0, 1.0, 0.0); // Výchozí žlutá barva difúzní složky

    private enum EditMode {
        TRANSLATION, ROTATION, SCALING
    }
    private EditMode currentEditMode = EditMode.TRANSLATION;


    //Camera
    private Camera camera;
    private final double mouseSensitivity = -0.005;
    private final double moveSpeed = -0.05;

    Point2D lastPosition;
    Point2D endPoint;
    boolean wPressed, aPressed, sPressed, dPressed, qPressed, ePressed;


    //Projection
    private Mat4 currentProjection;
    private final Mat4PerspRH perspRHProjection;
    private final Mat4OrthoRH orthoProjection;


    public Controller3D(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;
        this.zBuffer = new ZBuffer(canvas.getRaster());

        // Pro hrany (drátěný model a osy) musíme použít náš vlastní LineRasterizer (např. DDA), 
        // který umí pracovat s Z-Bufferem. 
        LineRasterizer lineRasterizer = new LineRasterizerDDA(zBuffer);
        triangleRasterizer = new TriangleRasterizer(zBuffer, lineRasterizer);

        // Nastavíme výchozí mód
        triangleRasterizer.setRenderMode(TriangleRasterizer.RenderMode.INTERPOLATED);
        toolbar.getRenderModeCombo().setSelectedIndex(2);

        // Přidáme tělesa
        Solid cube = new Cube(0, 0, 0, 2.0);
        Solid pyramid = new Pyramid(3, 0, 0, 2.0);
        Solid sphere = new Sphere(-3, 0, 0, 1.0, 30, 30);
        Solid cone = new Cone(0, 0, -6, 1.5, 2.5, 12);
        // Přidání do seznamu těles, která lze přepínat klávesou O
        selectableSolids.add(cube);
        selectableSolids.add(pyramid);
        selectableSolids.add(sphere);
        selectableSolids.add(cone);
        
        solids.addAll(selectableSolids);
        
        // Inicializace světla jako žluté koule na dané pozici
        lightSolid = new Light(0, 5, 5, 0.5, currentLightColor);
        
        solids.add(lightSolid);

        // A kameru necháme koukat přímo na ni z určité vzdálenosti
        camera = new Camera(
                new Vec3D(0, 0, 0),    // Kamera krouží okolo tohoto bodu (počátek, kde je krychle)
                Math.toRadians(90),    // Azimut: 90 stupňů (kamera stojí na ose Y a kouká na počátek, nebo dle implementace)
                Math.toRadians(-15),   // Zenith: lehký nadhled (-15 st)
                8.0,                   // Kamera je vzdálena 8 jednotek od středu
                false                  // Režim 3. osoby (krouží kolem středu)
        );


        perspRHProjection = new Mat4PerspRH(
                Math.PI / 3,   // FOV
                canvas.getHeight() / (double) canvas.getWidth(),  // aspect ratio
                0.1,
                100
        );

        // U ortogonální projekce jsou hodnoty W a H velikostí sledovaného kvádru v prostorových jednotkách.
        // Tím, že se předávala velikost plátna (např. 800x600), byly objekty o velikosti 2.0 extrémně zmenšeny
        // na poměr 2 ku 800. Nastavíme tedy rozumnou šířku/výšku například 10x10, s ohledem na aspect ratio.
        double orthoWidth = 15.0;
        double orthoHeight = orthoWidth * ((double) canvas.getHeight() / canvas.getWidth());
        orthoProjection = new Mat4OrthoRH(orthoWidth, orthoHeight, 0.1, 100);

        currentProjection = perspRHProjection;

        renderer = new RendererSolid(lineRasterizer, triangleRasterizer, canvas, camera, currentProjection);


        selectedSolid = selectableSolids.getFirst(); // Výchozí vybrané těleso je první z běžných těles

        initListeners();

        drawScene();
    }

    private void drawScene() {
        zBuffer.clear();

        // Aktualizace pozice světla v rendereru (výpočet ve světových souřadnicích)
        // Objekt světla se generuje na souřadnicích (0, 5, 5), takže jeho lokální počátek
        // (střed) pro osvětlovací model musí odpovídat tomuto bodu.
        Point3D lightPosObj = new Point3D(0, 5, 5); 
        Point3D lightPosWorld = lightPosObj.mul(lightSolid.getModel());
        
        // Předáme to rendereru v korektním prostoru, bez ohledu na kameru
        renderer.setLight(lightPosWorld.ignoreW(), currentLightColor, new Col(0.2, 0.2, 0.2));

        for (Solid solid : solids) {
            // Světlo samotné nechceme stínovat, aby svítilo plnou barvou
            renderer.setLightEnabled(!(solid instanceof Light));
            renderer.render(solid);
        }

        zBuffer.setPixelWithZTest(50,50,0.5, new Col(0x00ff00)); //Z 0.5
        zBuffer.setPixelWithZTest(50,50,0.1, new Col(0xff0000)); //Z 0.1

        canvas.repaint();
    }


    private void mouseRotateCamera(Point2D currentPosition){
        if(lastPosition != null){
            double deltaX = currentPosition.getX() - lastPosition.getX();
            double deltaY = currentPosition.getY() - lastPosition.getY();
            //horizontální rotace
            if(camera.getFirstPerson()){
                camera = camera.addAzimuth(-deltaX * mouseSensitivity);
            }
            else camera = camera.addAzimuth(deltaX * mouseSensitivity);


            //vertikální rotace
            camera = camera.addZenith(-deltaY * mouseSensitivity);
            renderer.setCamera(camera);
        }

        lastPosition = currentPosition;
    }

    public void updateCameraPosition() {
        if (camera.getFirstPerson()){

            if (wPressed) camera = camera.down(moveSpeed);
            if (aPressed) camera = camera.right(moveSpeed);
            if (sPressed) camera = camera.up(moveSpeed);
            if (dPressed) camera = camera.left(moveSpeed);
            if (qPressed) camera = camera.forward(moveSpeed);
            if (ePressed) camera = camera.backward(moveSpeed);
        }
        else {
            if (wPressed) camera = camera.up(-moveSpeed);
            if (aPressed) camera = camera.left(-moveSpeed);
            if (sPressed) camera = camera.down(-moveSpeed);
            if (dPressed) camera = camera.right(-moveSpeed);
            if (qPressed) camera = camera.forward(-moveSpeed);
            if (ePressed) camera = camera.backward(-moveSpeed);
        }
        renderer.setCamera(camera);
        drawScene();

    }

    private void changeSize(double bySize){
        if (selectedSolid != null) {
            Mat4 scale = new Mat4Scale(bySize, bySize, bySize);
            selectedSolid.setModel(selectedSolid.getModel().mul(scale));
            drawScene();
        }
    }
    
    private void changeRotation(double angleX, double angleY, double angleZ){
        if (selectedSolid != null) {
            Mat4 rot = new Mat4RotXYZ(angleX, angleY, angleZ);
            selectedSolid.setModel(selectedSolid.getModel().mul(rot));
            drawScene();
        }
    }
    
    private void changePosition(double dx, double dy, double dz) {
        if (selectedSolid != null) {
            Mat4 trans = new Mat4Transl(dx, dy, dz);
            selectedSolid.setModel(selectedSolid.getModel().mul(trans));
            drawScene();
        }
    }

    private void handleObjectEditing(KeyEvent e) {
        if (selectedSolid == null) return;

        switch (currentEditMode) {
            case TRANSLATION:
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_M -> changePosition(-0.5, 0, 0); // Osa X-
                    case KeyEvent.VK_N -> changePosition(0.5, 0, 0);  // Osa X+
                    case KeyEvent.VK_B -> changePosition(0, -0.5, 0); // Osa Y-
                    case KeyEvent.VK_V -> changePosition(0, 0.5, 0);  // Osa Y+
                    case KeyEvent.VK_C -> changePosition(0, 0, -0.5); // Osa Z-
                    case KeyEvent.VK_X -> changePosition(0, 0, 0.5);  // Osa Z+
                }
                break;
            case ROTATION:
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_M -> changeRotation(-0.1, 0, 0); // Kolem X-
                    case KeyEvent.VK_N -> changeRotation(0.1, 0, 0);  // Kolem X+
                    case KeyEvent.VK_B -> changeRotation(0, -0.1, 0); // Kolem Y-
                    case KeyEvent.VK_V -> changeRotation(0, 0.1, 0);  // Kolem Y+
                    case KeyEvent.VK_C -> changeRotation(0, 0, -0.1); // Kolem Z-
                    case KeyEvent.VK_X -> changeRotation(0, 0, 0.1);  // Kolem Z+
                }
                break;
            case SCALING:
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_M, KeyEvent.VK_B, KeyEvent.VK_C -> changeSize(0.9); // Zmenšení
                    case KeyEvent.VK_N, KeyEvent.VK_V, KeyEvent.VK_X -> changeSize(1.1); // Zvětšení
                }
                break;
        }
    }
    
    
    private void initListeners() {

        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isMiddleMouseButton(e)) {
                    lastPosition = new Point2D(e.getX(), e.getY());
                }
            }
        });

        canvas.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int x = e.getX();
                int y = e.getY();

                endPoint = new Point2D(x,y);

                if (SwingUtilities.isMiddleMouseButton(e)){
                    mouseRotateCamera(endPoint);
                    drawScene();
                }
            }
        });

        // Nástrojová lišta
        toolbar.getBtnReset().addActionListener(e -> {
            camera = new Camera(
                new Vec3D(0, 0, 0),
                Math.toRadians(90), 
                Math.toRadians(-15),
                8.0, 
                false
            );
            renderer.setCamera(camera);
            
            // Resetování transformací u všech objektů
            for (Solid solid : solids) {
                solid.setModel(new Mat4Identity());
            }

            toolbar.getViewCombo().setSelectedIndex(0); // Third Person
            
            drawScene();
            
            // Focus musí zůstat na canvasu kvůli klávesnici
            canvas.grabFocus();
        });
        
        toolbar.getProjectionCombo().addActionListener(e -> {
            int selectedIndex = toolbar.getProjectionCombo().getSelectedIndex();
            if (selectedIndex == 0) { // Perspective
                currentProjection = perspRHProjection;
            } else { // Orthogonal
                currentProjection = orthoProjection;
            }
            renderer.setProjection(currentProjection);
            drawScene();
            canvas.grabFocus();
        });

        toolbar.getViewCombo().addActionListener(e -> {
            int selectedIndex = toolbar.getViewCombo().getSelectedIndex();
            boolean firstPerson = (selectedIndex == 1);
            camera = camera.withFirstPerson(firstPerson);
            renderer.setCamera(camera);
            drawScene();
            canvas.grabFocus();
        });

        toolbar.getEditingCombo().addActionListener(e -> {
            int selectedIndex = toolbar.getEditingCombo().getSelectedIndex();
            switch (selectedIndex) {
                case 0 -> currentEditMode = EditMode.TRANSLATION;
                case 1 -> currentEditMode = EditMode.ROTATION;
                case 2 -> currentEditMode = EditMode.SCALING;
            }
            canvas.grabFocus();
        });

        toolbar.getRenderModeCombo().addActionListener(e -> {
            int selectedIndex = toolbar.getRenderModeCombo().getSelectedIndex();
            switch (selectedIndex) {
                case 0 -> triangleRasterizer.setRenderMode(TriangleRasterizer.RenderMode.WIREFRAME);
                case 1 -> triangleRasterizer.setRenderMode(TriangleRasterizer.RenderMode.SOLID_COLOR);
                case 2 -> triangleRasterizer.setRenderMode(TriangleRasterizer.RenderMode.INTERPOLATED);
            }
            drawScene();
            canvas.grabFocus();
        });
        
        toolbar.getObjectCombo().addActionListener(e -> {
            int selectedIndex = toolbar.getObjectCombo().getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < selectableSolids.size()) {
                selectedSolid = selectableSolids.get(selectedIndex);
            } else if (selectedIndex == 4) { // Poslední položka je Light
                selectedSolid = lightSolid;
                currentEditMode = EditMode.TRANSLATION;
                toolbar.getEditingCombo().setSelectedIndex(0);
            }
            canvas.grabFocus();
        });
        
        toolbar.getLightColorCombo().addActionListener(e -> {
            int selectedIndex = toolbar.getLightColorCombo().getSelectedIndex();
            switch (selectedIndex) {
                case 0 -> currentLightColor = new Col(1.0, 1.0, 0.0); // Žlutá
                case 1 -> currentLightColor = new Col(1.0, 1.0, 1.0); // Bílá
                case 2 -> currentLightColor = new Col(1.0, 0.0, 0.0); // Červená
                case 3 -> currentLightColor = new Col(0.0, 0.0, 1.0); // Modrá
                case 4 -> currentLightColor = new Col(0.0, 1.0, 0.0); // Zelená
            }
            
            // Pro zachování vizuální barvy koule jí musíme vytvořit znovu, protože vrcholy u Sphere mají barvu napevno.
            // Starou odstraníme
            solids.remove(lightSolid);
            
            // Vytvoříme novou kuličku se stejnými vlastnostmi, ale jinou barvou
            Mat4 currentModel = lightSolid.getModel();
            lightSolid = new Light(0, 5, 5, 0.5, currentLightColor);
            lightSolid.setModel(currentModel);
            
            // Přidáme ji zpět
            solids.add(lightSolid);
            
            // Pokud zrovna upravujeme světlo přes klávesy, musíme přehodit referenci
            if (toolbar.getObjectCombo().getSelectedIndex() == 4) {
                selectedSolid = lightSolid;
            }
            
            drawScene();
            canvas.grabFocus();
        });

        //Controls
        //WASD - posun nahoru dolů doprava doleva
        //QE - posun dopředu dozadu

        //P - Přepínání mezi ortho and persp Projection
        //T - přepínámí mezi First/Third person pohledu
        //I - Přepínání mezi režimy renderování

        //O - Výběr tělesa
        //L - Přímo vybere světlo (Těleso)
        //Translace
        //M / N: Pohyb na ose X
        //B / V: pohyb na ose Y
        //C / X: pohyb na ose Z


        //Rotace
        //M / N: rotace na ose X
        //B / V: rotace na ose Y
        //C / X: rotace na ose Z

        //Zvětšování/zmenšování
        //M, B, C: zmenší objekt na 90%
        //N, V, X: zvětší objekt na 110%

        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e){
                switch (e.getKeyCode()) {


                    //Pohyb kamery
                    case KeyEvent.VK_W ->{
                        wPressed = true;
                        updateCameraPosition();
                    }
                    case KeyEvent.VK_A -> {
                        aPressed = true;
                        updateCameraPosition();
                    }
                    case KeyEvent.VK_S -> {
                        sPressed = true;
                        updateCameraPosition();
                    }
                    case KeyEvent.VK_D -> {
                        dPressed = true;
                        updateCameraPosition();
                    }
                    case KeyEvent.VK_Q -> {
                        qPressed = true;
                        updateCameraPosition();
                    }
                    case KeyEvent.VK_E -> {
                        ePressed = true;
                        updateCameraPosition();
                    }

                    case KeyEvent.VK_P -> {

                        if (currentProjection.equals(perspRHProjection)) {
                            currentProjection = orthoProjection;
                            toolbar.getProjectionCombo().setSelectedIndex(1);
                        } else {
                            currentProjection = perspRHProjection;
                            toolbar.getProjectionCombo().setSelectedIndex(0);
                        }
                        renderer.setProjection(currentProjection);
                        drawScene();
                    }

                    // Tlačítko T pro rychlé přepnutí First/Third person pohledu
                    case KeyEvent.VK_T -> {
                        boolean isFirst = camera.getFirstPerson();
                        camera = camera.withFirstPerson(!isFirst);
                        toolbar.getViewCombo().setSelectedIndex(!isFirst ? 1 : 0);
                        renderer.setCamera(camera);
                        drawScene();
                    }
                    
                    // Klávesa I pro cyklování mezi režimy renderování
                    case KeyEvent.VK_I -> {
                        int currentIndex = toolbar.getRenderModeCombo().getSelectedIndex();
                        int nextIndex = (currentIndex + 1) % 3; // Cyklicky přepíná: 0 -> 1 -> 2 -> 0...
                        toolbar.getRenderModeCombo().setSelectedIndex(nextIndex);
                    }
                    
                    // Přepínání normálních těles pro editaci (klávesa O)
                    case KeyEvent.VK_O -> {
                        if (selectableSolids.isEmpty()) break;
                        
                        // Zjistíme, jestli máme vybrané běžné těleso. Pokud bylo vybrané světlo (Light), 
                        // vrátíme výběr na první prvek seznamu geometrie
                        int currentIndex = selectableSolids.indexOf(selectedSolid);
                        
                        if (currentIndex == -1) {
                            selectedSolid = selectableSolids.getFirst();
                            toolbar.getObjectCombo().setSelectedIndex(0);
                        } else {
                            int nextIndex = (currentIndex + 1) % selectableSolids.size();
                            selectedSolid = selectableSolids.get(nextIndex);
                            toolbar.getObjectCombo().setSelectedIndex(nextIndex);
                        }
                        
                        System.out.println("Vybráno těleso: " + selectedSolid.getClass().getSimpleName());
                    }
                    
                    // Výběr světla (klávesa L)
                    case KeyEvent.VK_L -> {
                        selectedSolid = lightSolid;
                        // Automaticky přepneme nástroj na translaci, protože světlo většinou posouváme
                        currentEditMode = EditMode.TRANSLATION;
                        toolbar.getEditingCombo().setSelectedIndex(0);
                        toolbar.getObjectCombo().setSelectedIndex(4); // Index 4 je Light v ComboBoxu
                        
                        System.out.println("Vybrán zdroj světla (Light).");
                    }
                }

                // Zavoláme metodu pro editaci vybraného tělesa
                handleObjectEditing(e);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W -> wPressed = false;
                    case KeyEvent.VK_A -> aPressed = false;
                    case KeyEvent.VK_S -> sPressed = false;
                    case KeyEvent.VK_D -> dPressed = false;
                    case KeyEvent.VK_Q -> qPressed = false;
                    case KeyEvent.VK_E -> ePressed = false;
                }
            }
        });

    }
}
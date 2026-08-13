package menu.xd;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Main Image Frame containing the Lienzo canvas and top menus.
 */
public class Imagen extends JFrame {

    private Lienzo canvas;
    private JFileChooser fileChooser;
    private JPanel mainPanel;

    public Imagen() {
        initComponents();
        
        fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("PNG Images (*.png)", "png", "jpg", "jpeg"));

        // Setup the Canvas inside mainPanel
        canvas = new Lienzo();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(canvas, BorderLayout.CENTER);
        
        setPreferredSize(new Dimension(700, 550));
        pack();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        mainPanel = new JPanel();
        javax.swing.JMenuBar menuBar = new javax.swing.JMenuBar();
        
        javax.swing.JMenu imageMenu = new javax.swing.JMenu("Image");
        javax.swing.JMenuItem openImageMenuItem = new javax.swing.JMenuItem("Open Image");
        openImageMenuItem.addActionListener(evt -> openImageActionPerformed());
        imageMenu.add(openImageMenuItem);
        menuBar.add(imageMenu);

        javax.swing.JMenu shapeMenu = new javax.swing.JMenu("Shapes");
        javax.swing.JMenuItem circleMenuItem = new javax.swing.JMenuItem("Circle");
        circleMenuItem.addActionListener(evt -> canvas.setForma(Lienzo.Forma.CIRCULO));
        shapeMenu.add(circleMenuItem);

        javax.swing.JMenuItem squareMenuItem = new javax.swing.JMenuItem("Square");
        squareMenuItem.addActionListener(evt -> canvas.setForma(Lienzo.Forma.CUADRADO));
        shapeMenu.add(squareMenuItem);

        javax.swing.JMenuItem lineMenuItem = new javax.swing.JMenuItem("Line");
        lineMenuItem.addActionListener(evt -> canvas.setForma(Lienzo.Forma.LINEA));
        shapeMenu.add(lineMenuItem);
        menuBar.add(shapeMenu);

        javax.swing.JMenu editMenu = new javax.swing.JMenu("Edit");
        javax.swing.JMenuItem undoMenuItem = new javax.swing.JMenuItem("Undo");
        undoMenuItem.addActionListener(evt -> canvas.deshacer());
        editMenu.add(undoMenuItem);
        menuBar.add(editMenu);

        javax.swing.JMenu saveMenu = new javax.swing.JMenu("Save");
        javax.swing.JMenuItem saveAsMenuItem = new javax.swing.JMenuItem("Save As...");
        saveAsMenuItem.addActionListener(evt -> saveAsActionPerformed());
        saveMenu.add(saveAsMenuItem);
        menuBar.add(saveMenu);

        javax.swing.JMenu exitMenu = new javax.swing.JMenu("Exit");
        javax.swing.JMenuItem exitMenuItem = new javax.swing.JMenuItem("Close Window");
        // DISPOSE_ON_CLOSE closes only this window without killing Menu.java
        exitMenuItem.addActionListener(evt -> this.dispose());
        exitMenu.add(exitMenuItem);
        menuBar.add(exitMenu);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Image Editor");
        setJMenuBar(menuBar);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(mainPanel, BorderLayout.CENTER);
    }

    private void openImageActionPerformed() {
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                BufferedImage loadedImg = ImageIO.read(selectedFile);
                if (loadedImg != null) {
                    canvas.cargarImagen(loadedImg);
                } else {
                    JOptionPane.showMessageDialog(this, "Unsupported format", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private void saveAsActionPerformed() {
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File targetFile = fileChooser.getSelectedFile();
            if (!targetFile.getName().toLowerCase().endsWith(".png")) {
                targetFile = new File(targetFile.getAbsolutePath() + ".png");
            }
            try {
                ImageIO.write(canvas.getImagen(), "png", targetFile);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Imagen().setVisible(true));
    }
}

/**
 * Custom JPanel class handling drawing actions and mouse listener events.
 */
class Lienzo extends JPanel {

    public enum Forma { NINGUNA, CIRCULO, CUADRADO, LINEA }

    private BufferedImage image;
    private Graphics2D g2d;
    private Point curPoint = null;
    private final Deque<BufferedImage> history = new ArrayDeque<>();
    private Forma formaActual = Forma.NINGUNA;

    public Lienzo() {
        setPreferredSize(new Dimension(640, 480));
        setBackground(Color.WHITE);
        initCanvas();

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                curPoint = e.getPoint();
                if (g2d != null) {
                    saveStateToHistory();
                    int x = curPoint.x;
                    int y = curPoint.y;
                    int size = 80;

                    switch (formaActual) {
                        case CIRCULO -> {
                            g2d.setColor(Color.RED);
                            g2d.fillOval(x - size / 2, y - size / 2, size, size);
                        }
                        case CUADRADO -> {
                            g2d.setColor(Color.BLUE);
                            g2d.fillRect(x - size / 2, y - size / 2, size, size);
                        }
                        case LINEA -> {
                            g2d.setColor(Color.GREEN);
                            g2d.drawLine(x, y, x + size, y);
                        }
                        default -> {}
                    }
                    repaint();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (g2d != null && curPoint != null) {
                    g2d.setColor(Color.BLACK);
                    g2d.drawLine(curPoint.x, curPoint.y, e.getX(), e.getY());
                    curPoint = e.getPoint();
                    repaint();
                }
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    public void setForma(Forma forma) {
        this.formaActual = forma;
    }

    public void deshacer() {
        if (!history.isEmpty()) {
            image = history.pop();
            g2d = image.createGraphics();
            g2d.setStroke(new BasicStroke(2));
            repaint();
        }
    }

    private void saveStateToHistory() {
        BufferedImage copy = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
        Graphics2D gCopy = copy.createGraphics();
        gCopy.drawImage(image, 0, 0, null);
        gCopy.dispose();
        history.push(copy);
    }

    private void initCanvas() {
        image = new BufferedImage(640, 480, BufferedImage.TYPE_INT_RGB);
        g2d = image.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, 640, 480);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
    }

    public void cargarImagen(BufferedImage newImage) {
        saveStateToHistory();
        this.image = newImage;
        this.g2d = image.createGraphics();
        this.g2d.setStroke(new BasicStroke(2));
        repaint();
    }

    public BufferedImage getImagen() {
        return image;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image != null) {
            g.drawImage(image, 0, 0, null);
        }
    }
}
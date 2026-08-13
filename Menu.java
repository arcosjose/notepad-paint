package menu.xd;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Main application frame that provides options for text file editing
 * and opening the image drawing window.
 */
public class Menu extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(Menu.class.getName());

    private JFileChooser fileChooser;
    private javax.swing.JTextArea textArea;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenu textMenu;
    private javax.swing.JMenuItem openTextMenuItem;
    private javax.swing.JMenu imageMenu;
    private javax.swing.JMenuItem openImageEditorMenuItem;
    private javax.swing.JMenu saveMenu;
    private javax.swing.JMenuItem saveAsMenuItem;
    private javax.swing.JMenu exitMenu;
    private javax.swing.JMenuItem exitMenuItem;

    /**
     * Initializes the Menu UI and sets up file choosers.
     */
    public Menu() {
        initComponents();
        fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        setLocationRelativeTo(null);
    }

    /**
     * Initializes Swing GUI components and layout.
     */
    @SuppressWarnings("unchecked")
    private void initComponents() {
        mainPanel = new javax.swing.JPanel();
        scrollPane = new javax.swing.JScrollPane();
        textArea = new javax.swing.JTextArea();
        menuBar = new javax.swing.JMenuBar();
        
        textMenu = new javax.swing.JMenu();
        openTextMenuItem = new javax.swing.JMenuItem();
        imageMenu = new javax.swing.JMenu();
        openImageEditorMenuItem = new javax.swing.JMenuItem();
        saveMenu = new javax.swing.JMenu();
        saveAsMenuItem = new javax.swing.JMenuItem();
        exitMenu = new javax.swing.JMenu();
        exitMenuItem = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Main Menu");

        mainPanel.setBackground(new java.awt.Color(51, 51, 255));

        textArea.setColumns(20);
        textArea.setFont(new java.awt.Font("Times New Roman", java.awt.Font.PLAIN, 12));
        textArea.setRows(5);
        scrollPane.setViewportView(textArea);

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 770, Short.MAX_VALUE)
                .addContainerGap())
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 552, Short.MAX_VALUE)
                .addContainerGap())
        );

        // Build Text File Menu
        textMenu.setText("Text File");
        openTextMenuItem.setText("Open Text File");
        openTextMenuItem.addActionListener(evt -> openTextFileActionPerformed());
        textMenu.add(openTextMenuItem);
        menuBar.add(textMenu);

        // Build Image Menu
        imageMenu.setText("Images");
        openImageEditorMenuItem.setText("Work with Images");
        openImageEditorMenuItem.addActionListener(evt -> openImageEditorActionPerformed());
        imageMenu.add(openImageEditorMenuItem);
        menuBar.add(imageMenu);

        // Build Save Menu
        saveMenu.setText("Save");
        saveAsMenuItem.setText("Save As...");
        saveAsMenuItem.addActionListener(evt -> saveAsActionPerformed());
        saveMenu.add(saveAsMenuItem);
        menuBar.add(saveMenu);

        // Build Exit Menu
        exitMenu.setText("Exit");
        exitMenuItem.setText("Close All");
        exitMenuItem.addActionListener(evt -> exitActionPerformed());
        exitMenu.add(exitMenuItem);
        menuBar.add(exitMenu);

        setJMenuBar(menuBar);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }

    /**
     * Handles opening a plain text file (.txt) and loading its content into the text area.
     */
    private void openTextFileActionPerformed() {
        int selection = fileChooser.showOpenDialog(this);

        if (selection == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            if (!selectedFile.getName().toLowerCase().endsWith(".txt")) {
                JOptionPane.showMessageDialog(this, 
                    "Only plain text files (.txt) are allowed.", 
                    "Invalid File", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            textArea.setText("");

            try (BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    textArea.append(line + System.lineSeparator());
                }
            } catch (IOException ex) {
                LOGGER.log(Level.SEVERE, "Error reading text file", ex);
                JOptionPane.showMessageDialog(this, 
                    "Error reading file.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Handles saving the current text area contents into a file.
     */
    private void saveAsActionPerformed() {
        int selection = fileChooser.showSaveDialog(this);
        if (selection == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try (PrintWriter writer = new PrintWriter(selectedFile)) {
                writer.print(textArea.getText());
            } catch (IOException ex) {
                LOGGER.log(Level.SEVERE, "Error saving text file", ex);
                JOptionPane.showMessageDialog(this, 
                    "Error saving file.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Opens the standalone Image editor frame.
     */
    private void openImageEditorActionPerformed() {
        Imagen imageFrame = new Imagen();
        imageFrame.setVisible(true);
    }

    /**
     * Closes the application.
     */
    private void exitActionPerformed() {
        System.exit(0);
    }

    /**
     * Application entry point.
     * @param args Command-line arguments.
     */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new Menu().setVisible(true));
    }
}

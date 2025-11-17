import javax.swing.*; 
import java.awt.*; 
import java.awt.event.ActionEvent; 
import java.awt.event.ActionListener; 
import java.io.BufferedWriter; 
import java.io.FileWriter; 
import java.io.IOException; 
import java.nio.file.Files; 
import java.nio.file.Paths; 
import java.nio.file.Path; 
import java.util.Collections; 
import java.util.List; 
import java.util.ArrayList; 
import java.util.Timer; 
import java.util.TimerTask; 

public class CompleteSudokuGame { 

    private static JTextField[][] champsTexte; 
    private static int[][] sudokuOriginal; 
    private static int[][] sudokuCache; 
    private static JLabel timerLabel; 
    private static long startTime; 

    public static void main(String[] args) { 
        SwingUtilities.invokeLater(() -> { 
            creerEtAfficherGUIInitial(); 
        }); 
    } 

    // Créer et afficher l'interface graphique initiale
    public static void creerEtAfficherGUIInitial() { 
        JFrame frame = new JFrame("Configuration Initiale"); 
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        frame.setSize(400, 400); 

        JPanel panel = new JPanel(new GridLayout(5, 1)); 

        // Bouton pour générer et sauvegarder une grille de Sudoku
        JButton boutonGenerer = new JButton(" Générer et Sauvegarder une Grille"); 
        boutonGenerer.addActionListener(new ActionListener() { 
            @Override 
            public void actionPerformed(ActionEvent e) { 
                sudokuOriginal = genererSudoku(); 
                JFileChooser fileChooser = new JFileChooser(); 
                int returnValue = fileChooser.showSaveDialog(null); 
                if (returnValue == JFileChooser.APPROVE_OPTION) { 
                    Path filePath = fileChooser.getSelectedFile().toPath();
                    if (Files.exists(filePath)) {
                        JOptionPane.showMessageDialog(null, "Un dossier portant ce nom existe déjà, veuillez choisir un nom différent.");
                    } else {
                        try { 
                            sauvegarderGrille(sudokuOriginal, filePath.toString()); 
                            JOptionPane.showMessageDialog(null, "Grille sauvegardée avec succès."); 
                        } catch (IOException ex) { 
                            JOptionPane.showMessageDialog(null, "Erreur lors de la sauvegarde de la grille: " + ex.getMessage());
                        }
                    }
                }
            } 
        }); 

        // Bouton pour charger une grille de Sudoku et commencer à jouer
        JButton boutonCharger = new JButton("Charger et Jouer au Sudoku! "); 
        boutonCharger.addActionListener(new ActionListener() { 
            @Override 
            public void actionPerformed(ActionEvent e) { 
                JFileChooser fileChooser = new JFileChooser(); 
                int returnValue = fileChooser.showOpenDialog(null); 
                if (returnValue == JFileChooser.APPROVE_OPTION) { 
                    try { 
                        sudokuOriginal = chargerGrille(fileChooser.getSelectedFile().getPath()); 
                        sudokuCache = new int[9][9]; 
                        copierSudoku(sudokuOriginal, sudokuCache); 
                        afficherSelectionDifficulte(); 
                    } catch (IOException ex) { 
                        JOptionPane.showMessageDialog(null, "Erreur lors du chargement du fichier: " + ex.getMessage());
                    } catch (IllegalArgumentException ex) {
                        JOptionPane.showMessageDialog(null, "Fichier invalide: " + ex.getMessage());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, "Une erreur inattendue s'est produite: " + ex.getMessage());
                    }
                } 
            } 
        }); 

        // Bouton pour transposer une grille de Sudoku
        JButton boutonTransposer = new JButton(" Transposer une Grille"); 
        boutonTransposer.addActionListener(new ActionListener() { 
            @Override 
            public void actionPerformed(ActionEvent e) { 
                JFileChooser fileChooser = new JFileChooser(); 
                int returnValue = fileChooser.showOpenDialog(null); 
                if (returnValue == JFileChooser.APPROVE_OPTION) { 
                    try { 
                        int[][] grille = chargerGrille(fileChooser.getSelectedFile().getPath()); 
                        int[][] grilleTransposee = transposerGrille(grille); 
                        creerEtAfficherGUITransposee(grilleTransposee); 
                    } catch (IOException ex) { 
                        JOptionPane.showMessageDialog(null, "Erreur lors du chargement du fichier: " + ex.getMessage());
                    } catch (IllegalArgumentException ex) {
                        JOptionPane.showMessageDialog(null, "Fichier invalide: " + ex.getMessage());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, "Une erreur inattendue s'est produite: " + ex.getMessage());
                    }
                } 
            } 
        }); 

        // Bouton pour tester la comparaison des grilles originales et transposées
        JButton boutonTestComparaison = new JButton("Test 1 - Comparaison Symétrique");
        boutonTestComparaison.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                int returnValue = fileChooser.showOpenDialog(null);
                if (returnValue == JFileChooser.APPROVE_OPTION) {
                    try {
                        int[][] grille = chargerGrille(fileChooser.getSelectedFile().getPath());
                        int[][] grilleTransposee = transposerGrille(grille);
                        afficherTestComparaison(grille, grilleTransposee);
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(null, "Erreur lors du chargement du fichier: " + ex.getMessage());
                    } catch (IllegalArgumentException ex) {
                        JOptionPane.showMessageDialog(null, "Fichier invalide: " + ex.getMessage());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, "Une erreur inattendue s'est produite: " + ex.getMessage());
                    }
                }
            }
        });

        // Bouton pour tester les grilles asymétriques
        JButton boutonTestAsymetrique = new JButton("Test 2 – Comparaison Asymétrique");
        boutonTestAsymetrique.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                int returnValue = fileChooser.showOpenDialog(null);
                if (returnValue == JFileChooser.APPROVE_OPTION) {
                    try {
                        int[][] grille = chargerGrille(fileChooser.getSelectedFile().getPath());
                        int[][] grillePasBienTransposee = genererGrillePasBienTransposee(grille);
                        afficherTestAsymetrique(grille, grillePasBienTransposee);
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(null, "Erreur lors du chargement du fichier: " + ex.getMessage());
                    } catch (IllegalArgumentException ex) {
                        JOptionPane.showMessageDialog(null, "Fichier invalide: " + ex.getMessage());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, "Une erreur inattendue s'est produite: " + ex.getMessage());
                    }
                }
            }
        });

        // Ajouter les boutons au panneau
        panel.add(boutonGenerer); 
        panel.add(boutonCharger); 
        panel.add(boutonTransposer); 
        panel.add(boutonTestComparaison); 
        panel.add(boutonTestAsymetrique); 

        frame.add(panel);
        frame.setVisible(true); 
    } 

    // Afficher le panneau de sélection de la difficulté
    public static void afficherSelectionDifficulte() {
        JFrame frame = new JFrame("Choix de Difficulté");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(350, 200); 

        JPanel panel = new JPanel(new GridLayout(4, 1)); 
        JLabel label = new JLabel("Choisissez la difficulté:");
        panel.add(label);

        // Bouton pour la difficulté facile
        JButton boutonFacile = new JButton("Facile");
        boutonFacile.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cacherNombres(sudokuCache, 20); // Facile : 20 cellules cachées
                creerEtAfficherGUISudoku(sudokuCache);
                frame.dispose();
            }
        });
        panel.add(boutonFacile);

        // Bouton pour la difficulté moyenne
        JButton boutonMoyen = new JButton("Moyen");
        boutonMoyen.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cacherNombres(sudokuCache, 30); // Moyen : 30 cellules cachées
                creerEtAfficherGUISudoku(sudokuCache);
                frame.dispose();
            }
        });
        panel.add(boutonMoyen);

        // Bouton pour la difficulté difficile
        JButton boutonDifficile = new JButton("Difficile");
        boutonDifficile.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cacherNombres(sudokuCache, 40); // Difficile : 40 cellules cachées
                creerEtAfficherGUISudoku(sudokuCache);
                frame.dispose();
            }
        });
        panel.add(boutonDifficile);

        frame.add(panel);
        frame.setVisible(true);
    }

    // Créer et afficher l'interface graphique du jeu de Sudoku
    public static void creerEtAfficherGUISudoku(int[][] sudoku) { 
        JFrame frame = new JFrame("Sudoku Pro  - Créé par Melissa Moya"); 
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        frame.setSize(700, 700); 
        JPanel panel = new JPanel(new GridLayout(9, 9)); 

        champsTexte = new JTextField[9][9]; 

        for (int i = 0; i < 9; i++) { 
            for (int j = 0; j < 9; j++) { 
                JTextField textField = new JTextField(sudoku[i][j] == 0 ? "" : String.valueOf(sudoku[i][j])); 
                textField.setHorizontalAlignment(JTextField.CENTER); 
                if (sudoku[i][j] == 0) { 
                    textField.setEditable(true); 
                } else { 
                    textField.setEditable(false); 
                    textField.setForeground(Color.BLUE); 
                } 
                champsTexte[i][j] = textField; 
                panel.add(textField); 
            } 
        } 

        for (int i = 0; i < 9; i++) { 
            for (int j = 0; j < 9; j++) { 
                int colorIndex = (i / 3) * 3 + (j / 3); 
                Color bgColor = (colorIndex % 2 == 0) ? Color.LIGHT_GRAY : Color.WHITE; 
                panel.getComponents()[i * 9 + j].setBackground(bgColor); 
            } 
        } 

        // Bouton pour résoudre le Sudoku
        JButton boutonResoudre = new JButton("Résoudre"); 
        boutonResoudre.addActionListener(new ActionListener() { 
            @Override 
            public void actionPerformed(ActionEvent e) { 
                int[][] sudokuResolu = new int[9][9]; 
                copierSudoku(sudokuOriginal, sudokuResolu); 
                resoudreSudokuPartiel(sudokuResolu, 0, 0); 
                for (int i = 0; i < 9; i++) { 
                    for (int j = 0; j < 9; j++) { 
                        champsTexte[i][j].setText(String.valueOf(sudokuResolu[i][j])); 
                    } 
                } 
            } 
        }); 

        // Bouton pour vérifier la solution du Sudoku
        JButton boutonVerifier = new JButton("Vérifier"); 
        boutonVerifier.addActionListener(new ActionListener() { 
            @Override 
            public void actionPerformed(ActionEvent e) { 
                if (!isSudokuComplete()) {
                    JOptionPane.showMessageDialog(null, "Veuillez remplir toutes les cellules pour vérifier.");
                } else if (!isSudokuValid()) {
                    JOptionPane.showMessageDialog(null, "Erreur: Veuillez saisir uniquement des chiffres de 1 à 9 pour résoudre le Sudoku.");
                } else if (verifierSudoku(sudokuOriginal)) { 
                    long endTime = System.currentTimeMillis(); 
                    long timeTaken = endTime - startTime; 
                    long seconds = (timeTaken / 1000) % 60; 
                    long minutes = (timeTaken / (1000 * 60)) % 60; 
                    long hours = (timeTaken / (1000 * 60 * 60)) % 24; 
                    JOptionPane.showMessageDialog(null, "Félicitations ! Vous avez résolu le Sudoku correctement :)\nTu as complété le Sudoku en " + hours + " heures " + minutes + " minutes " + seconds + " secondes."); 
                } else { 
                    JOptionPane.showMessageDialog(null, "Le Sudoku n'a pas été résolu correctement."); 
                } 
            } 
        }); 

        timerLabel = new JLabel("00:00:00"); 
        startTime = System.currentTimeMillis(); 
        Timer timer = new Timer(); 
        timer.scheduleAtFixedRate(new TimerTask() { 
            @Override 
            public void run() { 
                long currentTime = System.currentTimeMillis(); 
                long elapsedTime = currentTime - startTime; 
                long seconds = (elapsedTime / 1000) % 60; 
                long minutes = (elapsedTime / (1000 * 60)) % 60; 
                long hours = (elapsedTime / (1000 * 60 * 60)) % 24; 
                timerLabel.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds)); 
            } 
        }, 0, 1000); 

        JPanel buttonPanel = new JPanel(); 
        buttonPanel.add(boutonResoudre); 
        buttonPanel.add(boutonVerifier); 
        buttonPanel.add(timerLabel); 

        frame.add(panel, BorderLayout.CENTER); 
        frame.add(buttonPanel, BorderLayout.SOUTH); 
        frame.pack(); 
        frame.setVisible(true); 

        // Bouton pour revenir au panneau initial
        JButton boutonRetour = new JButton("Retour à la Configuration Initiale");
        boutonRetour.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                creerEtAfficherGUIInitial();
            }
        });
        frame.add(boutonRetour, BorderLayout.NORTH);
    } 

    // Créer et afficher l'interface graphique de la grille de Sudoku transposée
    public static void creerEtAfficherGUITransposee(int[][] sudokuTranspose) { 
        JFrame frame = new JFrame("Grille Sudoku Transposée"); 
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        JPanel panel = new JPanel(new GridLayout(9, 9)); 

        JTextField[][] champsTexteTranspose = new JTextField[9][9]; 
        for (int i = 0; i < 9; i++) { 
            for (int j = 0; j < 9; j++) { 
                JTextField textField = new JTextField(String.valueOf(sudokuTranspose[i][j])); 
                textField.setHorizontalAlignment(JTextField.CENTER); 
                textField.setEditable(false); 
                textField.setForeground(Color.BLUE); 
                champsTexteTranspose[i][j] = textField; 
                panel.add(textField); 
            } 
        } 

        for (int i = 0; i < 9; i++) { 
            for (int j = 0; j < 9; j++) { 
                int colorIndex = (i / 3) * 3 + (j / 3); 
                Color bgColor = (colorIndex % 2 == 0) ? Color.LIGHT_GRAY : Color.WHITE; 
                panel.getComponents()[i * 9 + j].setBackground(bgColor); 
            } 
        } 

        // Bouton pour sauvegarder la grille transposée
        JButton boutonSauvegarderTransposee = new JButton("Sauvegarder Grille Transposée"); 
        boutonSauvegarderTransposee.addActionListener(new ActionListener() { 
            @Override 
            public void actionPerformed(ActionEvent e) { 
                JFileChooser fileChooser = new JFileChooser(); 
                int returnValue = fileChooser.showSaveDialog(null); 
                if (returnValue == JFileChooser.APPROVE_OPTION) { 
                    try { 
                        sauvegarderGrille(sudokuTranspose, fileChooser.getSelectedFile().getPath()); 
                        JOptionPane.showMessageDialog(null, "Grille transposée sauvegardée avec succès."); 
                    } catch (IOException ex) { 
                        JOptionPane.showMessageDialog(null, "Erreur lors de la sauvegarde de la grille transposée."); 
                    } 
                } 
            } 
        }); 

        JPanel buttonPanel = new JPanel(); 
        buttonPanel.add(boutonSauvegarderTransposee); 

        frame.add(panel, BorderLayout.CENTER); 
        frame.add(buttonPanel, BorderLayout.SOUTH); 
        frame.pack(); 
        frame.setVisible(true); 
    } 

    // Afficher l'interface graphique du test de comparaison
    public static void afficherTestComparaison(int[][] grille, int[][] grilleTransposee) {
        JFrame frame = new JFrame("Analyse de Symétrie : Comparaison d'une grille Sudoku et sa transposée");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(700, 700); 
        JPanel panel = new JPanel(new GridLayout(9, 18)); 

        JTextField[][] champsTexteOriginal = new JTextField[9][9];
        JTextField[][] champsTexteTranspose = new JTextField[9][9];

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                JTextField textFieldOriginal = new JTextField(String.valueOf(grille[i][j]));
                textFieldOriginal.setHorizontalAlignment(JTextField.CENTER);
                textFieldOriginal.setEditable(false);
                textFieldOriginal.setForeground(Color.BLACK); 
                textFieldOriginal.setBackground(Color.WHITE); 
                champsTexteOriginal[i][j] = textFieldOriginal;
                panel.add(textFieldOriginal);
            }
            for (int j = 0; j < 9; j++) {
                JTextField textFieldTranspose = new JTextField(String.valueOf(grilleTransposee[i][j]));
                textFieldTranspose.setHorizontalAlignment(JTextField.CENTER);
                textFieldTranspose.setEditable(false);
                textFieldTranspose.setForeground(Color.WHITE); 
                textFieldTranspose.setBackground(Color.BLACK); 
                champsTexteTranspose[i][j] = textFieldTranspose;
                panel.add(textFieldTranspose);
            }
        }

        // Bouton pour vérifier la transposition
        JButton boutonVerifier = new JButton("Vérifier");
        boutonVerifier.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (verifierTransposition(grille, grilleTransposee)) {
                    JOptionPane.showMessageDialog(null, "La matrice est bien transposée.");
                } else {
                    JOptionPane.showMessageDialog(null, "La matrice n'est pas correctement transposée.");
                }
            }
        });

        JPanel buttonPanel = new JPanel(new GridLayout(1, 1)); 
        buttonPanel.add(boutonVerifier);

        frame.add(panel, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    // Afficher l'interface graphique du test asymétrique
    public static void afficherTestAsymetrique(int[][] grille, int[][] grillePasBienTransposee) {
        JFrame frame = new JFrame("Analyse d'Asymétrie : Comparaison d'une grille Sudoku et une grille asymétrique");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(610, 450); 

        JPanel panel = new JPanel(new GridLayout(9, 18)); 

        JTextField[][] champsTexteOriginal = new JTextField[9][9];
        JTextField[][] champsTextePasBienTranspose = new JTextField[9][9];

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                JTextField textFieldOriginal = new JTextField(String.valueOf(grille[i][j]));
                textFieldOriginal.setHorizontalAlignment(JTextField.CENTER);
                textFieldOriginal.setEditable(false);
                textFieldOriginal.setForeground(Color.BLACK); 
                textFieldOriginal.setBackground(Color.WHITE); 
                champsTexteOriginal[i][j] = textFieldOriginal;
                panel.add(textFieldOriginal);
            }
            for (int j = 0; j < 9; j++) {
                JTextField textFieldPasBienTranspose = new JTextField(String.valueOf(grillePasBienTransposee[i][j]));
                textFieldPasBienTranspose.setHorizontalAlignment(JTextField.CENTER);
                textFieldPasBienTranspose.setEditable(false);
                textFieldPasBienTranspose.setForeground(Color.WHITE); 
                textFieldPasBienTranspose.setBackground(Color.BLACK); 
                champsTextePasBienTranspose[i][j] = textFieldPasBienTranspose;
                panel.add(textFieldPasBienTranspose);
            }
        }

        // Bouton pour vérifier la transposition
        JButton boutonVerifier = new JButton("Vérifier");
        boutonVerifier.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (verifierTransposition(grille, grillePasBienTransposee)) {
                    JOptionPane.showMessageDialog(null, "La matrice est bien transposée.");
                } else {
                    JOptionPane.showMessageDialog(null, "La matrice n'est pas correctement transposée.");
                }
            }
        });

        JPanel buttonPanel = new JPanel(new GridLayout(1, 1)); 
        buttonPanel.add(boutonVerifier);

        frame.add(panel, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    // Vérifier si la transposition est correcte
    public static boolean verifierTransposition(int[][] original, int[][] transposee) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (original[i][j] != transposee[j][i]) {
                    return false;
                }
            }
        }
        return true;
    }

    public static int[][] genererSudoku() { 
        int[][] sudoku = new int[9][9]; 
        resoudreSudoku(sudoku); 
        return sudoku; 
    } 

    public static void copierSudoku(int[][] source, int[][] destination) { 
        for (int i = 0; i < 9; i++) { 
            System.arraycopy(source[i], 0, destination[i], 0, 9); 
        } 
    } 

    public static boolean resoudreSudokuPartiel(int[][] sudoku, int row, int col) { 
        if (row == 9) { 
            row = 0; 
            if (++col == 9) { 
                return true; 
            } 
        } 
        if (sudoku[row][col] != 0) { 
            return resoudreSudokuPartiel(sudoku, row + 1, col); 
        } 
        List<Integer> numbers = new ArrayList<>(); 
        for (int i = 1; i <= 9; i++) { 
            numbers.add(i); 
        } 
        Collections.shuffle(numbers); 
        for (int number : numbers) { 
            if (estMouvementValide(sudoku, row, col, number)) { 
                sudoku[row][col] = number; 
                if (resoudreSudokuPartiel(sudoku, row + 1, col)) { 
                    return true; 
                } 
                sudoku[row][col] = 0; 
            } 
        } 
        return false; 
    } 

    public static void resoudreSudoku(int[][] sudoku) { 
        resoudreSudokuPartiel(sudoku, 0, 0); 
    } 

    public static boolean estMouvementValide(int[][] sudoku, int row, int col, int number) { 
        return !estDansLigne(sudoku, row, number) && !estDansColonne(sudoku, col, number) && !estDansBoite(sudoku, row - row % 3, col - col % 3, number); 
    } 

    public static boolean estDansLigne(int[][] sudoku, int row, int number) { 
        for (int i = 0; i < 9; i++) { 
            if (sudoku[row][i] == number) { 
                return true; 
            } 
        } 
        return false; 
    } 

    public static boolean estDansColonne(int[][] sudoku, int col, int number) { 
        for (int i = 0; i < 9; i++) { 
            if (sudoku[i][col] == number) { 
                return true; 
            } 
        } 
        return false; 
    } 

    public static boolean estDansBoite(int[][] sudoku, int boxStartRow, int boxStartCol, int number) { 
        for (int i = 0; i < 3; i++) { 
            for (int j = 0; j < 3; j++) { 
                if (sudoku[i + boxStartRow][j + boxStartCol] == number) { 
                    return true; 
                } 
            } 
        } 
        return false; 
    } 

    public static void cacherNombres(int[][] sudoku, int cellsToHide) { 
        int cellsHidden = 0; 
        while (cellsHidden < cellsToHide) { 
            int row = (int) (Math.random() * 9); 
            int col = (int) (Math.random() * 9); 
            if (sudoku[row][col] > 0) { 
                sudoku[row][col] = 0; 
                cellsHidden++; 
            } 
        } 
    } 

    public static boolean verifierSudoku(int[][] solvedSudoku) { 
        boolean solved = true; 
        int[][] userSolution = new int[9][9]; 
        for (int i = 0; i < 9; i++) { 
            for (int j = 0; j < 9; j++) { 
                String value = champsTexte[i][j].getText(); 
                if (!value.isEmpty()) { 
                    userSolution[i][j] = Integer.parseInt(value); 
                } else { 
                    solved = false; 
                    break; 
                } 
            } 
        } 
        if (!solved) { 
            JOptionPane.showMessageDialog(null, "Veuillez remplir toutes les cellules pour vérifier."); 
            return false; 
        } 
        for (int i = 0; i < 9; i++) { 
            for (int j = 0; j < 9; j++) { 
                if (userSolution[i][j] != solvedSudoku[i][j]) { 
                    solved = false; 
                    break; 
                } 
            } 
        } 
        return solved; 
    } 

    // Charger une grille de Sudoku à partir d'un fichier 
    public static int[][] chargerGrille(String chemin) throws IOException { 
        List<String> lignes = Files.readAllLines(Paths.get(chemin)); 
        int[][] grille = new int[9][9]; 
        for (String ligne : lignes) { 
            String[] triplet = ligne.split(" "); 
            int x = Integer.parseInt(triplet[0]); 
            int y = Integer.parseInt(triplet[1]); 
            int z = Integer.parseInt(triplet[2]); 
            if (x < 0 || x >= 9 || y < 0 || y >= 9 || z < 1 || z > 9) { 
                throw new IllegalArgumentException("Triplet invalide: " + ligne); 
            } 
            grille[x][y] = z; 
        } 
        return grille; 
    } 

    // Afficher la grille de Sudoku 
    public static void afficherGrille(int[][] grille) { 
        for (int i = 0; i < 9; i++) { 
            for (int j = 0; j < 9; j++) { 
                System.out.print(grille[i][j] + " "); 
            } 
            System.out.println(); 
        } 
    } 

    // Sauvegarder la grille dans un fichier 
    public static void sauvegarderGrille(int[][] grille, String chemin) throws IOException { 
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(chemin));
            for (int i = 0; i < 9; i++) { 
                for (int j = 0; j < 9; j++) { 
                    writer.write(i + " " + j + " " + grille[i][j]); 
                    writer.newLine(); 
                } 
            } 
            System.out.println("Grille sauvegardée dans le fichier " + chemin); 
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    } 

    // Transposer la grille de Sudoku 
    public static int[][] transposerGrille(int[][] grille) { 
        int[][] transposee = new int[9][9]; 
        for (int i = 0; i < 9; i++) { 
            for (int j = 0; j < 9; j++) { 
                transposee[j][i] = grille[i][j]; 
            } 
        } 
        return transposee; 
    } 

    public static int[][] genererGrillePasBienTransposee(int[][] grille) {
        int[][] pasBienTransposee = new int[9][9];
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                pasBienTransposee[i][j] = grille[j][(i + 1) % 9]; 
            }
        }
        return pasBienTransposee;
    }

    // Vérifier si le Sudoku est complètement rempli
    public static boolean isSudokuComplete() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (champsTexte[i][j].getText().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    // Vérifier si le Sudoku contient uniquement des chiffres valides (1-9)
    public static boolean isSudokuValid() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                String value = champsTexte[i][j].getText();
                if (!value.isEmpty()) {
                    try {
                        int number = Integer.parseInt(value);
                        if (number < 1 || number > 9) {
                            return false;
                        }
                    } catch (NumberFormatException e) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}

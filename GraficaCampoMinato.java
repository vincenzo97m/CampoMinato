import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.*;
import java.util.*;

public class GraficaCampoMinato {
	private JFrame frame;

	
	private JButton[][] bottoni;
	private JLabel etichettavittoria;
	private JLabel etichettasconfitta;
	private ButtonGroup bottoniDifficolta;
	private JRadioButton diff_facile;
	private JRadioButton diff_media;
	private JRadioButton diff_alta;
	private JRadioButton diff_estrema;
	private JButton NuovaPartita;
	private int[][] griglia;
	private String[][] griglia_ui;
	private boolean partitafinita = false;
	private boolean[][] bandierinainserita;

	

	public GraficaCampoMinato() {
		frame = new JFrame();
		frame.getContentPane().setLayout(null);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		impostaLF();
		frame.setVisible(true);

		
		frame.setBounds(700, 120, 410, 340);
		frame.setTitle("Campo Minato");

		etichettavittoria = new JLabel("Hai Vinto!!!");
		frame.getContentPane().add(etichettavittoria);
		etichettavittoria.setBounds(315, 265, 120, 30);
		etichettavittoria.setVisible(false);

		etichettasconfitta = new JLabel("Hai Perso =(");
		frame.getContentPane().add(etichettasconfitta);
		etichettasconfitta.setBounds(315, 265, 120, 30);
		etichettasconfitta.setVisible(false);

		bottoniDifficolta = new ButtonGroup();
		diff_facile = new JRadioButton("    Facile");
		diff_media = new JRadioButton("    Media");
		diff_alta = new JRadioButton("   Alta");
		diff_estrema = new JRadioButton("   Estrema");

		bottoniDifficolta.add(diff_facile);
		bottoniDifficolta.add(diff_media);
		bottoniDifficolta.add(diff_alta);
		bottoniDifficolta.add(diff_estrema);

		diff_facile.setBounds(300, 50, 100, 50);
		diff_media.setBounds(300, 100, 100, 50);
		diff_alta.setBounds(300, 150, 100, 50);
		diff_estrema.setBounds(300, 200, 100, 50);

		diff_facile.setBorderPainted(true);
		diff_media.setBorderPainted(true);
		diff_alta.setBorderPainted(true);
		diff_estrema.setBorderPainted(true);

		diff_facile.setBackground(Color.green);
		diff_media.setBackground(Color.blue);
		diff_alta.setBackground(Color.orange);
		diff_estrema.setBackground(Color.red);

		frame.getContentPane().add(diff_facile);
		frame.getContentPane().add(diff_media);
		frame.getContentPane().add(diff_alta);
		frame.getContentPane().add(diff_estrema);

		diff_media.setSelected(true);

		frame.setResizable(false);

		bottoni = new JButton[CampoMinato.R][CampoMinato.C];
		bandierinainserita = new boolean[CampoMinato.R][CampoMinato.C];

		NuovaPartita = new JButton("Nuova Partita");
		frame.getContentPane().add(NuovaPartita);
		NuovaPartita.setBounds(300, 0, 100, 50);
		NuovaPartita.addActionListener(new PressioneBottoneNuovaPartita());

		for (int i = 0; i < CampoMinato.R; i++)
			for (int j = 0; j < CampoMinato.C; j++) {
				bottoni[i][j] = new JButton("");
				frame.getContentPane().add(bottoni[i][j]);
				bottoni[i][j].setVisible(true);
				bottoni[i][j].setBounds(i * 50, j * 50, 50, 50);
				bottoni[i][j].addActionListener(new PressioneBottone(i, j));
				bottoni[i][j].addMouseListener(new PressioneTastoDestro(i, j));

			}
		inizializzaContenuto();
		
	}

	private ImageIcon caricaIcona(String nomeFile) {
		return new ImageIcon(getClass().getResource(nomeFile));
	}

	private void impostaLF() {
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception e) {
			System.out.println(e);
			System.exit(0);
		}
	}

	private void inizializzaContenuto() { 
		CampoMinato.M = (int) (CampoMinato.R * CampoMinato.C * CampoMinato.DIFF_MEDIA);
		if (diff_facile.isSelected())
			CampoMinato.M = (int) (CampoMinato.R * CampoMinato.C * CampoMinato.DIFF_FACILE);
		if (diff_media.isSelected())
			CampoMinato.M = (int) (CampoMinato.R * CampoMinato.C * CampoMinato.DIFF_MEDIA);
		if (diff_alta.isSelected())
			CampoMinato.M = (int) (CampoMinato.R * CampoMinato.C * CampoMinato.DIFF_ALTA);
		if (diff_estrema.isSelected())
			CampoMinato.M = (int) (CampoMinato.R * CampoMinato.C * CampoMinato.DIFF_ESTREMA);

		etichettavittoria.setVisible(false);
		etichettasconfitta.setVisible(false);

		griglia = CampoMinato.generaCampo();
		griglia_ui = CampoMinato.grigliaIniziale();
		partitafinita = false;

		for (int i = 0; i < CampoMinato.R; i++)
			for (int j = 0; j < CampoMinato.C; j++) {
				bottoni[i][j].setVisible(true);
				bottoni[i][j].setIcon(null);
				bottoni[i][j].setText("");
				bandierinainserita[i][j] = false;
			}
	}

	private void aggiornagriglia() {
		for (int i = 0; i < CampoMinato.R; i++)
			for (int j = 0; j < CampoMinato.C; j++) {
				if (partitafinita && griglia_ui[i][j].equals(CampoMinato.mina)) {
					bottoni[i][j].setIcon(caricaIcona("resources/mineicon.png"));
					etichettasconfitta.setVisible(true);
				}
				if (!partitafinita) {
					if (griglia_ui[i][j].equals("0")) {
						bottoni[i][j].setVisible(false);
					} else if (!(griglia_ui[i][j].equals(CampoMinato.mina)
							|| griglia_ui[i][j].equals(CampoMinato.cellaCoperta))) {
						bottoni[i][j].setVisible(true);
						bottoni[i][j].setIcon(null);
						bottoni[i][j].setText(griglia_ui[i][j]);
					}
				}
			}
	}
	

	
	private class PressioneBottoneNuovaPartita implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			inizializzaContenuto();
		}
	}

	private class PressioneBottone implements ActionListener {
		int i;
		int j;

		public PressioneBottone(int i, int j) {
			this.i = i;
			this.j = j;
		}

		public void actionPerformed(ActionEvent e) {
			CampoMinato.mossa(griglia, griglia_ui, i, j);
			if (griglia[i][j] == -1)
				partitafinita = true;
			if (CampoMinato.vittoria(griglia_ui, griglia))
				etichettavittoria.setVisible(true);
			aggiornagriglia();
		}
	}

	private class PressioneTastoDestro implements MouseListener {
		int i;
		int j;

		public PressioneTastoDestro(int i, int j) {
			this.i = i;
			this.j = j;
		}

		public void mousePressed(MouseEvent e) {
			if (SwingUtilities.isRightMouseButton(e) && griglia_ui[i][j].equals(CampoMinato.cellaCoperta)) {
				if (bandierinainserita[i][j]) {
					bottoni[i][j].setIcon(null);
					bandierinainserita[i][j] = false;
				} else {
					bottoni[i][j].setIcon(caricaIcona("resources/flagicon.png"));
					bandierinainserita[i][j] = true;
				}
			}
		}

		public void mouseEntered(MouseEvent e) {
		}

		public void mouseExited(MouseEvent e) {
		}

		public void mouseReleased(MouseEvent e) {
		}

		public void mouseClicked(MouseEvent e) {
		}
	}

	public static void main(String[] args) {
		new GraficaCampoMinato();	
	}
}

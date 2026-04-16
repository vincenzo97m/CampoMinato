import IO.*;
import java.util.*;

public class CampoMinato {
	public final static int C = 6;
	public final static int R = 6;
	
	public final static String cellaCoperta = "\u2b1b";
	public final static String mina = "\u2600";
	
	public final static double DIFF_MEDIA=0.22;
	public final static double DIFF_ALTA=0.41;
    public final static double DIFF_ESTREMA=0.6;
    public final static double DIFF_FACILE=0.14;
    
	
    public static int M = (int)(R*C*DIFF_MEDIA);
	
	 private static void stampaGrigliaUi(String[][] griglia) {
			
		  for (int i = 0; i < R;i++) {
			for (int j = 0;j < C;j++) {
				IO.print(griglia[i][j] + " ");
			}
			IO.print("\n");
		  }
	  }
	
	 private static void scopri_adiacenti(int[][] griglia, String[][] griglia_ui, int i, int j) {
		 if (!griglia_ui[i][j].equals(cellaCoperta))
			 return;
		 
		 griglia_ui[i][j] = griglia[i][j] + "";
		 
		 if (griglia[i][j] > 0)
			 return;
		 		 
		 if (i > 0 && j > 0)
		 {
			 scopri_adiacenti(griglia, griglia_ui, i-1, j-1);
		 }
		 if (i > 0)
		 {
			 scopri_adiacenti(griglia, griglia_ui, i-1, j);
		 }
		 if (i > 0 && j + 1 < C)
		 {
			 scopri_adiacenti(griglia, griglia_ui, i-1, j+1);
		 }
		 if (j > 0)
		 {
			 scopri_adiacenti(griglia, griglia_ui, i, j-1);
		 }

		 if (j + 1 < C)
		 {
			 scopri_adiacenti(griglia, griglia_ui, i, j+1);
		 }
		 if (i + 1 < R && j > 0)
		 {
			 scopri_adiacenti(griglia, griglia_ui, i+1, j-1);
		 }
		 if (i + 1 < R)
		 {
			 scopri_adiacenti(griglia, griglia_ui, i+1, j);
		 }
		 if (i + 1 < R && j + 1 < C)
		 {
			 scopri_adiacenti(griglia, griglia_ui, i+1, j+1);
		 }
	 }
	 
	 private static void griglia_sconfitta(int[][] griglia, String[][] griglia_ui)
	 {
		 for (int i = 0; i < R; i++) {
			 for (int j = 0; j < C; j++) {
				 if(griglia[i][j] == -1) {
					 griglia_ui[i][j] = mina;
				 }
			 }
		}
	 }
   public static void mossa(int[][] griglia, String[][] griglia_ui, int i, int j) {
	   if(griglia[i][j] == -1) {
		   griglia_sconfitta(griglia, griglia_ui);
		   stampaGrigliaUi(griglia_ui);
		   IO.println("Hai perso la partita :(");
		  // System.exit(0);
	   }
	   else if (griglia[i][j] > 0) {
		   griglia_ui[i][j] = ""+griglia[i][j];   
	   }
	   else { // 0
		   scopri_adiacenti(griglia, griglia_ui, i, j);
	   }
   }

   public static String[][] grigliaIniziale() {
	   String[][] ret = new String[R][C];
	   for (int i = 0; i < R; i++)
		   for (int j = 0; j < C; j++)
			   ret[i][j] = cellaCoperta;
	   return ret;
   }
	
  private static void inserisciMine(int[][] griglia) {
	  int mineDisposte = 0;
	  Random r = new Random();
	  for (int i = 0; mineDisposte < M;i++) {
		for (int j = 0; mineDisposte < M && j < C;j++) {
			if (r.nextInt(10) < 1 && griglia[i % R][j] != -1) {
				griglia[i % R][j] = -1;
				mineDisposte++;
			}
		}
	  }
  }

  private static void inserisciSuggerimenti(int[][] griglia) {
	  for (int i = 0; i < R; i++){
		  for (int j = 0; j < C; j++) {
			  if (griglia[i][j] == -1) {
				  if (i > 0 && j > 0 && griglia[i-1][j-1] != -1)
					  griglia[i-1][j-1] += 1; 
				  if (i > 0  && griglia[i-1][j] != -1)
					  griglia[i-1][j] += 1;
				  if (i > 0  && j+1 < C && griglia[i-1][j+1] != -1)
					  griglia[i-1][j+1] += 1;
				  if (j > 0 && griglia[i][j-1] != -1)
					  griglia[i][j-1] += 1;
				  if (j + 1 < C && griglia[i][j+1] != -1)
					  griglia[i][j+1] += 1;
				  if (i + 1 < R && j > 0 && griglia[i+1][j-1] != -1)
					  griglia[i+1][j-1] += 1; 
				  if (i + 1 < R  && griglia[i+1][j] != -1)
					  griglia[i+1][j] += 1;
				  if (i + 1 < R && j+1 < C && griglia[i+1][j+1] != -1)
					  griglia[i+1][j+1] += 1;
			  }
		  }
	  }
		  
  }

  	public static boolean vittoria(String[][] griglia_ui, int[][] griglia)
  	{
  		for (int i = 0; i < R; i++) {
  			for (int j = 0; j < C; j++) {
  				if(griglia_ui[i][j].equals(cellaCoperta) && griglia[i][j] != -1)
  					return false;
  			}
  		}
  		return true;
  	}
  	
    public static int[][] generaCampo() {
    	int ret[][] = new int[R][C];
    	inserisciMine(ret);
    	inserisciSuggerimenti(ret);
    	
    	return ret;
    }
	
	@SuppressWarnings("resource")
	public static void main(String[] args) {
		int griglia[][] = generaCampo(); 
		String griglia_ui[][] = grigliaIniziale();
		Scanner sc = new Scanner(System.in);
		while (true) {
			stampaGrigliaUi(griglia_ui);
            System.out.println("Inserisci le coordinate della prossima mossa.");
            System.out.println("Inserisci riga:");
			int r = sc.nextInt();
			while (r > CampoMinato.R){
				System.out.println("Inserisci riga:");
				 r = sc.nextInt();
			}
			System.out.println("Inserisci colonna:");
			int c = sc.nextInt();
			while (c > CampoMinato.C){
				System.out.println("Inserisci colonna:");
				 c = sc.nextInt();
			}
			mossa(griglia, griglia_ui, r, c);
			if (vittoria(griglia_ui, griglia)){
				System.out.println("VITTORIA!!!!");
				System.exit(0);
			}
		}
	}
}



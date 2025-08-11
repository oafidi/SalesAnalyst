package services;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Date;


public class HistoriqueService {
    public static void enregistrerLigneHistorique(int id, Date date, String produit, String categorie,
            									  int quantite, int prixUnitaire, int total, String raison)
    {
    	try {
    		String ligne = String.format("ID: %d | Date: %s | Produit: %s | Catégorie: %s | Qté: %d | PU: %d | Total: %d | Raison: %s | Supp: %s\n",id,date.toString(),produit,categorie,quantite,prixUnitaire,total,raison,java.time.LocalDateTime.now());
    		File folder = new File("DELETE_LOG");
            if (!folder.exists()) folder.mkdir();
            File file;
            file = new File(folder, "historique_suppressions");
			FileWriter fw = new FileWriter(file, true); 
			fw.write(ligne);
			fw.close();
			} catch (IOException e) {
				System.err.println("Erreur lors de l'écriture dans le fichier historique : " + e.getMessage());
			}
    }
}

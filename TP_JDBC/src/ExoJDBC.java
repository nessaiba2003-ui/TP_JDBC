import java.sql.*;
import java.util.Scanner;

public class ExoJDBC {

    // Paramètres de connexion
    private static final String URL = "jdbc:mysql://localhost:3306/atelier?serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    @SuppressWarnings("empty-statement")
    public static void main(String[] args) throws SQLException {

        // Charger le driver (optionnel en JDBC moderne, mais utile pédagogiquement)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Driver MySQL introuvable. Vérifier l'import du .jar.");
            return;
        }

        // Connexion + Statement
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            System.out.println("Connexion MySQL OK.");

            // Réinitialiser la table
           stmt.executeUpdate("DROP TABLE IF EXISTS DevData");
stmt.executeUpdate(
        "CREATE TABLE DevData (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " + 
                "Developpeurs VARCHAR(32) NOT NULL, " +
                "Jour VARCHAR(16) NOT NULL, " +
                "NbScripts INT NOT NULL CHECK (NbScripts >= 0), " +  
                "UNIQUE KEY unique_dev_jour (Developpeurs, Jour) " + 
                ")"
);

            // Données de test
         // ✅ CORRIGÉ : Ajoute (Developpeurs, Jour, NbScripts) après le nom de la table
stmt.executeUpdate("INSERT INTO DevData (Developpeurs, Jour, NbScripts) VALUES ('ALAMI', 'Lundi', 1)");
stmt.executeUpdate("INSERT INTO DevData (Developpeurs, Jour, NbScripts) VALUES ('WAFI', 'Lundi', 2)");
stmt.executeUpdate("INSERT INTO DevData (Developpeurs, Jour, NbScripts) VALUES ('SLAMI', 'Mardi', 9)");
stmt.executeUpdate("INSERT INTO DevData (Developpeurs, Jour, NbScripts) VALUES ('ALAMI', 'Mardi', 3)");
stmt.executeUpdate("INSERT INTO DevData (Developpeurs, Jour, NbScripts) VALUES ('WAFI', 'Mardi', 4)");
stmt.executeUpdate("INSERT INTO DevData (Developpeurs, Jour, NbScripts) VALUES ('SLAMI', 'Mercredi', 2)");

            System.out.println("Table créée + données insérées.");

            // Statistique 1 : max par jour
            System.out.println("\n--- Max scripts par jour ---");
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT Jour, Developpeurs, MAX(NbScripts) AS MaxScripts " +
                            "FROM DevData GROUP BY Jour"
            )) {
                while (rs.next()) {
                    String jour = rs.getString("Jour");
                    String dev = rs.getString("Developpeurs");
                    int max = rs.getInt("MaxScripts");
                    System.out.println(jour + " | " + dev + " | " + max);
                }
            }

            // Statistique 2 : classement par total décroissant
            System.out.println("\n--- Classement des développeurs (total scripts) ---");
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT Developpeurs, SUM(NbScripts) AS Total " +
                            "FROM DevData GROUP BY Developpeurs ORDER BY Total DESC"
            )) {
                while (rs.next()) {
                    String dev = rs.getString("Developpeurs");
                    int total = rs.getInt("Total");
                    System.out.println(dev + " | " + total);
                }
            }

            // Statistique 3 : total semaine
            System.out.println("\n--- Total scripts semaine ---");
            try (ResultSet rs = stmt.executeQuery("SELECT SUM(NbScripts) AS TotalSemaine FROM DevData")) {
                if (rs.next()) {
                    System.out.println("Total semaine : " + rs.getInt("TotalSemaine"));
                }
            }
System.out.println("\n--- Moyenne de scripts par jour (AVG) ---");
try (ResultSet rs = stmt.executeQuery("SELECT AVG(NbScripts) AS Moyenne FROM DevData")) {
    if (rs.next()) {
        double moyenne = rs.getDouble("Moyenne");
        System.out.printf("Moyenne : %.2f scripts/jour%n", moyenne);
    }
}
            // Statistique 4 : total pour un développeur (PreparedStatement)
          System.out.println("\n--- Recherche par développeur (Scanner + PreparedStatement) ---");
       try (Scanner scanner = new Scanner(System.in) 
) {
    System.out.print("Entrez le nom du développeur : ");String devRecherche;
                devRecherche = scanner.nextLine().trim();
    String sql = "SELECT SUM(NbScripts) AS TotalDev FROM DevData WHERE Developpeurs = ?";
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, devRecherche.toUpperCase());  
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next() && !rs.wasNull()) {
                int totalDev = rs.getInt("TotalDev");
                System.out.println(devRecherche.toUpperCase() + " Total pour " + " : " + totalDev + " scripts");
            } else {
                System.out.println(" Développeur '" + devRecherche + "' non trouvé dans la base.");
            }
        }
    }

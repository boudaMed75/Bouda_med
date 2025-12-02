// package bouda.med.company.util;



// /**
//  * Utility class to generate a single RSA key pair for application.properties
//  */
// public class RsaKeyGenerator {

//     public static void main(String[] args) {
//         try {
//             RsaKeyGenerator keyGenerator = new RsaKeyGeneratorService();
            
//             // Générer une seule paire de clés
//             RsaKeyGeneratorService.Base64KeyPair keyPair = keyGenerator.generateBase64KeyPair();
            
//             System.out.println("=== RSA KEY PAIR FOR application.properties ===");
//             System.out.println();
//             System.out.println("# Add these to your application.properties:");
//             System.out.println("jwt.rsa.key.key-id=current-key");
//             System.out.println("jwt.rsa.key.private-key=" + keyPair.getPrivateKey());
//             System.out.println("jwt.rsa.key.public-key=" + keyPair.getPublicKey());
//             System.out.println();
//             System.out.println("# Current key configuration:");
//             System.out.println("jwt.rsa.current-key-id=current-key");
//             System.out.println();
//             System.out.println("=== COPY AND PASTE INTO application.properties ===");
            
//         } catch (Exception e) {
//             System.err.println("Erreur lors de la génération des clés: " + e.getMessage());
//             e.printStackTrace();
//         }
//     }
// }
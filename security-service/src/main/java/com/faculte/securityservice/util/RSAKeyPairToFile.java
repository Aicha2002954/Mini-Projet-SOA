package com.faculte.securityservice.util;
import java.io.FileWriter;
import java.io.IOException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
public class RSAKeyPairToFile {
    public static void main(String[] args) {
        try {
            // 1. Initialisation du générateur RSA
            KeyPairGenerator keyPairGenerator =
                    KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048);
            // 2. Génération des clés
            KeyPair keyPair =
                    keyPairGenerator.generateKeyPair();
            // 3. Récupération des clés
            PublicKey publicKey = keyPair.getPublic();
            PrivateKey privateKey = keyPair.getPrivate();
            // 4. Encodage en Base64
            String publicKeyPEM =
                    "-----BEGIN PUBLIC KEY-----\n" +
                            Base64.getMimeEncoder(64, new byte[]{'\n'})
                                    .encodeToString(publicKey.getEncoded()) +
                            "\n-----END PUBLIC KEY-----\n";

            String privateKeyPEM =
                    "-----BEGIN PRIVATE KEY-----\n" +
                            Base64.getMimeEncoder(64, new byte[]{'\n'})
                                    .encodeToString(privateKey.getEncoded()) +
                            "\n-----END PRIVATE KEY-----\n";

            // 5. Enregistrement des clés
            writeToFile("publicKey.pem", publicKeyPEM);
            writeToFile("privateKey.pem", privateKeyPEM);

            System.out.println("Clés RSA générées avec succès !");

        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
    }
    public static void writeToFile(String filePath, String content) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

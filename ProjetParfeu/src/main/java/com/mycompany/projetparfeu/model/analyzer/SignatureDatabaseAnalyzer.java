/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.analyzer;

/**
 *
 * @author ZGARNI
 */

import com.mycompany.projetparfeu.model.generator.Packet;

import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public final class SignatureDatabaseAnalyzer {

    private final Connection dbConnection;

    public SignatureDatabaseAnalyzer(Connection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public SignatureSignal analyze(Packet packet) {
        try {
            String hash = sha256(packet.getPayload());
            String sql = "SELECT COUNT(*) FROM Signatures WHERE hash = ?";
            try (PreparedStatement ps = dbConnection.prepareStatement(sql)) {
                ps.setString(1, hash);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return new SignatureSignal(hash);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // pas de signal
    }

    private static String sha256(String str) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(str.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}


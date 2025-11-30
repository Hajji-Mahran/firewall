/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.blockchain;

/**
 *
 * @author ZGARNI
 */

import java.time.LocalDateTime;

/**
 * Représente une entrée de log malveillante détectée par le système.
 */
public class MaliciousLog implements ILogEntry {
    private final String timestamp;
    private final String sourceIP;
    private final String destinationIP;
    private final String threatType; // ex: "DDoS", "SQL Injection", "Port Scan"

    public MaliciousLog(String sourceIP, String destinationIP, String threatType) {
        this.timestamp = LocalDateTime.now().toString();
        this.sourceIP = sourceIP;
        this.destinationIP = destinationIP;
        this.threatType = threatType;
    }

    public String getThreatType() {
        return threatType;
    }

    @Override
    public String getTimestamp() {
        return timestamp;
    }

    @Override
    public String getSourceIP() {
        return sourceIP;
    }

    @Override
    public String getDestinationIP() {
        return destinationIP;
    }

    @Override
    public String getType() {
        return "malicious";
    }

    @Override
    public String toString() {
        return "[MaliciousLog] " + timestamp + " | " + sourceIP + " -> " + destinationIP + " | Type: " + threatType;
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.analyzer;

import com.mycompany.projetparfeu.model.generator.Packet;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Analyseur de paquets orchestrant tous les types de detection.
 * @author ZGARNI
 */
public class PacketAnalyzer {
    private final SignatureDatabaseAnalyzer signatureDBAnalyzer;
    private final int minSize;
    private final int maxSize;
    private final List<String> suspiciousWords;

    /**
     * Constructeur avec configuration.
     * @param dbConnection connexion a la base de donnees (peut etre null)
     * @param minSize taille minimale acceptable
     * @param maxSize taille maximale acceptable
     * @param suspiciousWords liste de mots suspects
     */
    public PacketAnalyzer(Connection dbConnection, int minSize, int maxSize, List<String> suspiciousWords) {
        // CORRECTION : Accepter null pour dbConnection
        this.signatureDBAnalyzer = (dbConnection != null) 
            ? new SignatureDatabaseAnalyzer(dbConnection)
            : null;
        
        this.minSize = minSize;
        this.maxSize = maxSize;
        this.suspiciousWords = new ArrayList<>(
            Objects.requireNonNull(suspiciousWords, "suspiciousWords ne peut pas etre null")
        );
    }

    /**
     * Analyse un paquet avec tous les detecteurs disponibles.
     * @param packet paquet a analyser
     * @return liste de tous les signaux detectes
     */
    public List<DetectionSignal> analyze(Packet packet) {
        List<DetectionSignal> signals = new ArrayList<>();

        // 1. Detection par signature (base de donnees) - seulement si DB disponible
        if (signatureDBAnalyzer != null) {
            SignatureSignal sig = signatureDBAnalyzer.analyze(packet);
            if (sig != null) signals.add(sig);
        }

        // 2. Detection par taille
        SizeSignal sizeSig = SizeSignal.analyze(packet, minSize, maxSize);
        if (sizeSig != null) signals.add(sizeSig);

        // 3. Detection par mots suspects
        WordPatternSignal wordSig = WordPatternSignal.analyze(packet, suspiciousWords);
        if (wordSig != null) signals.add(wordSig);

        // 4. Analyse heuristique
        HeuristicSignal heurSig = HeuristicSignal.analyze(packet);
        if (heurSig != null) signals.add(heurSig);

        return signals;
    }

    /**
     * Calcule le score total de tous les signaux.
     * @param signals liste des signaux detectes
     * @return score total
     */
    public int calculateTotalScore(List<DetectionSignal> signals) {
        return signals.stream()
                .mapToInt(DetectionSignal::getScore)
                .sum();
    }
}
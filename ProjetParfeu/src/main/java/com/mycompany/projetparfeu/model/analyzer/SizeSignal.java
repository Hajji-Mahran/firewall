/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.analyzer;

import com.mycompany.projetparfeu.model.generator.Packet;

/**
 * Signal de détection basé sur la taille du paquet.
 * @author ZGARNI
 */
public final class SizeSignal implements DetectionSignal {
    private final int size;
    private final int score;

    // Constructeur privé
    private SizeSignal(int size, int score) {
        this.size = size;
        this.score = score;
    }

    /**
     * Analyse la taille d'un paquet.
     * @param packet paquet à analyser
     * @param min taille minimale autorisée
     * @param max taille maximale autorisée
     * @return SizeSignal si taille anormale, null sinon
     */
    public static SizeSignal analyze(Packet packet, int min, int max) {
        if (packet.getSize() < min || packet.getSize() > max) {
            return new SizeSignal(packet.getSize(), 1);
        }
        return null;
    }

    public int getSize() {
        return size;
    }

    @Override
    public int getScore() {
        return score;
    }

    @Override
    public String getDescription() {
        return "Taille anormale détectée: " + size + " bytes";
    }
}
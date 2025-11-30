/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.analyzer;

/**
 *
 * @author ZGARNI
 */

import java.util.Objects;

public class SignatureSignal implements DetectionSignal {
    private final String signature;
    private final int score;

    public SignatureSignal(String signature) {
        this.signature = Objects.requireNonNull(signature);
        this.score = 1; // signal fort basé sur la base de données
    }////zid thabbet fazet el bdd

    @Override
    public int getScore() { return score; }

    @Override
    public String getDescription() {
        return "Signature détectée: " + signature;
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.analyzer;

/**
 *
 * @author ZGARNI
 */


/**
 * Interface commune pour tous les signaux détectés sur un paquet.
 */
public interface DetectionSignal {
    int getScore();
    String getDescription();
}

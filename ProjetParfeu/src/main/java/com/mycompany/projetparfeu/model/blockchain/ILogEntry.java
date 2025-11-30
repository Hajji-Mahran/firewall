/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.projetparfeu.model.blockchain;

/**
 *
 * @author ZGARNI
 */

/**
 * Interface définissant les comportements communs à toutes les entrées de logs.
 */
public interface ILogEntry {
    String getTimestamp();
    String getSourceIP();
    String getDestinationIP();
    String getType();  // "benign" ou "malicious"
    String toString(); // pour affichage ou hashing
}

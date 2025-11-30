/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.projetparfeu.model.decision;

/**
 * Interface scellee representant les actions possibles du pare-feu.
 * Utilise le pattern sealed pour restreindre les implementations aux 4 actions definies.
 * 
 * Concept Java : Sealed Interface (Java 17+)
 * 
 * @author ZGARNI
 */
public sealed interface Action 
    permits AcceptAction, DropAction, LogAction, AlertAction {
    
    /**
     * Retourne la description lisible de l'action.
     * @return description de l'action
     */
    String getDescription();
    
    /**
     * Retourne le niveau de severite de l'action.
     * @return niveau de severite (0=benin, 10=critique)
     */
    int getSeverity();
    
    /**
     * Retourne le symbole visuel pour l'interface utilisateur.
     * @return symbole de l'action
     */
    String getSymbol();
}
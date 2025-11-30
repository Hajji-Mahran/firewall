/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.decision;

/**
 * Action d'alerte (menace potentielle detectee).
 * Le paquet peut etre accepte mais une alerte est generee pour notifier l'administrateur.
 * 
 * Pattern utilise : Singleton (une seule instance)
 * Concept Java : Final class
 * 
 * @author ZGARNI
 */
public final class AlertAction implements Action {
    
    private static final AlertAction INSTANCE = new AlertAction();
    
    private AlertAction() {}
    
    public static AlertAction getInstance() {
        return INSTANCE;
    }
    
    @Override
    public String getDescription() {
        return "Alerte generee";
    }
    
    @Override
    public int getSeverity() {
        return 7;
    }
    
    @Override
    public String getSymbol() {
        return "[ALERT]";
    }
    
    @Override
    public String toString() {
        return "ALERT";
    }
    
    @Override
    public boolean equals(Object obj) {
        return obj instanceof AlertAction;
    }
    
    @Override
    public int hashCode() {
        return AlertAction.class.hashCode();
    }
}
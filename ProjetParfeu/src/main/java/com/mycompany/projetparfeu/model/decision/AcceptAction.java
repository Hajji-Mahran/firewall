/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.decision;

/**
 * Action d'acceptation du paquet (trafic normal, aucune menace detectee).
 * 
 * Pattern utilise : Singleton (une seule instance)
 * Concept Java : Final class (cannot be extended)
 * 
 * @author ZGARNI
 */
public final class AcceptAction implements Action {
    
    private static final AcceptAction INSTANCE = new AcceptAction();
    
    private AcceptAction() {}
    
    public static AcceptAction getInstance() {
        return INSTANCE;
    }
    
    @Override
    public String getDescription() {
        return "Accepte";
    }
    
    @Override
    public int getSeverity() {
        return 0;
    }
    
    @Override
    public String getSymbol() {
        return "[OK]";
    }
    
    @Override
    public String toString() {
        return "ACCEPT";
    }
    
    @Override
    public boolean equals(Object obj) {
        return obj instanceof AcceptAction;
    }
    
    @Override
    public int hashCode() {
        return AcceptAction.class.hashCode();
    }
}
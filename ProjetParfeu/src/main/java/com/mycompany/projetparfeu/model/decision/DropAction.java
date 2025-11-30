/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.decision;

/**
 * Action de blocage du paquet (menace critique detectee).
 * Le paquet est rejete et ne poursuit pas son chemin.
 * 
 * Pattern utilise : Singleton (une seule instance)
 * Concept Java : Final class
 * 
 * @author ZGARNI
 */
public final class DropAction implements Action {
    
    private static final DropAction INSTANCE = new DropAction();
    
    private DropAction() {}
    
    public static DropAction getInstance() {
        return INSTANCE;
    }
    
    @Override
    public String getDescription() {
        return "Bloque";
    }
    
    @Override
    public int getSeverity() {
        return 10;
    }
    
    @Override
    public String getSymbol() {
        return "[BLOCK]";
    }
    
    @Override
    public String toString() {
        return "DROP";
    }
    
    @Override
    public boolean equals(Object obj) {
        return obj instanceof DropAction;
    }
    
    @Override
    public int hashCode() {
        return DropAction.class.hashCode();
    }
}
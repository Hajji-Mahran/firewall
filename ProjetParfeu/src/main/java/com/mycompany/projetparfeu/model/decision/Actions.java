/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.decision;

/**
 * Factory class pour acceder facilement aux instances des actions.
 * Pattern : Factory + Singleton
 * 
 * Utilisation :
 * Action action = Actions.ACCEPT;
 * Action action2 = Actions.DROP;
 * 
 * @author ZGARNI
 */
public final class Actions {
    
    public static final Action ACCEPT = AcceptAction.getInstance();
    public static final Action DROP = DropAction.getInstance();
    public static final Action LOG = LogAction.getInstance();
    public static final Action ALERT = AlertAction.getInstance();
    
    private Actions() {
        throw new AssertionError("Actions est une classe utilitaire et ne doit pas etre instanciee");
    }
}
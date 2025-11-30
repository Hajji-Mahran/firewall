/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.projetparfeu.model.generator;

/**
 *
 * @author ZGARNI
 */


import java.time.LocalDateTime;

public interface IPaquet {
    String getSrcIP();
    String getDestIP();
    int getSrcPort();
    int getDestPort();
    String getProtocol();
    String getPayload();
    int getSize();
    LocalDateTime getTimestamp();

    
    byte[] serialize();

    
    String summary();
}



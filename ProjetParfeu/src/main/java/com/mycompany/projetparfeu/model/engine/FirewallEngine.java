/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.engine;

import com.mycompany.projetparfeu.model.analyzer.DetectionSignal;
import com.mycompany.projetparfeu.model.analyzer.PacketAnalyzer;
import com.mycompany.projetparfeu.model.config.FirewallConfig;
import com.mycompany.projetparfeu.model.decision.Actions;
import com.mycompany.projetparfeu.model.decision.DecisionEngine;
import com.mycompany.projetparfeu.model.decision.DecisionResult;
import com.mycompany.projetparfeu.model.generator.Packet;
import com.mycompany.projetparfeu.model.initialPacketFIltering.AbstractFilter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Moteur principal du pare-feu orchestrant tous les composants.
 * 
 * WORKFLOW COMPLET :
 * 1. Recevoir paquet
 * 2. Appliquer filtres initiaux (IP/Port/Protocol)
 * 3. Verifier blacklist (blocage immediat si necessaire)
 * 4. Analyser avec PacketAnalyzer (detection de menaces)
 * 5. Decider avec DecisionEngine (action a prendre)
 * 6. Executer action (bloquer/accepter/logger)
 * 7. Mettre a jour statistiques
 * 8. Logger si necessaire
 * 
 * Concepts Java utilises :
 * - Thread-safe : AtomicInteger, AtomicBoolean, CopyOnWriteArrayList
 * - Streams et Lambda
 * - Collections (List, ArrayList)
 * 
 * @author ZGARNI
 */
public final class FirewallEngine {
    
    private final FirewallConfig config;
    private final PacketAnalyzer analyzer;
    private final DecisionEngine decisionEngine;
    private final List<AbstractFilter> filters;
    private Connection dbConnection;
    
    private final AtomicBoolean running = new AtomicBoolean(false);
    
    private final AtomicInteger totalPackets = new AtomicInteger(0);
    private final AtomicInteger acceptedPackets = new AtomicInteger(0);
    private final AtomicInteger droppedPackets = new AtomicInteger(0);
    private final AtomicInteger alertedPackets = new AtomicInteger(0);
    private final AtomicInteger loggedPackets = new AtomicInteger(0);
    
    private final List<DecisionResult> decisionHistory = new CopyOnWriteArrayList<>();

    public FirewallEngine(FirewallConfig config) throws SQLException {
        this.config = Objects.requireNonNull(config, "config ne peut pas etre null");
        this.filters = new ArrayList<>();
        
        try {
            this.dbConnection = DriverManager.getConnection(
                config.getDbUrl(),
                config.getDbUser(),
                config.getDbPassword()
            );
            System.out.println("Connexion a la base de donnees etablie");
        } catch (SQLException e) {
            System.err.println("Attention : Connexion DB echouee");
            System.err.println("Fonctionnement sans detection par signatures");
            this.dbConnection = null;
        }
        
        this.analyzer = new PacketAnalyzer(
            dbConnection,
            config.getMinPacketSize(),
            config.getMaxPacketSize(),
            config.getSuspiciousWords()
        );
        
        this.decisionEngine = new DecisionEngine(config);
    }

    public FirewallEngine() throws SQLException {
        this(new FirewallConfig());
    }

    public void addFilter(AbstractFilter filter) {
        Objects.requireNonNull(filter, "filter ne peut pas etre null");
        filters.add(filter);
        System.out.println("Filtre ajoute : " + filter.getClass().getSimpleName());
    }

    public void clearFilters() {
        filters.clear();
        System.out.println("Tous les filtres ont ete supprimes");
    }

    public void start() {
        if (running.compareAndSet(false, true)) {
            System.out.println("\n========================================");
            System.out.println("    PARE-FEU INTELLIGENT DEMARRE");
            System.out.println("========================================");
            System.out.println("Configuration : " + config);
            System.out.println("Filtres actifs : " + filters.size());
            System.out.println("Pret a traiter les paquets\n");
        } else {
            System.out.println("Le pare-feu est deja demarre");
        }
    }

    public void stop() {
        if (running.compareAndSet(true, false)) {
            System.out.println("\nArret du pare-feu...");
            
            if (dbConnection != null) {
                try {
                    dbConnection.close();
                    System.out.println("Connexion DB fermee");
                } catch (SQLException e) {
                    System.err.println("Erreur fermeture DB : " + e.getMessage());
                }
            }
            
            System.out.println("Pare-feu arrete");
            printStatistics();
        } else {
            System.out.println("Le pare-feu est deja arrete");
        }
    }

    public DecisionResult processPacket(Packet packet) {
        Objects.requireNonNull(packet, "packet ne peut pas etre null");
        
        if (!running.get()) {
            throw new IllegalStateException("Le pare-feu n'est pas demarre. Appelez start() d'abord.");
        }

        totalPackets.incrementAndGet();

        // ETAPE 1 : Filtrage initial
        for (AbstractFilter filter : filters) {
            if (!filter.accept(packet)) {
                droppedPackets.incrementAndGet();
                DecisionResult result = new DecisionResult(
                    packet,
                    List.of(),
                    0,
                    Actions.DROP,
                    "Bloque par filtre : " + filter.getClass().getSimpleName()
                );
                recordDecision(result);
                return result;
            }
        }

        // ETAPE 2 : Verification blacklist
        if (decisionEngine.shouldBlockImmediately(packet)) {
            droppedPackets.incrementAndGet();
            DecisionResult result = decisionEngine.createImmediateBlockResult(packet);
            recordDecision(result);
            logDecision(result);
            return result;
        }

        // ETAPE 3 : Analyse approfondie
        List<DetectionSignal> signals = analyzer.analyze(packet);

        // ETAPE 4 : Decision basee sur les signaux
        DecisionResult result = decisionEngine.decide(packet, signals);

        // ETAPE 5 : Mettre a jour statistiques
        updateStatistics(result);

        // ETAPE 6 : Enregistrer dans l'historique
        recordDecision(result);
        
        // ETAPE 7 : Logger si necessaire
        if (!(result.getAction() == Actions.ACCEPT)) {
            logDecision(result);
        }

        return result;
    }

    public List<DecisionResult> processPackets(List<Packet> packets) {
        Objects.requireNonNull(packets, "packets ne peut pas etre null");
        
        return packets.stream()
            .map(this::processPacket)
            .toList();
    }

    private void updateStatistics(DecisionResult result) {
        if (result.getAction() == Actions.ACCEPT) {
            acceptedPackets.incrementAndGet();
        } else if (result.getAction() == Actions.DROP) {
            droppedPackets.incrementAndGet();
        } else if (result.getAction() == Actions.ALERT) {
            alertedPackets.incrementAndGet();
        } else if (result.getAction() == Actions.LOG) {
            acceptedPackets.incrementAndGet();
            loggedPackets.incrementAndGet();
        }
    }

    private void recordDecision(DecisionResult result) {
        decisionHistory.add(result);
        
        if (decisionHistory.size() > 1000) {
            decisionHistory.remove(0);
        }
    }

    private void logDecision(DecisionResult result) {
        System.out.println(result);
        
        if (result.needsAlert()) {
            System.out.println(result.getDetailedSummary());
        }
    }

    public void printStatistics() {
        System.out.println("\n========================================");
        System.out.println("     STATISTIQUES DU PARE-FEU");
        System.out.println("========================================");
        System.out.println("Total paquets traites : " + totalPackets.get());
        System.out.println("  Acceptes            : " + acceptedPackets.get());
        System.out.println("  Bloques             : " + droppedPackets.get());
        System.out.println("  Alertes             : " + alertedPackets.get());
        System.out.println("  Journalises         : " + loggedPackets.get());
        
        if (totalPackets.get() > 0) {
            double blockRate = (droppedPackets.get() * 100.0) / totalPackets.get();
            double alertRate = (alertedPackets.get() * 100.0) / totalPackets.get();
            System.out.printf("\nTaux de blocage    : %.2f%%\n", blockRate);
            System.out.printf("Taux d'alerte      : %.2f%%\n", alertRate);
        }
        System.out.println("========================================\n");
    }

    public boolean isRunning() { return running.get(); }
    public FirewallConfig getConfig() { return config; }
    public int getTotalPackets() { return totalPackets.get(); }
    public int getAcceptedPackets() { return acceptedPackets.get(); }
    public int getDroppedPackets() { return droppedPackets.get(); }
    public int getAlertedPackets() { return alertedPackets.get(); }
    public int getLoggedPackets() { return loggedPackets.get(); }
    
    public List<DecisionResult> getDecisionHistory() { 
        return new ArrayList<>(decisionHistory); 
    }
    
    public List<AbstractFilter> getFilters() { 
        return new ArrayList<>(filters); 
    }
}
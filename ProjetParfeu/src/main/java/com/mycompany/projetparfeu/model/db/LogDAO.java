/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projetparfeu.model.db;

/**
 *
 * @author ZGARNI
 */

import com.mycompany.projetparfeu.model.blockchain.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LogDAO {
    private Connection conn;

    public LogDAO(Connection conn) {
        this.conn = conn;
    }

    public List<ILogEntry> loadLogsFromDatabase() throws SQLException {
        List<ILogEntry> logs = new ArrayList<>();
        String sql = "SELECT sourceIP, destinationIP, type, threatType FROM logs";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String type = rs.getString("type");
                if (type.equals("malicious")) {
                    logs.add(new MaliciousLog(
                            rs.getString("sourceIP"),
                            rs.getString("destinationIP"),
                            rs.getString("threatType")
                    ));
                } else {
                    logs.add(new BenignLog(
                            rs.getString("sourceIP"),
                            rs.getString("destinationIP")
                    ));
                }
            }
        }
        return logs;
    }
}


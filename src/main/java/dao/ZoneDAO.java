// ZoneDAO.java
package dao;

import java.sql.CallableStatement;


import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletContext;

import oracle.jdbc.OracleTypes;
import pojo.Zone;
import singleton.DatabaseConnection;
import pojo.Site;
import enums.ColorCode;

public class ZoneDAO {
	
	private static ZoneDAO instance;
	private ServletContext servletContext;

	public ZoneDAO(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    public static ZoneDAO getInstance(ServletContext servletContext) {
        if (instance == null) {
            instance = new ZoneDAO(servletContext);
        }
        return instance;
    }
    public List<Zone> getAllZonesWithSites() throws Exception {
        List<Zone> zones = new ArrayList<>();
        String sql = "{call GetAllZonesWithSites(?)}";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            
            cs.registerOutParameter(1, OracleTypes.CURSOR);
            cs.execute();
            
            ResultSet rs = (ResultSet) cs.getObject(1);
            
            while (rs.next()) {
            	
                
                Site site = new Site();
                site.setIdSite(rs.getInt("id_site"));
                site.setCity(rs.getString("site_city"));
                
                
                Zone zone = new Zone();
                zone.setIdZone(rs.getInt("id_Zone"));
                zone.setLetter(rs.getString("Letter"));
                zone.setCode(ColorCode.valueOf(rs.getString("Color_code")));
                zone.setSite(site);
                zones.add(zone);
                if (zone.getSite() != null) {
        	        System.out.println("aZIZ ID: " + zone.getSite().getIdSite());
        	        System.out.println("AZIZ City: " + zone.getSite().getCity());
        	    } else {
        	        System.out.println("AZIZ est NULL pour cette zone.");
        	    }
            }
            
            rs.close();
            return zones;
        }
    }
}
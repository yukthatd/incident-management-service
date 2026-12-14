package com.yuktha.incidentservice;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LookupController {

    private final JdbcTemplate jdbc;

    public LookupController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/clients")
    public List<LookupItem> clients() {
        return query("SELECT id, name FROM clients ORDER BY name");
    }

    @GetMapping("/teams")
    public List<LookupItem> teams() {
        return query("SELECT id, name FROM teams ORDER BY name");
    }

    @GetMapping("/product-areas")
    public List<LookupItem> productAreas() {
        return query("SELECT id, name FROM product_areas ORDER BY name");
    }

    private List<LookupItem> query(String sql) {
        return jdbc.query(sql,
                (rs, rowNum) -> new LookupItem(rs.getInt("id"), rs.getString("name")));
    }
}

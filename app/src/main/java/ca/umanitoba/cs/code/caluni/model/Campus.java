package ca.umanitoba.cs.code.caluni.model;

import java.util.Map;

public class Campus {
    private Long id;
    private String code;
    private String name;

    private static final Map<String, String> KNOWN_CAMPUS_CODES = Map.of(
            "B", "Bannatyne Campus",
            "DE", "Distance Education",
            "M", "Main (Fort Garry & Bannatyne)",
            "OC", "Off Campus",
            "WKT", "Work Term"
    );

    public Campus(String code) {
        if (KNOWN_CAMPUS_CODES.containsKey(code.toUpperCase())) {
            this.code = code;
            this.name = KNOWN_CAMPUS_CODES.get(code.toUpperCase());
        }
    }

    public Campus(String code, String name) {
        this.code = code;
        this.name = name;
    }

    // getters
    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    // setters
    // for db to assign id's (no validation)
    public void setId(long id) {
        this.id = id;
    }

}

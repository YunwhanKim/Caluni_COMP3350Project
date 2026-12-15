package ca.umanitoba.cs.code.caluni.model;

public class Semester {

    public enum Season {
        SUMMER,
        FALL,
        WINTER
    }

    private Long id;
    private int year;
    private Season season;

    /**
     * Constructor is year and season enum are known
     *
     * @param year
     * @param season
     */
    public Semester(int year, Season season) {
        this.year = year;
        this.season = season;
    }

    /**
     * Constructor for a code of format [F|S|W]YYYY
     *
     * @param code
     */
    public Semester(String code) {
        int year = Integer.parseInt(code.substring(1));
        char seasonChar = code.toUpperCase().charAt(0);
        Season season;
        switch (seasonChar) {
            case 'F':
                season = Season.FALL;
                break;
            case 'S':
                season = Season.SUMMER;
                break;
            case 'W':
                season = Season.WINTER;
                break;
            default:
                season = Season.FALL;
        }

        this.year = year;
        this.season = season;
    }

    // getters
    public Long getId() {
        return id;
    }

    public int getYear() {
        return year;
    }

    public Season getSeason() {
        return season;
    }

    // setters
    // for db to assign validation
    public void setId(long id) {
        this.id = id;
    }

    /**
     *
     * @param o another object, for comparison
     * @return equality based on (year AND season)
     */
    @Override
    public boolean equals(Object o) {
        return (o instanceof Semester) && year == ((Semester) o).year && season == ((Semester) o).season;
    }
}

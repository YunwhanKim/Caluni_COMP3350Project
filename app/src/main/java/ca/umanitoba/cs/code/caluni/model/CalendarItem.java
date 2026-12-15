package ca.umanitoba.cs.code.caluni.model;

// generic superclass for course/event

public interface CalendarItem {

    public Long getId();

    public String getStartDate();

    public String getEndDate();

    public String getStartTime();

    public String getEndTime();


}

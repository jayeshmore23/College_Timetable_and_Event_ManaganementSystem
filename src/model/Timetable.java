package model;

/**
 * Represents a timetable entry (one class session).
 */
public class Timetable {
    private int id;
    private String className;
    private int subjectId;
    private int facultyId;
    private String dayOfWeek;
    private String timeSlot;
    private String room;

    // Display-only fields (populated from JOINs)
    private String subjectName;
    private String facultyName;

    public Timetable() {}

    public Timetable(int id, String className, int subjectId, int facultyId,
                     String dayOfWeek, String timeSlot, String room) {
        this.id = id;
        this.className = className;
        this.subjectId = subjectId;
        this.facultyId = facultyId;
        this.dayOfWeek = dayOfWeek;
        this.timeSlot = timeSlot;
        this.room = room;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public int getSubjectId() { return subjectId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }

    public int getFacultyId() { return facultyId; }
    public void setFacultyId(int facultyId) { this.facultyId = facultyId; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    @Override
    public String toString() {
        return className + " | " + dayOfWeek + " " + timeSlot + " | " + room;
    }
}

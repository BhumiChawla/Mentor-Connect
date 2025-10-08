package com.mentorconnect.models;

public class Booking {
    private int id;
    private int mentorId;
    private String mentorName; // Added for displaying mentor name in student dashboard
    private String studentName;
    private String studentEmail;
    private int studyYear;
    private String course;
    private String skill;
    private String meetingTime;
    private String status;    // Additional fields for dashboard display
    private String studentFullName;
    private String formattedDate;
    private String startTime;
    private String endTime;
    private String topic;

    public Booking() {
        this.status = "PENDING";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMentorId() { return mentorId; }
    public void setMentorId(int mentorId) { this.mentorId = mentorId; }

    public String getMentorName() { return mentorName; }
    public void setMentorName(String mentorName) { this.mentorName = mentorName; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public int getStudyYear() { return studyYear; }
    public void setStudyYear(int studyYear) { this.studyYear = studyYear; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getSkill() { return skill; }
    public void setSkill(String skill) { this.skill = skill; }

    public String getMeetingTime() { return meetingTime; }
    public void setMeetingTime(String meetingTime) { this.meetingTime = meetingTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }    // Getters and setters for additional fields
    public String getStudentFullName() { 
        return studentFullName != null ? studentFullName : studentName; 
    }
    public void setStudentFullName(String studentFullName) { this.studentFullName = studentFullName; }

    @Deprecated
    public String getMenteeFullName() { 
        return getStudentFullName(); 
    }
    @Deprecated
    public void setMenteeFullName(String menteeFullName) { this.studentFullName = menteeFullName; }

    public String getFormattedDate() { 
        if (formattedDate != null) return formattedDate;

        if (meetingTime != null) {
            return meetingTime.split(" ")[0]; // Simplified - would be better with proper date formatting
        }
        return "";
    }
    public void setFormattedDate(String formattedDate) { this.formattedDate = formattedDate; }

    public String getStartTime() { 
        if (startTime != null) return startTime;

        if (meetingTime != null) {
            String[] parts = meetingTime.split(" ");
            if (parts.length > 1) return parts[1];
        }
        return "";
    }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getTopic() { return topic != null ? topic : skill; }
    public void setTopic(String topic) { this.topic = topic; }
}


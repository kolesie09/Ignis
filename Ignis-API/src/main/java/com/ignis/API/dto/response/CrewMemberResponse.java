package com.ignis.API.dto.response;

public class CrewMemberResponse {

    private Long firefighterId;
    private String fullName;
    private String functionName;
    private String nick;

    public CrewMemberResponse(Long firefighterId, String fullName, String functionName, String nick) {
        this.firefighterId = firefighterId;
        this.fullName = fullName;
        this.functionName = functionName;
        this.nick = nick;
    }

    public Long getFirefighterId() {
        return firefighterId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getFunctionName() {
        return functionName;
    }

    public String getNick(){
        return nick;
    }

}

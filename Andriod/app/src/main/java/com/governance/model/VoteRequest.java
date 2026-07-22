package com.governance.model;

public class VoteRequest {
    private int electionId;
    private int candidateId;
    private int voterId;

    public VoteRequest(int electionId, int candidateId, int voterId) {
        this.electionId  = electionId;
        this.candidateId = candidateId;
        this.voterId     = voterId;
    }

    public int getElectionId()  { return electionId; }
    public int getCandidateId() { return candidateId; }
    public int getVoterId()     { return voterId; }
}

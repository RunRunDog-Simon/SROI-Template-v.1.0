package com.example.sroi.dto.review;

import com.example.sroi.domain.enums.ReviewAction;
import java.time.Instant;

public class ReviewLogResponse {
    public Long id;
    public Long projectId;
    public String actorUsername;
    public ReviewAction action;
    public String reason;
    public Instant createdAt;
}

package com.example.twoyou.net.dto;

import java.util.ArrayList;
import java.util.List;

public class AssistReq {
    public List<ChatTurn> conversation = new ArrayList<>();
    public String problem_hint;  // optional

    public AssistReq(List<ChatTurn> conv, String hint) {
        this.conversation = conv;
        this.problem_hint = hint;
    }
}

package com.sample.multiagents.supervisor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/supervisor")
public class SupervisorController {
    private final SupervisorAgent supervisorAgent;


    public SupervisorController(SupervisorAgent supervisorAgent) {
        this.supervisorAgent = supervisorAgent;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String message) {
        return supervisorAgent.handle(message);
    }
}

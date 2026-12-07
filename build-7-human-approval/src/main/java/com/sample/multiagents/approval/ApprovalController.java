package com.sample.multiagents.approval;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApprovalController {
    private final RefundRequestRepository repository;
    private final RefundWorkflow workflow;

    public ApprovalController(RefundRequestRepository repository, RefundWorkflow workflow) {
        this.repository = repository;
        this.workflow = workflow;
    }

    @PostMapping("/refunds")
    public RefundRequest requestRefund(@RequestParam String orderId,
                                       @RequestParam String reason){
        return workflow.start(orderId, reason);
    }

    @GetMapping("/refunds/{id}")
    public RefundRequest refund(@PathVariable Long id){
        return repository.findById(id).orElseThrow();
    }

    @GetMapping("/approvals")
    public List<RefundRequest> waitingForApproval(){
        return repository.findByStatus(RefundStatus.WAITING_FOR_APPROVAL);
    }

    @PostMapping("/approvals/{id}/approve")
    public RefundRequest approve(@PathVariable Long id,
                                       @RequestParam String manager){
        return workflow.approve(id, manager);
    }

    @PostMapping("/approvals/{id}/reject")
    public RefundRequest reject(@PathVariable Long id,
                                 @RequestParam String manager){
        return workflow.reject(id, manager);
    }
}

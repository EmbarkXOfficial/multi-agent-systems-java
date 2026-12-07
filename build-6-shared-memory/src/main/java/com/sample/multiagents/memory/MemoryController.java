package com.sample.multiagents.memory;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memory")
public class MemoryController {
    private final OrdersAgent ordersAgent;
    private final ReturnsAgent returnsAgent;
    private final CaseNoteRepository repository;

    public MemoryController(OrdersAgent ordersAgent, ReturnsAgent returnsAgent, CaseNoteRepository repository) {
        this.ordersAgent = ordersAgent;
        this.returnsAgent = returnsAgent;
        this.repository = repository;
    }

    @GetMapping("/orders")
    public String askOrders(@RequestParam String customerId,
                            @RequestParam String message) {
        return ordersAgent.answer(customerId, message);
    }

    @GetMapping("/returns")
    public String askReturns(@RequestParam String customerId,
                             @RequestParam String message) {
        return returnsAgent.answer(customerId, message);
    }

    @GetMapping("/case/{customerId}")
    public List<CaseNote> askNotes(@PathVariable String customerId) {
        return repository.findByCustomerIdOrderByCreatedAtAsc(customerId);
    }
}

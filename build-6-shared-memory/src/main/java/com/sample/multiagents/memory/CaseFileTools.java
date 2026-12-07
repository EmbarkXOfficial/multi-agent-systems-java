package com.sample.multiagents.memory;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CaseFileTools {
    static final String CUSTOMER_ID = "customerId";
    static final String AGENT = "agent";

    private final CaseNoteRepository repository;

    public CaseFileTools(CaseNoteRepository repository) {
        this.repository = repository;
    }

    @Tool(description = "Read this customer's case file: notes left by every support agent so far")
    public String readCaseFile(ToolContext toolContext) {
        String customerId = toolContext.getContext().get(CUSTOMER_ID).toString();
        List<CaseNote> notes = repository.findByCustomerIdOrderByCreatedAtAsc(customerId);

        if (notes.isEmpty())
            return "The case file is empty";

        return notes.stream()
                .map(note -> "- [%s] %s".formatted(note.getAgent(), note.getNote()))
                .collect(Collectors.joining("\n"));
    }

    @Tool(description = "Add a short note to this customer's case file, so other support agents know it later.")
    public String addNote(@ToolParam(description = "One short sentence, for example: customer is upset about late deliveries") String note,
            ToolContext toolContext) {
        String customerId = toolContext.getContext().get(CUSTOMER_ID).toString();
        String agent = toolContext.getContext().get(AGENT).toString();
        repository.save(new CaseNote(customerId, agent, note));
        return "Note saved.";
    }


}

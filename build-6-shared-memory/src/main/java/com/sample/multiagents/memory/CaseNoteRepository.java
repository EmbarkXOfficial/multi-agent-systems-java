package com.sample.multiagents.memory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseNoteRepository extends JpaRepository<CaseNote, Long> {
    List<CaseNote> findByCustomerIdOrderByCreatedAtAsc(String customerId);
}

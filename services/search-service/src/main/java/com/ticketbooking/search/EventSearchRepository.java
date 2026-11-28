package com.ticketbooking.search;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EventSearchRepository extends JpaRepository<EventEntity, String> {
}

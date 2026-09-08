package com.varas.ai.chat.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.varas.ai.chat.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {

}

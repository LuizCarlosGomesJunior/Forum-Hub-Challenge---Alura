package com.forum_hub_alura.repository;

import com.forum_hub_alura.model.Topico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicoRepository extends JpaRepository<Topico, Long> {
}

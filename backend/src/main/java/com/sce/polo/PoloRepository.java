package com.sce.polo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PoloRepository extends JpaRepository<Polo, Integer> {
}

package com.cibertec.techstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.Kardex;

@Repository
public interface KardexRepository extends JpaRepository<Kardex, Integer> {
}

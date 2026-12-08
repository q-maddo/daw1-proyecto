package com.cibertec.techstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.Venta;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Integer> {

    List<Venta> findAllByOrderByIdDesc();
}
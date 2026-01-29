package com.example.insurance.repository;

import com.example.insurance.model.InsuranceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface InsuranceRepository extends JpaRepository<InsuranceRequest, UUID> {
}

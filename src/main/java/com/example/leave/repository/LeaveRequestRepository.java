package com.example.leave.repository;

import com.example.leave.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployeeUsername(String employeeUsername);

    @Override
    <S extends LeaveRequest> S save(S entity);
}

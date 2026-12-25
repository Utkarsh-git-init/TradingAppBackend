package com.utkarsh.tradecurse.repository;

import com.utkarsh.tradecurse.entity.Company;
import com.utkarsh.tradecurse.entity.Position;
import com.utkarsh.tradecurse.entity.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PositionRepo extends JpaRepository<Position, Long> {
    Position getByUserAndCompany(UserModel user, Company company);

    List<Position> findAllByUser(UserModel user);
}

package com.pratik.ems.repository;

import com.pratik.ems.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsByNameIgnoreCase(String name);

    List<Department> findAllByOrderByNameAsc();

    @Query("""
            select d.id as id, d.name as name, count(e) as total
            from Department d
            left join Employee e on e.department = d
            group by d.id, d.name
            order by d.name
            """)
    List<DepartmentHeadcount> headcountByDepartment();
}

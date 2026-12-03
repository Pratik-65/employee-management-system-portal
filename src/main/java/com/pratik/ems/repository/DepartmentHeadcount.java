package com.pratik.ems.repository;

/** Projection used by the dashboard and the departments page. */
public interface DepartmentHeadcount {

    Long getId();

    String getName();

    Long getTotal();
}

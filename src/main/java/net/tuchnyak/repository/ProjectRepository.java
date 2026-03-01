package net.tuchnyak.repository;

import net.tuchnyak.model.portfolio.Project;

import java.util.List;

/**
 * @author tuchnyak (George Shchennikov)
 */
public interface ProjectRepository {

    List<Project> getAllProjects();

    int deleteById(int projectId);

    boolean existsById(int id);

    void save(Project project);

    void update(Project project);

    Project getById(int projectId);

    int getMaxId();

}

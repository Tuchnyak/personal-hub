package net.tuchnyak.repository;

import net.tuchnyak.db.Transactional;
import net.tuchnyak.model.portfolio.Project;
import rife.database.Datasource;
import rife.database.DbQueryManager;
import rife.database.queries.Delete;
import rife.database.queries.Insert;
import rife.database.queries.Select;
import rife.database.queries.Update;

import java.util.List;

/**
 * @author tuchnyak (George Shchennikov)
 */
public class ProjectRepositoryImpl implements ProjectRepository, Transactional {

    private final Datasource datasource;
    private final DbQueryManager dbQueryManager;

    public ProjectRepositoryImpl(Datasource datasource) {
        this.datasource = datasource;
        this.dbQueryManager = new DbQueryManager(datasource);
    }

    @Override
    public List<Project> getAllProjects() {
        var selectQuery = new Select(datasource)
                .from("portfolio.projects")
                .orderBy("sort_position");

        return dbQueryManager.executeFetchAllBeans(selectQuery, Project.class);
    }

    @Override
    public int deleteById(int projectId) {
        return dbQueryManager.executeUpdate(
                new Delete(datasource)
                        .from("portfolio.projects")
                        .where("id", "=" ,projectId)
        );
    }

    @Override
    public boolean existsById(int id) {
        var count = dbQueryManager.executeGetFirstInt(
                new Select(datasource)
                        .field("count(*)")
                        .from("portfolio.projects")
                        .where("id", "=", id)
        );

        return count > 0;
    }

    @Override
    public void save(Project project) {
        String[] fields = {
                "sort_position", "title", "description",
                "technologies", "project_url", "repo_url"
        };
        dbQueryManager.executeUpdate(new Insert(datasource)
                .fieldsIncluded(project, fields)
                .into("portfolio.projects")
        );
    }

    @Override
    public void update(Project project) {
        dbQueryManager.executeUpdate(new Update(datasource)
                .table("portfolio.projects")
                .where("id", "=", project.getId())
                .fields(project)
        );
    }

    @Override
    public Project getById(int projectId) {

        return dbQueryManager.executeFetchFirstBean(
                new Select(datasource).from("portfolio.projects").where("id", "=", projectId),
                Project.class
        );
    }

    @Override
    public int getMaxId() {

        return dbQueryManager.executeGetFirstInt(
                new Select(datasource)
                        .field("max(id)")
                        .from("portfolio.projects")
        );
    }

    @Override
    public DbQueryManager getDbQueryManager() {
        return dbQueryManager;
    }
}

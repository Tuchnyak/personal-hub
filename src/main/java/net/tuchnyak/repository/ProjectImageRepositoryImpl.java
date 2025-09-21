package net.tuchnyak.repository;

import net.tuchnyak.model.portfolio.ProjectImage;
import net.tuchnyak.model.portfolio.ProjectImageIdOnly;
import rife.database.Datasource;
import rife.database.DbQueryManager;
import rife.database.queries.Delete;
import rife.database.queries.Insert;
import rife.database.queries.Select;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author tuchnyak (George Shchennikov)
 */
public class ProjectImageRepositoryImpl implements ProjectImageRepository {

    private final Datasource datasource;
    private final DbQueryManager dbQueryManager;

    public ProjectImageRepositoryImpl(Datasource datasource) {
        this.datasource = datasource;
        this.dbQueryManager = new DbQueryManager(datasource);
    }

    @Override
    public List<ProjectImageIdOnly> getProjectImageIdListByProjectIdList(List<Integer> projectIdList) {
        var placeholders = String.join(",", Collections.nCopies(projectIdList.size(), "?"));
        var select = new Select(datasource)
                .fields("id", "project_id")
                .from("portfolio.project_images")
                .where("project_id IN (" + placeholders + ")");

        return dbQueryManager.executeFetchAllBeans(
                select,
                ProjectImageIdOnly.class,
                stmt -> {
                    var i = new AtomicInteger(1);
                    projectIdList.forEach(id -> stmt.setInt(i.getAndIncrement(), id));
                }
        );
    }

    @Override
    public ProjectImage getImageById(int imageId) {
        var select = new Select(datasource)
                .from("portfolio.project_images")
                .where("id", "=", imageId);

        return dbQueryManager.executeFetchFirstBean(select, ProjectImage.class);
    }

    @Override
    public int deleteByProjectId(int projectId) {

        return dbQueryManager.executeUpdate(
                new Delete(datasource)
                        .from("portfolio.project_images")
                        .where("project_id", "=", projectId)
        );
    }

    @Override
    public void saveAll(List<byte[]> fileByteList, int projectId) {
        var insert = new Insert(datasource)
                .into("portfolio.project_images")
                .fieldParameter("project_id")
                .fieldParameter("image_data");

        dbQueryManager.inTransaction(() -> fileByteList.stream()
                .filter(bytes -> bytes.length > 0)
                .map(bytes -> {
                    var pi = new ProjectImage();
                    pi.setProject_id(projectId);
                    pi.setImage_data(bytes);
                    return pi;
                })
                .forEach(imageItem -> dbQueryManager.executeUpdate(
                                insert,
                                ps -> {
                                    ps.setInt("project_id", imageItem.getProject_id());
                                    ps.setBytes("image_data", imageItem.getImage_data());
                                }
                        )
                )
        );
    }

    @Override
    public void deleteById(Integer imageId) {
        dbQueryManager.executeUpdate(new Delete(datasource)
                .from("portfolio.project_images")
                .where("id", "=", imageId)
        );
    }

}

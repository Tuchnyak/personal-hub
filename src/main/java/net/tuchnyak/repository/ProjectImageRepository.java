package net.tuchnyak.repository;

import net.tuchnyak.model.portfolio.ProjectImage;
import net.tuchnyak.model.portfolio.ProjectImageIdOnly;

import java.util.List;

/**
 * @author tuchnyak (George Shchennikov)
 */
public interface ProjectImageRepository {

    List<ProjectImageIdOnly> getProjectImageIdListByProjectIdList(List<Integer> projectIdList);

    ProjectImage getImageById(int imageId);

    int deleteByProjectId(int projectId);

    void saveAll(List<byte[]> fileByteList, int projectId);

    void deleteById(Integer imageId);

}

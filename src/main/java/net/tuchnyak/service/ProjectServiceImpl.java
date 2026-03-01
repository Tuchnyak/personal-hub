package net.tuchnyak.service;

import net.tuchnyak.db.Transactional;
import net.tuchnyak.dto.ProjectWithImages;
import net.tuchnyak.model.portfolio.Project;
import net.tuchnyak.model.portfolio.ProjectImage;
import net.tuchnyak.repository.ProjectImageRepository;
import net.tuchnyak.repository.ProjectRepository;
import net.tuchnyak.util.FileReaderUtil;
import net.tuchnyak.util.Logging;
import rife.engine.UploadedFile;

import java.util.List;

/**
 * @author tuchnyak (George Shchennikov)
 */
public class ProjectServiceImpl implements ProjectService, Logging {

    private final ProjectRepository projectRepository;
    private final ProjectImageRepository projectImageRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, ProjectImageRepository projectImageRepository) {
        this.projectRepository = projectRepository;
        this.projectImageRepository = projectImageRepository;
    }

    @Override
    public List<ProjectWithImages> getAllProjectsWithImages() {
        var projects = projectRepository.getAllProjects();
        var projectIdList = projects.stream().map(Project::getId).toList();
        var imageList = projectImageRepository.getProjectImageIdListByProjectIdList(projectIdList);

        return projects.stream()
                .map(project -> new ProjectWithImages(
                                project,
                                imageList.stream()
                                        .filter(image -> image.getProject_id() == project.getId())
                                        .toList()
                        )
                ).toList();
    }

    @Override
    public ProjectImage getProjectImageById(int imageId) {

        return projectImageRepository.getImageById(imageId);
    }

    @Override
    public void deleteByIdWithImages(Integer projectId) {
        if (null == projectId) return;

        var queryManager = ((Transactional) projectRepository).getDbQueryManager();
        queryManager.inTransaction(() -> {
            getLogger().info(">>> 1. Going to delete images for project {}", projectId);
            int deletedImages = projectImageRepository.deleteByProjectId(projectId);
            getLogger().info(">>> 2. Going to delete project {}", projectId);
            int deletedProjects = projectRepository.deleteById(projectId);
            getLogger().info(">>> 3. Project {} has been deleted with all images ({}-{})", projectId, deletedProjects, deletedImages);
        });
    }

    @Override
    public ProjectWithImages saveOrUpdate(Project project, UploadedFile[] imageFiles) {
        var queryManager = ((Transactional) projectRepository).getDbQueryManager();

        int projectId = project.getId();
        var isNew = projectId == -1 && !projectRepository.existsById(projectId);

        return queryManager.inTransaction(() -> {
            var pIdInner = projectId;
            if (isNew) {
                projectRepository.save(project);
                pIdInner = projectRepository.getMaxId();
            } else {
                projectRepository.update(project);
            }
            var fileByteList = new FileReaderUtil().processUploadedFiles(imageFiles);
            projectImageRepository.saveAll(fileByteList, pIdInner);

            return new ProjectWithImages(
                    projectRepository.getById(pIdInner),
                    projectImageRepository.getProjectImageIdListByProjectIdList(List.of(pIdInner))
            );
        });
    }

    @Override
    public void deleteImageById(Integer imageId) {
        if (null == imageId) return;

        projectImageRepository.deleteById(imageId);
    }

}

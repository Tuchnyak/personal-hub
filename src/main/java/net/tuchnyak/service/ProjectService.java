package net.tuchnyak.service;

import net.tuchnyak.dto.ProjectWithImages;
import net.tuchnyak.model.portfolio.Project;
import net.tuchnyak.model.portfolio.ProjectImage;
import rife.engine.UploadedFile;

import java.util.List;

/**
 * @author tuchnyak (George Shchennikov)
 */
public interface ProjectService {

    List<ProjectWithImages> getAllProjectsWithImages();

    ProjectImage getProjectImageById(int imageId);

    void deleteByIdWithImages(Integer project);

    ProjectWithImages saveOrUpdate(Project project, UploadedFile[] imageFiles);

    void deleteImageById(Integer imageId);

}

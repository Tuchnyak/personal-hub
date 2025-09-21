package net.tuchnyak.element;

import net.tuchnyak.model.portfolio.Project;
import net.tuchnyak.service.ProjectService;
import net.tuchnyak.util.Logging;
import net.tuchnyak.util.StringUtil;
import rife.engine.Context;
import rife.engine.Element;
import rife.engine.Route;

/**
 * @author tuchnyak (George Shchennikov)
 */
public class AdminProjectsPostElement implements Element, Logging {

    private final ProjectService projectService;
    private final Route projectsRoute;
    private final StringUtil stringUtil = new StringUtil();

    public AdminProjectsPostElement(ProjectService projectService, Route projectsRoute) {
        this.projectService = projectService;
        this.projectsRoute = projectsRoute;
    }

    @Override
    public void process(Context c) throws Exception {
        String actionType = c.parameter("actionType");

        switch (actionType) {
            case "DELETE_PROJECT" -> deleteProject(c.parameter("projectId"));
            case "CREATE_PROJECT", "UPDATE_PROJECT" -> saveOrUpdateProject(c);
            case "DELETE_IMAGE" -> deleteImage(c);
            default -> getLogger().warn(">>> Unknown action type in projects management: {}", actionType);
        }

        c.redirect(projectsRoute);
    }

    private void deleteProject(String projectID) {
        projectService.deleteByIdWithImages(stringUtil.toIntOrNull(projectID));
    }

    private void saveOrUpdateProject(Context c) {
        var project = parseProject(c);
        var imageFiles = c.files().get("projectImages");
        var projectWithImages = projectService.saveOrUpdate(project, imageFiles);
        getLogger().info(">>> Processed project {} with {} images", projectWithImages.getProject().getTitle(), projectWithImages.getProjectImageIdList().size());
    }

    private void deleteImage(Context c) {
        var imageIdString = c.parameter("imageId");
        projectService.deleteImageById(stringUtil.toIntOrNull(imageIdString));
    }

    private Project parseProject(Context ctx) {
        String stringId = ctx.parameter("projectId");
        var id = stringId.isBlank() ? -1 : Integer.parseInt(stringId);

        String stringOrder = ctx.parameter("projectSortPosition");
        var order = stringOrder == null || stringOrder.isBlank() ? -1 : Integer.parseInt(stringOrder);

        var project = new Project();
        project.setId(id);
        project.setSort_position(order);
        project.setTitle(ctx.parameter("projectName"));
        project.setDescription(ctx.parameter("projectDescription"));
        project.setTechnologies(ctx.parameter("projectTechnologies"));
        project.setProject_url(ctx.parameter("projectUrl"));
        project.setRepo_url(ctx.parameter("projectRepoUrl"));

        return project;
    }

}

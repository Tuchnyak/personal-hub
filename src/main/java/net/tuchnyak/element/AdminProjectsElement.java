package net.tuchnyak.element;

import net.tuchnyak.service.ProjectService;
import net.tuchnyak.util.BlockAppendHandler;
import rife.engine.Context;

import java.util.Comparator;

/**
 * @author tuchnyak (George Shchennikov)
 */
public class AdminProjectsElement extends AbstractLayoutElement {

    private final ProjectService projectService;

    public AdminProjectsElement(ProjectService projectService) {
        super("admin_projects_include");
        this.projectService = projectService;
    }


    @Override
    public void process(Context c) throws Exception {
        var template = activateLayoutTemplate(c);
        setTitle("Admin: Projects");
        template.setBlock("js_include", "js_include");

        var projectList = projectService.getAllProjectsWithImages();

        if (projectList.isEmpty()) {
            template.appendBlock("project_list", "empty_list_block");
            c.print(template);
            return;
        }

        try (var projectAppender = new BlockAppendHandler(template)) {
            projectList.stream()
                    .sorted(Comparator.comparingInt(p -> p.getProject().getSort_position()))
                    .forEach(projectItem -> {
                        template.setValue("project_id", projectItem.getProject().getId());
                        template.setValue("project_sort_position", projectItem.getProject().getSort_position());
                        template.setValue("project_name", projectItem.getProject().getTitle());
                        template.setValue("project_description", projectItem.getProject().getDescription());
                        template.setValue("project_technologies", projectItem.getProject().getTechnologies());
                        template.setValue("project_url", projectItem.getProject().getProject_url());
                        template.setValue("project_repo_url", projectItem.getProject().getRepo_url());

                        try (var imageAppender = new BlockAppendHandler("images", template)) {
                            projectItem.getProjectImageIdList().forEach(imageIdOnly -> {
                                template.setValue("image_id", imageIdOnly.getId());
                                imageAppender.setOrAppend("image_item");
                            });
                            projectAppender.setOrAppend("project_list", "project_item");
                        }
                    });
        }

        c.print(template);
    }
}

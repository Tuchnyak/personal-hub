package net.tuchnyak.element;

import net.tuchnyak.model.cv.ContactInfo;
import net.tuchnyak.model.cv.Education;
import net.tuchnyak.model.cv.Skill;
import net.tuchnyak.model.cv.WorkExperience;
import net.tuchnyak.service.CvService;
import net.tuchnyak.util.BlockAppendHandler;
import rife.engine.Context;

import java.util.List;

/**
 * @author tuchnyak (George Shchennikov)
 */
public class AdminCvElement extends AbstractLayoutElement {

    private final CvService cvService;

    public AdminCvElement(CvService cvService) {
        super("admin_cv_include");
        this.cvService = cvService;
    }

    @Override
    public void process(Context c) throws Exception {
        var template = activateLayoutTemplate(c);
        setTitle("Admin: CV");

        List<ContactInfo> contacts = cvService.getContacts();
        try (var appender = new BlockAppendHandler(template)) {
            contacts.stream()
                    .filter(ci -> ci.getSort_position() > -1)
                    .sorted(java.util.Comparator.comparingInt(ContactInfo::getSort_position))
                    .forEach(ci -> {
                        template.setValue("id", ci.getId());
                        template.setValue("sort", ci.getSort_position());
                        template.setValue("property", ci.getProperty());
                        template.setValue("value", ci.getValue());
                        appender.setOrAppend("contact_info_form", "contact_info_item_form");
                    });
            String summaryText = contacts.stream()
                    .filter(ci -> ci.getSort_position() == -1)
                    .map(ContactInfo::getValue)
                    .findFirst().orElse("");
            template.setValue("summary_text", summaryText);
            appender.setOrAppend("contact_info_form", "summary_form");
        }

        List<Skill> skills = cvService.getSkills();
        try (var appender = new BlockAppendHandler(template)) {
            skills.forEach(skill -> {
                template.setValue("id", skill.getId());
                template.setValue("category", skill.getCategory());
                template.setValue("list", skill.getList());
                appender.setOrAppend("skills_form", "skill_item_form");
            });
        }

        List<WorkExperience> wel = cvService.getWorkExperienceList();
        try (var appender = new BlockAppendHandler(template)) {
            wel.stream()
                    .sorted((we1, we2) -> we2.getDat().compareTo(we1.getDat()))
                    .forEach(we -> {
                        template.setValue("id", we.getId());
                        template.setValue("company_name", we.getCompany_name());
                        template.setValue("location", we.getLocation());
                        template.setValue("position", we.getPosition());
                        template.setValue("description", we.getDescription());
                        template.setValue("tech_list", we.getTech_list());
                        template.setValue("dat", we.getDat() != null ? we.getDat().toString() : "");
                        template.setValue("datto", we.getDatto() != null ? we.getDatto().toString() : "");
                        appender.setOrAppend("work_experience_form", "work_experience_item_form");
                    });
        }

        List<Education> educationList = cvService.getEducationList();
        try (var appender = new BlockAppendHandler(template)) {
            educationList.stream()
                    .sorted((ed1, ed2) -> ed2.getGraduation_year().compareTo(ed1.getGraduation_year()))
                    .forEach(ed -> {
                        template.setValue("id", ed.getId());
                        template.setValue("institution_name", ed.getInstitution_name());
                        template.setValue("degree", ed.getDegree());
                        template.setValue("description", ed.getDescription());
                        template.setValue("graduation_year", ed.getGraduation_year());
                        appender.setOrAppend("education_form", "education_item_form");
                    });
        }

        c.print(template);
    }

}

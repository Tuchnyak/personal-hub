package net.tuchnyak.service;

import net.tuchnyak.model.cv.ContactInfo;
import net.tuchnyak.model.cv.Education;
import net.tuchnyak.model.cv.Skill;
import net.tuchnyak.model.cv.WorkExperience;
import rife.template.Template;

import java.util.List;

/**
 * @author tuchnyak (George Shchennikov)
 */
public interface CvService {

    void processContactInfo(Template cvTemplate);
    void processSkills(Template cvTemplate);
    void processWorkExperience(Template cvTemplate);
    void processEducation(Template cvTemplate);

    List<ContactInfo> getContacts();
    List<Skill> getSkills();
    List<WorkExperience> getWorkExperienceList();
    List<Education> getEducationList();

}

package net.tuchnyak.element;

import net.tuchnyak.service.CvService;
import rife.engine.*;

public class CvElement extends AbstractLayoutElement {

    private final CvService cvService;

    public CvElement(CvService cvService) {
        super("cv_include");
        this.cvService = cvService;
    }

    public void process(Context c) {
        var cvTemplate = activateLayoutTemplate(c);
        setCustomCss("css_cv");
        setTitle("George's - CV");

        cvService.processContactInfo(cvTemplate);
        cvService.processSkills(cvTemplate);
        cvService.processWorkExperience(cvTemplate);
        cvService.processEducation(cvTemplate);

        c.print(cvTemplate);
    }

}
package com.cv.api.service;

import com.cv.api.dto.CvRequest;
import com.cv.api.dto.Education;
import com.cv.api.dto.Experience;
import com.cv.api.dto.PersonalInfo;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import jakarta.enterprise.context.ApplicationScoped;
import java.awt.Color;
import java.io.ByteArrayOutputStream;

@ApplicationScoped
public class PdfService {

    public byte[] generateCvPdf(CvRequest request) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 50, 50, 50, 50);

        try {
            PdfWriter.getInstance(document, baos);
            document.open();

            addPersonalInfo(document, request.getPersonalInfo());
            addSummary(document, request.getSummary());
            addExperiences(document, request.getExperiences());
            addEducations(document, request.getEducations());
            addSkills(document, request.getSkills());

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }

        return baos.toByteArray();
    }

    private void addPersonalInfo(Document document, PersonalInfo info) throws DocumentException {
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.DARK_GRAY);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);

        Paragraph name = new Paragraph(info.getFullName(), titleFont);
        name.setAlignment(Element.ALIGN_CENTER);
        name.setSpacingAfter(5);
        document.add(name);

        String contactInfo = String.format("%s | %s | %s",
                info.getEmail() != null ? info.getEmail() : "",
                info.getPhone() != null ? info.getPhone() : "",
                info.getAddress() != null ? info.getAddress() : "");
        Paragraph contact = new Paragraph(contactInfo, normalFont);
        contact.setAlignment(Element.ALIGN_CENTER);
        contact.setSpacingAfter(5);
        document.add(contact);

        if (info.getLinkedin() != null || info.getGithub() != null) {
            String links = String.format("%s%s",
                    info.getLinkedin() != null ? "LinkedIn: " + info.getLinkedin() : "",
                    info.getGithub() != null ? " | GitHub: " + info.getGithub() : "");
            Paragraph linkPara = new Paragraph(links, normalFont);
            linkPara.setAlignment(Element.ALIGN_CENTER);
            linkPara.setSpacingAfter(15);
            document.add(linkPara);
        }

        addSeparator(document);
    }

    private void addSummary(Document document, String summary) throws DocumentException {
        if (summary != null && !summary.isEmpty()) {
            addSectionTitle(document, "PROFESSIONAL SUMMARY");
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Paragraph para = new Paragraph(summary, bodyFont);
            para.setSpacingAfter(15);
            document.add(para);
        }
    }

    private void addExperiences(Document document, java.util.List<Experience> experiences) throws DocumentException {
        if (experiences != null && !experiences.isEmpty()) {
            addSectionTitle(document, "WORK EXPERIENCE");
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.DARK_GRAY);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

            for (Experience exp : experiences) {
                Paragraph title = new Paragraph(exp.getPosition() + " - " + exp.getCompany(), boldFont);
                title.setSpacingAfter(2);

                String dateRange = exp.getStartDate() + " - " + (exp.getEndDate() != null ? exp.getEndDate() : "Present");
                Paragraph date = new Paragraph(dateRange, FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY));
                date.setSpacingAfter(3);

                Paragraph desc = new Paragraph(exp.getDescription(), normalFont);
                desc.setSpacingAfter(10);

                document.add(title);
                document.add(date);
                document.add(desc);
            }
        }
    }

    private void addEducations(Document document, java.util.List<Education> educations) throws DocumentException {
        if (educations != null && !educations.isEmpty()) {
            addSectionTitle(document, "EDUCATION");
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.DARK_GRAY);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

            for (Education edu : educations) {
                Paragraph degree = new Paragraph(edu.getDegree() + " in " + edu.getFieldOfStudy(), boldFont);
                degree.setSpacingAfter(2);

                Paragraph institution = new Paragraph(edu.getInstitution(), normalFont);
                institution.setSpacingAfter(2);

                String dateRange = edu.getStartDate() + " - " + (edu.getEndDate() != null ? edu.getEndDate() : "Present");
                Paragraph date = new Paragraph(dateRange, FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY));
                date.setSpacingAfter(10);

                document.add(degree);
                document.add(institution);
                document.add(date);
            }
        }
    }

    private void addSkills(Document document, java.util.List<String> skills) throws DocumentException {
        if (skills != null && !skills.isEmpty()) {
            addSectionTitle(document, "SKILLS");
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            String skillsText = String.join(" | ", skills);
            Paragraph para = new Paragraph(skillsText, bodyFont);
            para.setSpacingAfter(15);
            document.add(para);
        }
    }

    private void addSectionTitle(Document document, String title) throws DocumentException {
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, new Color(0, 102, 204));
        Paragraph section = new Paragraph(title, sectionFont);
        section.setSpacingBefore(10);
        section.setSpacingAfter(5);
        document.add(section);
        addSeparator(document);
    }

    private void addSeparator(Document document) throws DocumentException {
        Font separatorFont = FontFactory.getFont(FontFactory.HELVETICA, 2, Color.LIGHT_GRAY);
        Paragraph separator = new Paragraph("________________________________________________________________________________", separatorFont);
        separator.setSpacingAfter(10);
        document.add(separator);
    }
}

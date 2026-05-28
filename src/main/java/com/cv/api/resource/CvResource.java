package com.cv.api.resource;

import com.cv.api.dto.CvRequest;
import com.cv.api.service.PdfService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/cv")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "CV PDF Generator", description = "API for generating CV PDF documents")
public class CvResource {

    @Inject
    PdfService pdfService;

    @POST
    @Path("/generate-pdf")
    @Produces("application/pdf")
    @Operation(summary = "Generate CV PDF", description = "Create a PDF document from CV data")
    public Response generatePdf(CvRequest request) {
        try {
            byte[] pdfBytes = pdfService.generateCvPdf(request);
            return Response.ok(pdfBytes)
                    .header("Content-Disposition", "attachment; filename=cv.pdf")
                    .build();
        } catch (Exception e) {
            return Response.serverError()
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    @GET
    @Path("/health")
    @Operation(summary = "Health check", description = "Check if the API is running")
    public Response health() {
        return Response.ok("{\"status\": \"CV PDF Generator API is running\"}").build();
    }
}
